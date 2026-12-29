package io.github.lunguion.uniquekey.model;

import io.github.lunguion.uniquekey.Unique;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table
@Unique(entity = UserAccount.class, fields = "email")
@Unique(entity = UserAccount.class, fields = "username")
public record UserAccount(
        @Id Long id,
        String email,
        String username,
        String phoneNumber
) {
}

