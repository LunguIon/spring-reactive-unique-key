package com.learn.springuniquekey.web;


import com.learn.springuniquekey.facade.ReactiveValidator;
import com.learn.springuniquekey.model.UserAccount;
import com.learn.springuniquekey.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/users")
public class UserAccountController {

    private final UserAccountRepository userAccountRepository;
    private final ReactiveValidator validator;


    public UserAccountController(UserAccountRepository userAccountRepository, ReactiveValidator validator) {
        this.userAccountRepository = userAccountRepository;
        this.validator = validator;
    }

    @PostMapping()
    @ResponseStatus(HttpStatus.CREATED)
    public Mono<UserAccount> signUp(@RequestBody Mono<SignUpRequest> request) {
        return request
                .flatMap(validator::validate)
                .map(SignUpRequest::toEntity)
                .flatMap(userAccountRepository::save);
    }


}
