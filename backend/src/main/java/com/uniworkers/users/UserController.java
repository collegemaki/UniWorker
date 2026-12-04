package com.uniworkers.users;

public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public UserService.UserProfile createUser(
            String name,
            String email,
            String role,
            String course,
            String yearLevel) {
        return userService.createUser(name, email, role, course, yearLevel);
    }

    public UserService.UserProfile getUser(long userId) {
        return userService.getUser(userId);
    }

    public UserService.UserProfile updateProfile(
            long userId,
            String name,
            String course,
            String yearLevel) {
        return userService.updateProfile(userId, name, course, yearLevel);
    }
}