//Chứa thông tin gửi lên từ form login (email, password).
package com.petcare.shen.dto;

public class LoginRequest {
    private String email;
    private String password;

    // --- Constructor Rỗng ---
    public LoginRequest() {
    }

    // --- Constructor Đầy đủ (Tùy chọn, để tiện dùng) ---
    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    // --- Getters and Setters ---
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}