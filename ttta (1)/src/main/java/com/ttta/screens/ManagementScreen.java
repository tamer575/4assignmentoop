package com.ttta.screens;

import java.util.List;
import java.util.function.Supplier;

import com.ttta.core.AppContext;
import com.ttta.core.Console;
import com.ttta.entity.Category;
import com.ttta.entity.MatchDetails;
import com.ttta.entity.PlayerData;
import com.ttta.enums.RenderLayer;
import com.ttta.screens.Base.Screen;
import com.ttta.security.AccessManager;
import com.ttta.security.Permission;
import com.ttta.security.Role;
import com.ttta.service.AuthService;
import com.ttta.utils.StringUtils;

/**
 * Role-protected management functions (users, categories, match details).
 */
public class ManagementScreen implements Screen {
    private final AuthService authService = new AuthService();
    private final AccessManager accessManager = AccessManager.getInstance();

    private static class Action {
        private final String title;
        private final Supplier<Boolean> action;

        Action(String title, Supplier<Boolean> action) {
            this.title = title;
            this.action = action;
        }
    }

    @Override
    public RenderLayer show(AppContext ctx) throws Exception {
        PlayerData user = authService.loginOnly(ctx.db, "Management Login", "[Manager] ");
        Role role = user.getRole();

        if (role == Role.PLAYER && !ctx.db.hasAdmin()) {
            Console.clear();
            Console.printTitle("Admin Bootstrap", Console.Color.Fore.YELLOW);
            System.out.println("No admin found. Promote this user to ADMIN? (y/n)");
            Boolean promote = Console.getYNInput(">>> ");
            if (Boolean.TRUE.equals(promote)) {
                ctx.db.updateUserRole(user.getLogin(), Role.ADMIN);
                user.setRole(Role.ADMIN);
                role = Role.ADMIN;
            }
        }

        final Role roleFinal = role;
        while (true) {
            Console.clear();
            Console.printTitle("Management", Console.Color.Fore.GREEN);
            System.out.println("Logged in as: " + user.getLogin() + " (" + roleFinal + ")");
            System.out.println();

            List<Action> actions = List.of(
                new Action("View users", () -> viewUsers(ctx, roleFinal)),
                new Action("View match details", () -> viewMatchDetails(ctx, roleFinal)),
                new Action("Manage categories", () -> manageCategories(ctx, roleFinal)),
                new Action("Assign roles", () -> assignRoles(ctx, roleFinal)),
                new Action("Back to menu", () -> false)
            );

            for (int i = 0; i < actions.size(); i++) {
                System.out.println("  [" + (i + 1) + "] " + actions.get(i).title);
            }

            Integer choice = Console.getUserInput("\n>>> ", Integer.class);
            if (choice == null || choice < 1 || choice > actions.size()) {
                System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                Thread.sleep(1200);
                continue;
            }

            boolean stay = actions.get(choice - 1).action.get();
            if (!stay) {
                return RenderLayer.Menu;
            }
        }
    }

    private boolean viewUsers(AppContext ctx, Role role) {
        if (!accessManager.can(role, Permission.VIEW_USERS)) {
            deny();
            return true;
        }
        try {
            List<PlayerData> players = ctx.db.getAllPlayers();
            Console.clear();
            Console.printTitle("Users", Console.Color.Fore.GREEN);
            for (PlayerData p : players) {
                System.out.println(String.format(
                    "%d | %s | %s | ELO %d | W %d L %d M %d",
                    p.getId(), p.getLogin(), p.getRole(), p.getElo(), p.getWins(), p.getLosses(), p.getMatches()
                ));
            }
            pause();
        } catch (Exception e) {
            System.out.println(Console.Color.Fore.RED + "Error: " + e.getMessage() + Console.Color.Style.RESET);
            sleep();
        }
        return true;
    }

