package com.ttta.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.ttta.core.AppContext;
import com.ttta.core.Console;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;
import com.ttta.core.Constants;
import com.ttta.utils.TableRenderer;

/**
 * Paginated leaderboard view.
 */
public class LeaderboardScreen implements Screen {

    @Override
    public RenderLayer show(AppContext ctx) throws Exception {
        int page = 1;
        Map<String, Integer> players = ctx.db.getLeaderboard();

        if (players.isEmpty()) {
            Console.clear();
            Console.printTitle("Leaderboard", Console.Color.Fore.GREEN);
            System.out.println("No players yet.");
            Thread.sleep(1500);
            return RenderLayer.Menu;
        }

        int totalPages = (int) Math.ceil((double) players.size() / Constants.Leaderboard.LB_PAGE_SIZE);
        totalPages = Math.max(totalPages, 1);

        while (true) {
            Console.clear();
            Console.printTitle("Leaderboard", Console.Color.Fore.GREEN);

            List<Map.Entry<String, Integer>> slice = new ArrayList<>(players.entrySet())
                .subList(
                    Constants.Leaderboard.LB_PAGE_SIZE * (page - 1),
                    Math.min(Constants.Leaderboard.LB_PAGE_SIZE * page, players.size())
                );

            int startIndex = Constants.Leaderboard.LB_PAGE_SIZE * (page - 1) + 1;
            TableRenderer.renderLeaderboard(slice, startIndex);
            TableRenderer.renderPagination(page, totalPages);

            System.out.println(
                Console.Color.Style.ITALIC +
                "1 - previous page, 2 - next page, 3 - back to menu" +
                Console.Color.Style.RESET
            );

            Integer choice = Console.getUserInput(">>> ", Integer.class);
            if (choice == null) {
                System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                Thread.sleep(1500);
                continue;
            }

            switch (choice) {
                case 1:
                    if (page > 1) {
                        page--;
                    }
                    break;
                case 2:
                    if (page < totalPages) {
                        page++;
                    }
                    break;
                case 3:
                    return RenderLayer.Menu;
                default:
                    System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                    Thread.sleep(1500);
            }
        }
    }
}
