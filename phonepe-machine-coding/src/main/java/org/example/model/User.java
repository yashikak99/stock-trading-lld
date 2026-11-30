package org.example.model;

import lombok.Getter;

@Getter
public class User {
    private String userId;
    private String userName;
    private String phoneNumber;
    private String email;

    public User(String userId, String userName,
                String phoneNumber, String email) {
        this.userId = userId;
        this.userName = userName;
        this.phoneNumber = phoneNumber;
        this.email = email;
    }
}
