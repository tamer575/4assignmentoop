package com.ttta.service;

import com.ttta.core.Console;
import com.ttta.core.DataBase;
import com.ttta.entity.PlayerData;
import com.ttta.utils.StringUtils;

public class AuthService {

    public PlayerData authOnePlayer(DataBase db, String title, String promptPrefix) throws Exception {
        while (true) {
            Console.clear();
            Console.printTitle(title, Console.Color.Fore.GREEN);

            System.out.println(
                Console.Color.Style.ITALIC +
                "Type `login` or `register`:" +
                Console.Color.Style.RESET
            );

            String rawChoice = Console.getUserInput(promptPrefix + ">>> ", String.class);
            if (rawChoice == null) {
                System.out.println(Console.Color.Fore.RED + "Invalid input!" + Console.Color.Style.RESET);
                Thread.sleep(1200);
                continue;
            }

            String choice = StringUtils.formatToLowerCase(rawChoice);

            if (choice.equals("register")) {
                PlayerData p = registerFlow(db);
                if (p != null) {
                    return p;
                }
            } else if (choice.equals("login")) {
                PlayerData p = loginFlow(db);
                if (p != null) {
                    return p;
                }
            } else {
                System.out.println(Console.Color.Fore.RED + "Invalid choice!" + Console.Color.Style.RESET);
                Thread.sleep(1200);
            }
        }
    }

    public PlayerData loginOnly(DataBase db, String title, String promptPrefix) throws Exception {
        while (true) {
            Console.clear();
            Console.printTitle(title, Console.Color.Fore.GREEN);

            PlayerData p = loginFlow(db);
            if (p != null) {
                return p;
            }
        }
    }

    private PlayerData registerFlow(DataBase db) throws Exception {
        String login = askValidLogin();
        String pass = askValidPassword();

        PlayerData p = db.register(login, pass);
        if (p == null) {
            System.out.println(Console.Color.Fore.RED + "This login is already taken." + Console.Color.Style.RESET);
            Thread.sleep(1500);
        }
        return p;
    }

    private PlayerData loginFlow(DataBase db) throws Exception {
        String login = Console.getUserInput("Enter login: ", String.class);
        if (login == null) {
            System.out.println(Console.Color.Fore.RED + "Invalid login input." + Console.Color.Style.RESET);
            Thread.sleep(1200);
            return null;
        }

        String pass = Console.getUserInput("Enter password: ", String.class, true);
        if (pass == null) {
            System.out.println(Console.Color.Fore.RED + "Invalid password input." + Console.Color.Style.RESET);
            Thread.sleep(1200);
            return null;
        }

        PlayerData p = db.login(login, pass);
        if (p == null) {
            System.out.println(Console.Color.Fore.RED +
                "Could not find an account with this information." +
                Console.Color.Style.RESET
            );
            Thread.sleep(1500);
        }
        return p;
    }

    private String askValidLogin() throws Exception {
        while (true) {
            String login = Console.getUserInput("Enter login: ", String.class);
            if (StringUtils.isValidLogin(login)) {
                return login;
            }

            System.out.println(
                Console.Color.Fore.RED +
                "Incorrect login. Requirements: 3-16 chars, latin letters/numbers/_/-, starts with a letter." +
                Console.Color.Style.RESET
            );
            Thread.sleep(1200);
        }
    }

    private String askValidPassword() throws Exception {
        while (true) {
            String pass = Console.getUserInput("Enter password: ", String.class, true);
            if (StringUtils.isValidPassword(pass)) {
                return pass;
            }

            System.out.println(
                Console.Color.Fore.RED +
                "Incorrect password. Requirements: min 8 chars, upper+lower+number+special." +
                Console.Color.Style.RESET
            );
            Thread.sleep(1200);
        }
    }
}
