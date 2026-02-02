package com.ttta.screens;

import com.ttta.core.AppContext;
import com.ttta.core.Console;
import com.ttta.core.Constants;
import com.ttta.core.GameSession;
import com.ttta.core.Match;
import com.ttta.core.MoveResult;
import com.ttta.core.MoveStatus;
import com.ttta.entity.PlayerData;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;
import com.ttta.utils.BoardRenderer;

/**
 * Game loop screen: renders board and processes moves.
 */
public class GameScreen implements Screen {

    @Override
    public RenderLayer show(AppContext ctx) throws Exception {

        while (true) {
            int oldElo1 = ctx.player1.getElo();
            int oldElo2 = ctx.player2.getElo();

            Integer categoryId = ctx.getCategory() == null ? null : ctx.getCategory().getId();
            GameSession session = new GameSession(ctx.player1, ctx.player2, ctx.getBoardSize(), categoryId);

            while (true) {
                Console.clear();
                System.out.println(BoardRenderer.render(session.getBoard()));
                System.out.println(
                    Console.Color.Style.ITALIC +
                    "Choose the cell you want to go to (1-" + session.getBoard().getCellCount() + ")." +
                    Console.Color.Style.RESET
                );

                Integer playerChoice = Console.getUserInput(
                    "[" + (session.getCurrentPlayer() == Constants.FIRST_PLAYER ? ctx.player1.getLogin() : ctx.player2.getLogin()) + "] " +
                    "[" + Character.toUpperCase(session.getCurrentPlayer()) + "] >>> ",
                    Integer.class
                );

                if (playerChoice == null) {
                    System.out.println(Console.Color.Fore.RED + "Incorrect choice!" + Console.Color.Style.RESET);
                    Thread.sleep(2000);
                    continue;
                }

                MoveResult result = session.playMove(playerChoice);

                if (result.getStatus() == MoveStatus.INVALID) {
                    System.out.println(Console.Color.Fore.RED + "Incorrect choice!" + Console.Color.Style.RESET);
                    Thread.sleep(2000);
                    continue;
                }

                if (result.getStatus() == MoveStatus.CONTINUE) {
                    continue;
                }

                Console.clear();
                System.out.println(BoardRenderer.render(session.getBoard()));

                if (result.getStatus() == MoveStatus.DRAW) {
                    System.out.println(Console.Color.Fore.GREEN + "Draw!" + Console.Color.Style.RESET);
                } else if (result.getStatus() == MoveStatus.WIN) {
                    if (result.getWinner() == Constants.FIRST_PLAYER) {
                        System.out.println(
                            Console.Color.Fore.RED +
                            Character.toUpperCase(Constants.FIRST_PLAYER) +
                            " wins!" +
                            Console.Color.Style.RESET
                        );
                    } else {
                        System.out.println(
                            Console.Color.Fore.BLUE +
                            Character.toUpperCase(Constants.SECOND_PLAYER) +
                            " wins!" +
                            Console.Color.Style.RESET
                        );
                    }
                }

                break;
            }

            Match match = session.getMatch();
            ctx.db.addMatch(match);

            System.out.println();
            System.out.println(formatEloChange(ctx.player1, oldElo1));
            System.out.println(formatEloChange(ctx.player2, oldElo2));
            System.out.println();

            Boolean again = Console.getYNInput("Would you like to play again? (y/n)\n>>> ");
            if (again == null) {
                System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                Thread.sleep(1200);
                continue;
            }

            if (!again) {
                ctx.player1 = null;
                ctx.player2 = null;
                return RenderLayer.Menu;
            }
        }
    }

    private static String formatEloChange(PlayerData player, int oldElo) {
        int delta = player.getElo() - oldElo;
        String sign = delta > 0 ? "+" : "";
        return String.format("[%s] %d -> %d (%s%d)", player.getLogin(), oldElo, player.getElo(), sign, delta);
    }
}
