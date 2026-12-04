package br.com.dirceurezende.template.user.application.usecase;

import br.com.dirceurezende.template.user.application.port.in.LoginCommand;
import br.com.dirceurezende.template.user.application.port.in.LoginUseCase;
import br.com.dirceurezende.template.user.application.port.in.TokenPair;
import br.com.dirceurezende.template.user.application.port.out.AccessTokenIssuer;
import br.com.dirceurezende.template.user.application.port.out.PasswordHasher;
import br.com.dirceurezende.template.user.application.port.out.RefreshTokenStore;
import br.com.dirceurezende.template.user.application.port.out.UserRepository;
import br.com.dirceurezende.template.user.domain.DomainValidationException;
import br.com.dirceurezende.template.user.domain.Email;
import br.com.dirceurezende.template.user.domain.PasswordHash;
import br.com.dirceurezende.template.user.domain.User;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

public class LoginUseCaseImpl implements LoginUseCase {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final TokenIssuing tokens;
    private final PasswordHash dummyHash;

    public LoginUseCaseImpl(UserRepository users, PasswordHasher passwordHasher, AccessTokenIssuer accessTokens,
                            RefreshTokenStore refreshTokens, Clock clock, Duration refreshTtl) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.tokens = new TokenIssuing(accessTokens, refreshTokens, clock, refreshTtl);
        this.dummyHash = passwordHasher.hash(UUID.randomUUID().toString());
    }

    @Override
    public Optional<TokenPair> login(LoginCommand command) {
        var activeUser = findByEmail(command.email()).filter(User::isActive);
        String rawPassword = command.rawPassword();
        if (rawPassword == null || activeUser.isEmpty()) {
            // Sempre executa o hash para mitigar enumeração de contas por timing
            passwordHasher.matches(rawPassword != null ? rawPassword : "", dummyHash);
            return Optional.empty();
        }
        User user = activeUser.get();
        if (!passwordHasher.matches(rawPassword, user.passwordHash())) {
            return Optional.empty();
        }
        return Optional.of(tokens.issueFor(user));
    }

    private Optional<User> findByEmail(String email) {
        try {
            return users.findByEmail(new Email(email));
        } catch (DomainValidationException invalidEmail) {
            return Optional.empty();
        }
    }
}
