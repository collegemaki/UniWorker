package com.uniworkers.admin;

public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    public String openAdminPanel(String email) {
        adminService.requireAdmin(email);
        return "Admin access granted.";
    }
}
