package com.pronoleague.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.pronoleague.backend.domain.port.in.RegisterUserUseCase;
import com.pronoleague.backend.domain.port.out.PasswordHasher;
import com.pronoleague.backend.domain.port.out.UserRepository;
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
}
