package com.ttta.entity;

import java.sql.Timestamp;

public class MatchDetails {
    private final int matchId;
    private final int moves;
    private final Timestamp createdAt;
    private final Integer categoryId;
    private final String categoryName;
    private final int player1Id;
    private final String player1Login;
    private final int player1Elo;
    private final int player2Id;
    private final String player2Login;
    private final int player2Elo;
    private final Integer winnerId;
    private final String winnerLogin;

    /**
     * Flat view of a match with joined player/category details.
     */
    public MatchDetails(
        int matchId,
        int moves,
        Timestamp createdAt,
        Integer categoryId,
        String categoryName,
        int player1Id,
        String player1Login,
        int player1Elo,
        int player2Id,
        String player2Login,
        int player2Elo,
        Integer winnerId,
        String winnerLogin
    ) {
        this.matchId = matchId;
        this.moves = moves;
        this.createdAt = createdAt;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.player1Id = player1Id;
        this.player1Login = player1Login;
        this.player1Elo = player1Elo;
        this.player2Id = player2Id;
        this.player2Login = player2Login;
        this.player2Elo = player2Elo;
        this.winnerId = winnerId;
        this.winnerLogin = winnerLogin;
    }

    public int getMatchId() {
        return matchId;
    }

    public int getMoves() {
        return moves;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public int getPlayer1Id() {
        return player1Id;
    }

    public String getPlayer1Login() {
        return player1Login;
    }

    public int getPlayer1Elo() {
        return player1Elo;
    }

    public int getPlayer2Id() {
        return player2Id;
    }

    public String getPlayer2Login() {
        return player2Login;
    }

    public int getPlayer2Elo() {
        return player2Elo;
    }

    public Integer getWinnerId() {
        return winnerId;
    }

    public String getWinnerLogin() {
        return winnerLogin;
    }
}
