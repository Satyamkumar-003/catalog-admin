package com.catalog.admin.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

public final class PasswordUtils {

    private PasswordUtils() {
    }

    public static String hash(String plainPassword, int cost) {
        return BCrypt.withDefaults().hashToString(cost, plainPassword.toCharArray());
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}
