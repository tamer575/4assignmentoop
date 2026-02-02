package com.ttta.screens;

import com.ttta.core.AppContext;
import com.ttta.core.Console;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;
import com.ttta.core.Constants;

/**
 * Main menu with settings and navigation.
 */
public class MenuScreen implements Screen {

    @Override
    public RenderLayer show(AppContext ctx) throws Exception {
        while (true) {
            renderMenu(ctx);

            Integer choice = Console.getUserInput(">>> ", Integer.class);
            if (choice == null) {
                System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                Thread.sleep(1500);
                continue;
            }

            switch (choice) {
                case 1:
                    return RenderLayer.AuthMenu;
                case 2:
                    return RenderLayer.Leaderboard;
                case 3:
                    int boardSize = askBoardSize();
                    ctx.setBoardSize(boardSize);
                    break;
                case 4:
                    chooseCategory(ctx);
                    break;
                case 5:
                    return RenderLayer.Management;
                case 6:
                    return RenderLayer.Exit;
                default:
                    System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                    Thread.sleep(1500);
            }
        }
    }

    private void renderMenu(AppContext ctx) {
        Console.clear();
        Console.printTitle(Constants.APP_TITLE, Console.Color.Fore.GREEN);

        System.out.println("  Board size: " + ctx.getBoardSize());
        System.out.println("  Category: " + (ctx.getCategory() == null ? "None" : ctx.getCategory().getName()));
        System.out.println();
        System.out.println("  [1] Play");
        System.out.println("  [2] Leaderboard");
        System.out.println("  [3] Change board size");
        System.out.println("  [4] Choose category");
        System.out.println("  [5] Management");
        System.out.println("  [6] Exit");
        System.out.println();
    }

    private int askBoardSize() throws InterruptedException {
        while (true) {
            Integer size = Console.getUserInput("Board size (3-9).\n>>> ", Integer.class);
            if (size == null) {
                System.out.println(Console.Color.Fore.RED + "Invalid size!" + Console.Color.Style.RESET);
                Thread.sleep(1200);
                continue;
            }
            if (size < 3 || size > 9) {
                System.out.println(Console.Color.Fore.RED + "Size must be between 3 and 9." + Console.Color.Style.RESET);
                Thread.sleep(1200);
                continue;
            }
            return size;
        }
    }

    private void chooseCategory(AppContext ctx) throws Exception {
        var categories = ctx.db.getCategories();
        if (categories.isEmpty()) {
            System.out.println(Console.Color.Fore.RED + "No categories available." + Console.Color.Style.RESET);
            Thread.sleep(1200);
            return;
        }

        System.out.println();
        System.out.println("Categories:");
        for (int i = 0; i < categories.size(); i++) {
            System.out.println("  [" + (i + 1) + "] " + categories.get(i).getName());
        }

        Integer choice = Console.getUserInput("\nChoose category number\n>>> ", Integer.class);
        if (choice == null || choice < 1 || choice > categories.size()) {
            System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
            Thread.sleep(1200);
            return;
        }

        ctx.setCategory(categories.get(choice - 1));
    }
}
