package com.ttta.utils;

public class StringUtils {

    /**
     * Checks the validity of the source text as a login according to standard criteria
     *
     * @param login The original text with the login that will be verified
     * @return Is the login valid (Boolean)
     */
    public static boolean isValidLogin(String login) {
        if (login == null || login.isEmpty()) {
            return false;
        }
        
        if (login.length() < 3 || login.length() > 16) {
            return false;
        }
        
        // Regular expression:
        // ^ - start of string
        // [a-zA-Z] - first character must be a letter
        // [a-zA-Z0-9_-]* - followed by letters, numbers, underscores, or hyphens
        // $ - end of string
        String loginPattern = "^[a-zA-Z][a-zA-Z0-9_-]*$";
        return login.matches(loginPattern);
    }

    /**
     * Checks the validity of the source text as a password according to standard criteria
     *
     * @param password Source text with the password to be checked
     * @return Is the password valid (Boolean)
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.isEmpty()) {
            return false;
        }
        
        // Check minimum length
        if (password.length() < 8) {
            return false;
        }
        
        // Check for capital letter
        if (!password.matches(".*[A-Z].*")) {
            return false;
        }
        
        // Check for lowercase letters
        if (!password.matches(".*[a-z].*")) {
            return false;
        }
        
        // Check for numbers
        if (!password.matches(".*\\d.*")) {
            return false;
        }
        
        // Check for special characters
        if (!password.matches(".*[@#$%^&+=!*()_\\-.].*")) {
            return false;
        }
        
        return true;
    }

    /**
     * Checks the validity of a category name.
     *
     * @param name Category name
     * @return Is the name valid (Boolean)
     */
    public static boolean isValidCategoryName(String name) {
        if (name == null || name.isBlank()) {
            return false;
        }
        if (name.length() < 3 || name.length() > 32) {
            return false;
        }
        return name.matches("^[a-zA-Z0-9 _-]+$");
    }
    
    /**
     * Removes extra spaces on the left and right sides and returns them in lowercase.
     *
     * @param str The text that needs to be formatted
     * @return Formatted text (String)
     */
    public static String formatToLowerCase(String str) {
        return str.strip().toLowerCase();
    }
}
