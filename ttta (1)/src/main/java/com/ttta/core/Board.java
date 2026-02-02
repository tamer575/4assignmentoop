package com.ttta.core;

import java.util.Arrays;

/**
 * Immutable-size tic-tac-toe board with win detection.
 */
public class Board {
    private final int size;
    private final char[] cells;
    private final int[][] winLines;

    public Board() {
        this(Constants.BOARD_SIZE);
    }

    /**
     * @param size board size (N x N), must be >= 3
     */
    public Board(int size) {
        if (size < 3) {
            throw new IllegalArgumentException("Board size must be >= 3");
        }
        this.size = size;
        this.cells = new char[size * size];
        Arrays.fill(cells, Constants.Game.EMPTY_CODE);
        this.winLines = generateWinConditions(size);
    }

    public int getSize() {
        return size;
    }

    public int getCellCount() {
        return cells.length;
    }

    public char getCellAt(int index) {
        return cells[index];
    }

    /**
     * Attempts to place a move and returns the outcome.
     */
    public MoveResult playMove(int cell1Based, char player) {
        int idx = cell1Based - 1;

        if (idx < 0 || idx >= cells.length) {
            return MoveResult.invalid();
        }
        if (cells[idx] != Constants.Game.EMPTY_CODE) {
            return MoveResult.invalid();
        }

        cells[idx] = player;

        char winner = checkWinner();
        if (winner != Constants.Game.NULL_CODE) {
            return MoveResult.win(winner);
        }
        if (isFull()) {
            return MoveResult.draw();
        }
        return MoveResult.continuePlay();
    }

    private boolean isFull() {
        for (char c : cells) {
            if (c == Constants.Game.EMPTY_CODE) {
                return false;
            }
        }
        return true;
    }

    private char checkWinner() {
        for (int[] line : winLines) {
            char first = cells[line[0]];
            if (first == Constants.Game.EMPTY_CODE) {
                continue;
            }
            boolean allSame = true;
            for (int i = 1; i < line.length; i++) {
                if (cells[line[i]] != first) {
                    allSame = false;
                    break;
                }
            }
            if (allSame) {
                return first;
            }
        }
        return Constants.Game.NULL_CODE;
    }

    private static int[][] generateWinConditions(int n) {
        int lines = n * 2 + 2;
        int[][] winConditions = new int[lines][n];
        int idx = 0;

        for (int row = 0; row < n; row++) {
            int[] line = new int[n];
            for (int col = 0; col < n; col++) {
                line[col] = row * n + col;
            }
            winConditions[idx++] = line;
        }

        for (int col = 0; col < n; col++) {
            int[] line = new int[n];
            for (int row = 0; row < n; row++) {
                line[row] = row * n + col;
            }
            winConditions[idx++] = line;
        }

        int[] mainDiag = new int[n];
        for (int i = 0; i < n; i++) {
            mainDiag[i] = i * n + i;
        }
        winConditions[idx++] = mainDiag;

        int[] antiDiag = new int[n];
        for (int i = 0; i < n; i++) {
            antiDiag[i] = i * n + (n - 1 - i);
        }
        winConditions[idx] = antiDiag;

        return winConditions;
    }
}
