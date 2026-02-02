package com.ttta.core;

import com.ttta.entity.PlayerData;
import com.ttta.entity.Category;

/**
 * Runtime context shared between screens.
 */
public class AppContext {
    public final DataBase db;
    public PlayerData player1;
    public PlayerData player2;
    private int boardSize;
    private Category category;

    /**
     * @param db active database connection holder
     */
    public AppContext(DataBase db) {
        this.db = db;
        this.boardSize = Constants.BOARD_SIZE;
    }

    public int getBoardSize() {
        return boardSize;
    }

    /**
     * Sets board size for upcoming matches.
     */
    public void setBoardSize(int boardSize) {
        this.boardSize = boardSize;
    }

    public Category getCategory() {
        return category;
    }

    /**
     * Sets category for upcoming matches.
     */
    public void setCategory(Category category) {
        this.category = category;
    }
}
