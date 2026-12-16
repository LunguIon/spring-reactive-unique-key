package com.learn.springuniquekey.web;

import com.learn.springuniquekey.annotation.UniqueReactive;
import com.learn.springuniquekey.model.UserAccount;

@UniqueReactive(entity = UserAccount.class, fields = "email")
@UniqueReactive(entity = UserAccount.class, fields = "username")
public record SignUpRequest(String email, String username) {
    UserAccount toEntity() {
        return new UserAccount(null, email, username, null);
    }
}