    private boolean viewMatchDetails(AppContext ctx, Role role) {
        if (!accessManager.can(role, Permission.VIEW_MATCH_DETAILS)) {
            deny();
            return true;
        }
        try {
            Integer id = Console.getUserInput("Match id\n>>> ", Integer.class);
            if (id == null) {
                invalid();
                return true;
            }
            MatchDetails details = ctx.db.getMatchDetails(id);
            if (details == null) {
                System.out.println(Console.Color.Fore.RED + "Match not found." + Console.Color.Style.RESET);
                sleep();
                return true;
            }
            Console.clear();
            Console.printTitle("Match Details", Console.Color.Fore.GREEN);
            System.out.println("Id: " + details.getMatchId());
            System.out.println("Moves: " + details.getMoves());
            System.out.println("Created: " + details.getCreatedAt());
            System.out.println("Category: " + (details.getCategoryName() == null ? "None" : details.getCategoryName()));
            System.out.println("Player 1: " + details.getPlayer1Login() + " (ELO " + details.getPlayer1Elo() + ")");
            System.out.println("Player 2: " + details.getPlayer2Login() + " (ELO " + details.getPlayer2Elo() + ")");
            System.out.println("Winner: " + (details.getWinnerLogin() == null ? "Draw" : details.getWinnerLogin()));
            pause();
        } catch (Exception e) {
            System.out.println(Console.Color.Fore.RED + "Error: " + e.getMessage() + Console.Color.Style.RESET);
            sleep();
        }
        return true;
    }

    private boolean manageCategories(AppContext ctx, Role role) {
        if (!accessManager.can(role, Permission.MANAGE_CATEGORIES)) {
            deny();
            return true;
        }
        while (true) {
            try {
                Console.clear();
                Console.printTitle("Categories", Console.Color.Fore.GREEN);
                List<Category> categories = ctx.db.getCategories();
                for (Category c : categories) {
                    System.out.println(c.getId() + " | " + c.getName());
                }
                System.out.println();
                System.out.println("  [1] Add");
                System.out.println("  [2] Delete");
                System.out.println("  [3] Back");

                Integer choice = Console.getUserInput("\n>>> ", Integer.class);
                if (choice == null) {
                    invalid();
                    continue;
                }
                if (choice == 1) {
                    String name = Console.getUserInput("Category name\n>>> ", String.class);
                    if (!StringUtils.isValidCategoryName(name)) {
                        System.out.println(Console.Color.Fore.RED + "Invalid category name." + Console.Color.Style.RESET);
                        sleep();
                        continue;
                    }
                    ctx.db.createCategory(name);
                } else if (choice == 2) {
                    Integer id = Console.getUserInput("Category id to delete\n>>> ", Integer.class);
                    if (id == null) {
                        invalid();
                        continue;
                    }
                    ctx.db.deleteCategory(id);
                    if (ctx.getCategory() != null && ctx.getCategory().getId().equals(id)) {
                        ctx.setCategory(null);
                    }
                } else if (choice == 3) {
                    return true;
                } else {
                    invalid();
                }
            } catch (Exception e) {
                System.out.println(Console.Color.Fore.RED + "Error: " + e.getMessage() + Console.Color.Style.RESET);
                sleep();
            }
        }
    }

    private boolean assignRoles(AppContext ctx, Role role) {
        if (!accessManager.can(role, Permission.MANAGE_ROLES)) {
            deny();
            return true;
        }
        try {
            String login = Console.getUserInput("User login\n>>> ", String.class);
            if (login == null || login.isBlank()) {
                invalid();
                return true;
            }
            String roles = String.join(", ",
                Role.PLAYER.name(),
                Role.EDITOR.name(),
                Role.MANAGER.name(),
                Role.ADMIN.name()
            );
            System.out.println("Available roles: " + roles);
            String roleInput = Console.getUserInput("Role\n>>> ", String.class);
            if (!Role.isValid(roleInput)) {
                invalid();
                return true;
            }
            Role newRole = Role.fromDb(roleInput);
            ctx.db.updateUserRole(login, newRole);
            System.out.println(Console.Color.Fore.GREEN + "Role updated." + Console.Color.Style.RESET);
            sleep();
        } catch (Exception e) {
            System.out.println(Console.Color.Fore.RED + "Error: " + e.getMessage() + Console.Color.Style.RESET);
            sleep();
        }
        return true;
    }

    private void deny() {
        System.out.println(Console.Color.Fore.RED + "Access denied." + Console.Color.Style.RESET);
        sleep();
    }

    private void invalid() {
        System.out.println(Console.Color.Fore.RED + "Invalid input." + Console.Color.Style.RESET);
        sleep();
    }

    private void pause() {
        Console.getUserInput("\nPress Enter to continue...", String.class);
    }

    private void sleep() {
        try {
            Thread.sleep(1200);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
