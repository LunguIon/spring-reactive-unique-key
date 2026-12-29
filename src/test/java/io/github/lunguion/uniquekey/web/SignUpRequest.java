package io.github.lunguion.uniquekey.web;

import io.github.lunguion.uniquekey.Unique;
import io.github.lunguion.uniquekey.model.UserAccount;

@Unique(entity = UserAccount.class, fields = "email")
@Unique(entity = UserAccount.class, fields = "username")
public record SignUpRequest(String email, String username) {
    UserAccount toEntity() {
        return new UserAccount(null, email, username, null);
    }
}
