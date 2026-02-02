package com.ttta.entity;

import com.ttta.security.Role;

/**
 * Player profile and stats.
 */
public class PlayerData {

    public static final Integer ELO_K_FACTOR = 32;

    private final Integer id;
    private final String login;
    private Integer elo;
    private Integer wins;
    private Integer losses;
    private Integer matches;
    private Double winrate;
    private Role role;

    /**
     * Creates a player snapshot from DB.
     */
    public PlayerData(Integer id, String login, Integer elo, Integer wins, Integer loses, Integer matches, Role role) {

        this.id = id;
        this.login = login;
        this.elo = elo;
        this.wins = wins;
        this.losses = loses;
        this.matches = matches;
        this.role = role == null ? Role.PLAYER : role;
    }

    public Integer getId() {
        return id;
    }

    public String getLogin() {
        return login;
    }

    public Integer getElo() {
        return elo;
    }

    public Integer getWins() {
        return wins;
    }

    public Integer getLosses() {
        return losses;
    }

    public Integer getMatches() {
        return matches;
    }

    public Double getWinrate() {
        return winrate;
    }

    public void setWinrate(Double winrate) {
        this.winrate = winrate;
    }

    public void setElo(Integer elo) {
        this.elo = elo;
    }

    public void incrementMatches() {
        matches++;
    }

    public void incrementWins() {
        wins++;
    }

    public void incrementLosses() {
        losses++;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public static void calculateNewElo(PlayerData winner, PlayerData loser) {
        double expectedWinner = 1.0 / (1.0 + Math.pow(10, (loser.elo - winner.elo) / 400.0));
        double expectedLoser = 1.0 / (1.0 + Math.pow(10, (winner.elo - loser.elo) / 400.0));
        
        int newWinnerElo = (int) Math.round(winner.elo + ELO_K_FACTOR * (1 - expectedWinner));
        int newLoserElo = (int) Math.round(loser.elo + ELO_K_FACTOR * (0 - expectedLoser));

        winner.setElo(newWinnerElo);
        loser.setElo(newLoserElo);
    }

    @Override
    public String toString() {
        return String.format("Player: %s | Role: %s | ELO: %d | Matches: %d | Wins: %d | Losses: %d",
                login, role, elo, matches, wins, losses, winrate);
    }
}
