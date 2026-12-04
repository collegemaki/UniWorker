package com.uniworkers.users;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class UserService {
    private final Map<Long, UserProfile> users = new LinkedHashMap<>();
    private long nextId = 1;

    public UserProfile createUser(
            String name,
            String email,
            String role,
            String course,
            String yearLevel) {

        String cleanName = requireText(name, "Name");
        String cleanEmail = requireText(email, "Email").toLowerCase(Locale.ROOT);
        String cleanRole = requireText(role, "Role").toUpperCase(Locale.ROOT);

        if (!cleanEmail.endsWith("@school.edu")) {
            throw new IllegalArgumentException("Use a school email ending in @school.edu.");
        }

        if (!cleanRole.equals("STUDENT") && !cleanRole.equals("WORKER")) {
            throw new IllegalArgumentException("Role must be STUDENT or WORKER.");
        }

        for (UserProfile user : users.values()) {
            if (user.getEmail().equals(cleanEmail)) {
                throw new IllegalArgumentException("That email is already registered.");
            }
        }

        UserProfile user = new UserProfile(
                nextId++,
                cleanName,
                cleanEmail,
                cleanRole,
                cleanOptional(course),
                cleanOptional(yearLevel));

        users.put(user.getId(), user);
        return user;
    }

    public UserProfile getUser(long userId) {
        UserProfile user = users.get(userId);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        return user;
    }

    public UserProfile updateProfile(
            long userId,
            String name,
            String course,
            String yearLevel) {

        UserProfile existingUser = getUser(userId);
        UserProfile updatedUser = new UserProfile(
                existingUser.getId(),
                requireText(name, "Name"),
                existingUser.getEmail(),
                existingUser.getRole(),
                cleanOptional(course),
                cleanOptional(yearLevel));

        users.put(userId, updatedUser);
        return updatedUser;
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required.");
        }
        return value.trim();
    }

    private String cleanOptional(String value) {
        return value == null ? "" : value.trim();
    }

    public static class UserProfile {
        private final long id;
        private final String name;
        private final String email;
        private final String role;
        private final String course;
        private final String yearLevel;

        private UserProfile(
                long id,
                String name,
                String email,
                String role,
                String course,
                String yearLevel) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.role = role;
            this.course = course;
            this.yearLevel = yearLevel;
        }

        public long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getEmail() {
            return email;
        }

        public String getRole() {
            return role;
        }

        public String getCourse() {
            return course;
        }

        public String getYearLevel() {
            return yearLevel;
        }
    }
}