package com.learn.springuniquekey.model;

import com.learn.springuniquekey.annotation.UniqueReactive;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table
@UniqueReactive(entity = UserAccount.class, fields = "email")
@UniqueReactive(entity = UserAccount.class, fields = "username")
public record UserAccount(
        @Id Long id,
        String email,
        String username,
        String phoneNumber
) {
}

