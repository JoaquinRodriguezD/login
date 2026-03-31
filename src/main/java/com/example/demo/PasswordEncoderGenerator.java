package com.example.demo;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class PasswordEncoderGenerator {
    public static void main(String[] args) {
        Argon2PasswordEncoder encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();
        String hash = encoder.encode("admin123");
        System.out.println("Encoded password: " + hash);
    }
}
