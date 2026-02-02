package com.ttta.core;

import java.util.Scanner;

import com.ttta.utils.StringUtils;

/**
 * Console utilities for colored output and typed input.
 */
public class Console {

    private static final Scanner scanner = new Scanner(System.in);
    private static final java.io.Console passwordScanner = System.console();

    /**
     * A small utility for formatting text nicely in the console
     */
    public class Color {

        public static class Style {
            public static final String RESET = "\033[0m";
            public static final String BOLD = "\033[1m";
            public static final String DIM = "\033[2m";
            public static final String ITALIC = "\033[3m";
            public static final String UNDERLINE = "\033[4m";
            public static final String BLINK = "\033[5m";
            public static final String INVERSE = "\033[7m";
            public static final String HIDDEN = "\033[8m";
            public static final String STRIKETHROUGH = "\033[9m";
        }

        public static class Fore {
            public static final String BLACK = "\033[30m";
            public static final String RED = "\033[31m";
            public static final String GREEN = "\033[32m";
            public static final String YELLOW = "\033[33m";
            public static final String BLUE = "\033[34m";
            public static final String MAGENTA = "\033[35m";
            public static final String CYAN = "\033[36m";
            public static final String WHITE = "\033[37m";
            public static final String BRIGHT_BLACK = "\033[90m";
            public static final String BRIGHT_RED = "\033[91m";
            public static final String BRIGHT_GREEN = "\033[92m";
            public static final String BRIGHT_YELLOW = "\033[93m";
            public static final String BRIGHT_BLUE = "\033[94m";
            public static final String BRIGHT_MAGENTA = "\033[95m";
            public static final String BRIGHT_CYAN = "\033[96m";
            public static final String BRIGHT_WHITE = "\033[97m";
        }

        public static class Back {
            public static final String BLACK = "\033[40m";
            public static final String RED = "\033[41m";
            public static final String GREEN = "\033[42m";
            public static final String YELLOW = "\033[43m";
            public static final String BLUE = "\033[44m";
            public static final String MAGENTA = "\033[45m";
            public static final String CYAN = "\033[46m";
            public static final String WHITE = "\033[47m";
            public static final String BRIGHT_BLACK = "\033[100m";
            public static final String BRIGHT_RED = "\033[101m";
            public static final String BRIGHT_GREEN = "\033[102m";
            public static final String BRIGHT_YELLOW = "\033[103m";
            public static final String BRIGHT_BLUE = "\033[104m";
            public static final String BRIGHT_MAGENTA = "\033[105m";
            public static final String BRIGHT_CYAN = "\033[106m";
            public static final String BRIGHT_WHITE = "\033[107m";
        }
    }

    public static void clear() {
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                new ProcessBuilder("/bin/bash", "-c", "clear").inheritIO().start().waitFor();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void printTitle(String title, String color) {
        System.out.println(
            color +
            Console.Color.Style.BOLD +
            title +
            '\n' +
            Console.Color.Style.RESET
        );
    }

    public static <T> T getUserInput(String prompt, Class<T> type) {
        System.out.print(Console.Color.Fore.BRIGHT_WHITE + prompt + Console.Color.Style.RESET);

        try {
            String input = scanner.nextLine();

            if (type == Integer.class) {
                return type.cast(Integer.parseInt(input));
            } else if (type == Double.class) {
                return type.cast(Double.parseDouble(input));
            } else if (type == String.class) {
                return type.cast(input);
            } else if (type == Boolean.class) {
                return type.cast(Boolean.parseBoolean(input));
            } else if (type == Long.class) {
                return type.cast(Long.parseLong(input));
            }

            throw new IllegalArgumentException("Unsupported type: " + type.getName());

        } catch (Exception e) {
            return null;
        }
    }

    public static <T> T getUserInput(String prompt, Class<T> type, Boolean isPassword) {
        try {
            String input;

            if (!isPassword) {
                System.out.print(Console.Color.Fore.BRIGHT_WHITE + prompt + Console.Color.Style.RESET);
                input = scanner.nextLine();
            } else {
                if (passwordScanner != null) {
                    char[] passwordChars = passwordScanner.readPassword(
                        Console.Color.Fore.BRIGHT_WHITE + prompt + Console.Color.Style.RESET
                    );
                    input = new String(passwordChars);
                    java.util.Arrays.fill(passwordChars, '\0');
                } else {
                    System.out.print(prompt);
                    input = scanner.nextLine();
                }
            }

            if (type == Integer.class) {
                return type.cast(Integer.parseInt(input));
            } else if (type == Double.class) {
                return type.cast(Double.parseDouble(input));
            } else if (type == String.class) {
                return type.cast(input);
            } else if (type == Boolean.class) {
                return type.cast(Boolean.parseBoolean(input));
            } else if (type == Long.class) {
                return type.cast(Long.parseLong(input));
            }

            throw new IllegalArgumentException("Unsupported type: " + type.getName());

        } catch (NumberFormatException e) {
            System.err.println("Input format error");
            return null;
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            return null;
        }
    }

    public static Boolean getYNInput(String prompt) {
        System.out.print(Console.Color.Fore.BRIGHT_WHITE + prompt + Console.Color.Style.RESET);

        try {
            String input = StringUtils.formatToLowerCase(scanner.nextLine());
            if (input.equals("y")) {
                return true;
            }
            if (input.equals("n")) {
                return false;
            }
            return null;

        } catch (Exception e) {
            return null;
        }
    }

    public static void closeScanners() {
        scanner.close();
    }

}
