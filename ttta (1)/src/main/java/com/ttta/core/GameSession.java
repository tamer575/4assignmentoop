package com.ttta.core;

import com.ttta.entity.PlayerData;

/**
 * Orchestrates a single match session (turn order, moves, winner).
 */
public class GameSession {
    private final Match match;
    private char currentPlayer;

    public GameSession(PlayerData player1, PlayerData player2, int boardSize, Integer categoryId) {
        this.match = new Match(player1, player2, new Board(boardSize), categoryId);
        this.currentPlayer = Constants.FIRST_PLAYER;
    }

    public Board getBoard() {
        return match.getBoard();
    }

    public Match getMatch() {
        return match;
    }

    public char getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Applies a move from current player and updates match state.
     */
    public MoveResult playMove(int cell1Based) {
        MoveResult result = match.getBoard().playMove(cell1Based, currentPlayer);
        if (result.getStatus() == MoveStatus.INVALID) {
            return result;
        }

        match.incrementMoves();

        if (result.getStatus() == MoveStatus.CONTINUE) {
            currentPlayer = nextPlayer(currentPlayer);
            return result;
        }

        if (result.getStatus() == MoveStatus.WIN) {
            if (result.getWinner() == Constants.FIRST_PLAYER) {
                match.setWinner(match.getPlayer1(), match.getPlayer2());
            } else {
                match.setWinner(match.getPlayer2(), match.getPlayer1());
            }
        }

        return result;
    }

    private static char nextPlayer(char player) {
        return player == Constants.FIRST_PLAYER ? Constants.SECOND_PLAYER : Constants.FIRST_PLAYER;
    }
}
