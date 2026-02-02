package com.ttta.core;

public final class MoveResult {
    private final MoveStatus status;
    private final char winner;

    /**
     * @param status result status
     * @param winner winner symbol if status is WIN
     */
    private MoveResult(MoveStatus status, char winner) {
        this.status = status;
        this.winner = winner;
    }

    public static MoveResult invalid() {
        return new MoveResult(MoveStatus.INVALID, Constants.Game.NULL_CODE);
    }

    public static MoveResult continuePlay() {
        return new MoveResult(MoveStatus.CONTINUE, Constants.Game.NULL_CODE);
    }

    public static MoveResult draw() {
        return new MoveResult(MoveStatus.DRAW, Constants.Game.NULL_CODE);
    }

    public static MoveResult win(char winner) {
        return new MoveResult(MoveStatus.WIN, winner);
    }

    public MoveStatus getStatus() {
        return status;
    }

    public char getWinner() {
        return winner;
    }
}
