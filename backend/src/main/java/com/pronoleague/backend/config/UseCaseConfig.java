package com.pronoleague.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pronoleague.backend.domain.port.in.GetCurrentUserUseCase;
import com.pronoleague.backend.domain.port.in.LoginUseCase;
import com.pronoleague.backend.domain.port.in.RegisterUserUseCase;
import com.pronoleague.backend.domain.port.out.PasswordHasher;
import com.pronoleague.backend.domain.port.out.TokenIssuer;
import com.pronoleague.backend.domain.port.out.UserRepository;
import com.pronoleague.backend.domain.service.GetCurrentUserService;
import com.pronoleague.backend.domain.service.LoginService;
import com.pronoleague.backend.domain.service.RegisterUserService;

/**
 * Le "câblage" : c'est ici, et seulement ici, que le domaine (Java pur) est branché sur Spring.
 * Spring fournit les adaptateurs (UserRepositoryAdapter, BCryptPasswordHasher) aux ports.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    RegisterUserUseCase registerUserUseCase(UserRepository userRepository, PasswordHasher passwordHasher) {
        return new RegisterUserService(userRepository, passwordHasher);
    }

    @Bean
    LoginUseCase loginUseCase(UserRepository userRepository, PasswordHasher passwordHasher, TokenIssuer tokenIssuer) {
        return new LoginService(userRepository, passwordHasher, tokenIssuer);
    }

    @Bean
    GetCurrentUserUseCase getCurrentUserUseCase(UserRepository userRepository) {
        return new GetCurrentUserService(userRepository);
    }
}
