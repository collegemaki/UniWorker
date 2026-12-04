package com.uniworkers.admin;

import com.uniworkers.auth.AuthService;

public class AdminService {
    private final AuthService authService;

    public AdminService(AuthService authService) {
        this.authService = authService;
    }

    public void requireAdmin(String email) {
        if (!authService.isAdmin(email)) {
            throw new IllegalArgumentException("Admin access required.");
        }
    }
}
