package com.uniworkers.auth;

import java.util.HashMap;
import java.util.Map;

public class AuthService {

    private final Map<String, String> rolesByEmail = new HashMap<>();

    private static final String SCHOOL_DOMAIN = "@g.batstate-u.edu.ph";

    public AuthService() {
        
        rolesByEmail.put("admin@school.edu", "ADMIN");
    }

    public boolean isSchoolEmail(String email) {
        if (email == null) {
            return false;
        }

        return normalizeEmail(email).endsWith(SCHOOL_DOMAIN);
    }

    public boolean isAdmin(String email) {
        return "ADMIN".equals(rolesByEmail.get(normalizeEmail(email)));
    }

    public String login(String email) {

        String normalizedEmail = normalizeEmail(email);

      
        if (isAdmin(normalizedEmail)) {
            return "ADMIN";
        }

       
        if (!isSchoolEmail(normalizedEmail)) {
            throw new IllegalArgumentException(
                "Use your Batangas State University email ending in @g.batstate-u.edu.ph."
            );
        }

        return rolesByEmail.getOrDefault(normalizedEmail, "STUDENT");
    }

    public void register(String email) {
        String normalizedEmail = normalizeEmail(email);

        if (!normalizedEmail.matches("^[^@\\s]+@g\\.batstate-u\\.edu\\.ph$")) {
            throw new IllegalArgumentException(
                "Use your Batangas State University email ending in @g.batstate-u.edu.ph."
            );
        }
        if (rolesByEmail.containsKey(normalizedEmail)) {
            throw new IllegalArgumentException("This email is already registered.");
        }
        rolesByEmail.put(normalizedEmail, "STUDENT");
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}