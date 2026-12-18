package com.school;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Scanner;

/** Run directly from IntelliJ when creating an admin manually in MySQL. */
public final class AdminPasswordHasher {
    public static void printHash(String password) {
        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("Enter a nonblank password of at most 72 UTF-8 bytes.");
        }
        System.out.println(new BCryptPasswordEncoder().encode(password));
    }

    public static void main(String[] args) {
        Console console = System.console();
        if (console != null && console.isTerminal()) {
            char[] password = console.readPassword("Admin password: ");
            if (password == null) return;
            try {
                printHash(new String(password));
            } finally {
                Arrays.fill(password, '\0');
            }
        } else {
            System.err.println("Enter admin password (input may be visible in this console):");
            Scanner input = new Scanner(System.in);
            if (input.hasNextLine()) printHash(input.nextLine());
        }
    }
}
