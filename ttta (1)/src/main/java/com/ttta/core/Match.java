package com.ttta.core;

import com.ttta.entity.PlayerData;

/**
 * Pure match model (players, board, moves, outcome).
 */
public class Match {

    private final Board board;

    private final PlayerData player1;
    private final PlayerData player2;
    private final Integer categoryId;
    private PlayerData winner;
    private PlayerData loser;
    private int moves;

    public Match(PlayerData player1, PlayerData player2, Board board, Integer categoryId) {
        this.board = board;
        this.player1 = player1;
        this.player2 = player2;
        this.categoryId = categoryId;
        this.moves = 0;
    }

    public Board getBoard() {
        return board;
    }

    public PlayerData getPlayer1() {
        return player1;
    }

    public PlayerData getPlayer2() {
        return player2;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public PlayerData getWinner() {
        return winner;
    }

    public PlayerData getLoser() {
        return loser;
    }

    public int getMoves() {
        return moves;
    }

    public void incrementMoves() {
        moves++;
    }

    /**
     * Assigns winner and loser when game finishes.
     */
    public void setWinner(PlayerData winner, PlayerData loser) {
        this.winner = winner;
        this.loser = loser;
    }
}
