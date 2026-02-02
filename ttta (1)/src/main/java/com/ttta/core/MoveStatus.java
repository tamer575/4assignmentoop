package com.ttta.core;

public enum MoveStatus {
    /** Invalid move (out of range or occupied). */
    INVALID,
    /** Game should continue. */
    CONTINUE,
    /** Game ended in a draw. */
    DRAW,
    /** Game ended with a winner. */
    WIN
}
