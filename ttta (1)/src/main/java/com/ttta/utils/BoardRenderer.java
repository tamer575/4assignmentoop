package com.ttta.utils;

import com.ttta.core.Board;
import com.ttta.core.Console;
import com.ttta.core.Constants;

/**
 * Renders the board to a text UI with ANSI colors.
 */
public class BoardRenderer {

    private static final String BOX_TOP_LEFT = Console.Color.Fore.BRIGHT_WHITE + "\u250c" + Console.Color.Style.RESET;
    private static final String BOX_TOP_RIGHT = Console.Color.Fore.BRIGHT_WHITE + "\u2510" + Console.Color.Style.RESET;
    private static final String BOX_BOTTOM_LEFT = Console.Color.Fore.BRIGHT_WHITE + "\u2514" + Console.Color.Style.RESET;
    private static final String BOX_BOTTOM_RIGHT = Console.Color.Fore.BRIGHT_WHITE + "\u2518" + Console.Color.Style.RESET;

    private static final String BOX_VERTICAL = Console.Color.Fore.BRIGHT_WHITE + "\u2502" + Console.Color.Style.RESET;
    private static final String BOX_HORIZONTAL = Console.Color.Fore.BRIGHT_WHITE + "\u2500" + Console.Color.Style.RESET;

    private static final String BOX_LEFT_JUNCTION = Console.Color.Fore.BRIGHT_WHITE + "\u251c" + Console.Color.Style.RESET;
    private static final String BOX_RIGHT_JUNCTION = Console.Color.Fore.BRIGHT_WHITE + "\u2524" + Console.Color.Style.RESET;
    private static final String BOX_TOP_JUNCTION = Console.Color.Fore.BRIGHT_WHITE + "\u252c" + Console.Color.Style.RESET;
    private static final String BOX_BOTTOM_JUNCTION = Console.Color.Fore.BRIGHT_WHITE + "\u2534" + Console.Color.Style.RESET;
    private static final String BOX_CENTER_JUNCTION = Console.Color.Fore.BRIGHT_WHITE + "\u253c" + Console.Color.Style.RESET;

    public static String render(Board board) {
        StringBuilder sb = new StringBuilder();
        int size = board.getSize();
        int cellWidth = getCellWidth(board);

        String borderTop = renderBorder(BOX_TOP_LEFT, BOX_TOP_JUNCTION, BOX_TOP_RIGHT, size, cellWidth);
        String borderBottom = renderBorder(BOX_BOTTOM_LEFT, BOX_BOTTOM_JUNCTION, BOX_BOTTOM_RIGHT, size, cellWidth);
        String borderBranch = renderBorder(BOX_LEFT_JUNCTION, BOX_CENTER_JUNCTION, BOX_RIGHT_JUNCTION, size, cellWidth);

        sb.append(borderTop).append('\n');

        for (int row = 0; row < size; row++) {
            sb.append(renderRow(board, row, cellWidth));
            if (row < size - 1) {
                sb.append('\n').append(borderBranch).append('\n');
            }
        }

        sb.append('\n').append(borderBottom);
        return sb.toString();
    }

    private static String renderRow(Board board, int row, int cellWidth) {
        StringBuilder sb = new StringBuilder();
        int size = board.getSize();

        sb.append(BOX_VERTICAL);

        for (int col = 0; col < size; col++) {
            int index = row * size + col;
            sb.append(renderCell(board.getCellAt(index), index, cellWidth))
              .append(BOX_VERTICAL);
        }

        return sb.toString();
    }

    private static String renderBorder(String left, String middle, String right, int size, int cellWidth) {
        StringBuilder sb = new StringBuilder();
        sb.append(left);

        for (int i = 0; i < size; i++) {
            sb.append(BOX_HORIZONTAL.repeat(cellWidth));
            if (i < size - 1) {
                sb.append(middle);
            }
        }

        sb.append(right);
        return sb.toString();
    }

    private static String renderCell(char c, int index, int cellWidth) {
        String cellColor;

        switch (Character.toLowerCase(c)) {
            case Constants.FIRST_PLAYER:
                cellColor = Console.Color.Fore.RED;
                break;
            case Constants.SECOND_PLAYER:
                cellColor = Console.Color.Fore.BLUE;
                break;
            default:
                cellColor = Console.Color.Fore.BRIGHT_BLACK;
                break;
        }

        String content = (c == Constants.Game.EMPTY_CODE)
            ? String.valueOf(index + 1)
            : String.valueOf(Character.toUpperCase(c));

        int padding = cellWidth - content.length();
        int left = padding / 2;
        int right = padding - left;

        return cellColor + " ".repeat(left) + content + " ".repeat(right) + Console.Color.Style.RESET;
    }

    private static int getCellWidth(Board board) {
        int digits = String.valueOf(board.getCellCount()).length();
        return Math.max(3, digits);
    }
}
