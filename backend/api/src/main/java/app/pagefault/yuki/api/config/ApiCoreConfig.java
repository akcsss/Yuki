package app.pagefault.yuki.api.config;

import app.pagefault.yuki.agent.billing.CreditService;
import app.pagefault.yuki.api.auth.AuthService;
import app.pagefault.yuki.api.auth.JwtService;
import app.pagefault.yuki.api.auth.PasswordHasher;
import app.pagefault.yuki.common.crypto.CredentialCipher;
import app.pagefault.yuki.common.redis.RedisKeys;
import app.pagefault.yuki.domain.account.AdminAccountRepository;
import app.pagefault.yuki.domain.account.UserAccountRepository;
import app.pagefault.yuki.domain.account.UserSessionRepository;
import app.pagefault.yuki.domain.billing.CreditRepository;
import app.pagefault.yuki.domain.catalog.ModelCatalogRepository;
import app.pagefault.yuki.persistence.JooqAdminAccountRepository;
import app.pagefault.yuki.persistence.JooqCreditRepository;
import app.pagefault.yuki.persistence.JooqModelCatalogRepository;
import app.pagefault.yuki.persistence.JooqUserAccountRepository;
import app.pagefault.yuki.persistence.JooqUserSessionRepository;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.ObjectMapper;

import java.time.Clock;
import java.time.Duration;

@Configuration
public class ApiCoreConfig {

    @Bean
    public Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    public RedisKeys redisKeys(@Value("${yuki.env:development}") String env) {
        return RedisKeys.of(env);
    }

    @Bean
    public CredentialCipher credentialCipher(
            @Value("${yuki.security.credential-key}") String base64Key,
            @Value("${yuki.security.key-version:v1}") String keyVersion) {
        return CredentialCipher.fromBase64(base64Key, keyVersion);
    }

    @Bean
    public PasswordHasher passwordHasher() {
        return new PasswordHasher();
    }

    @Bean
    public JwtService jwtService(
            @Value("${yuki.auth.jwt-secret}") String secret,
            @Value("${yuki.auth.access-ttl-seconds:3600}") long accessTtlSeconds,
            @Value("${yuki.auth.refresh-ttl-seconds:2592000}") long refreshTtlSeconds,
            ObjectMapper mapper,
            Clock clock) {
        return new JwtService(
                secret,
                Duration.ofSeconds(accessTtlSeconds),
                Duration.ofSeconds(refreshTtlSeconds),
                mapper,
                clock);
    }

    @Bean
    public UserAccountRepository userAccountRepository(DSLContext dsl) {
        return new JooqUserAccountRepository(dsl);
    }

    @Bean
    public UserSessionRepository userSessionRepository(DSLContext dsl) {
        return new JooqUserSessionRepository(dsl);
    }

    @Bean
    public AdminAccountRepository adminAccountRepository(DSLContext dsl) {
        return new JooqAdminAccountRepository(dsl);
    }

    @Bean
    public ModelCatalogRepository modelCatalogRepository(DSLContext dsl) {
        return new JooqModelCatalogRepository(dsl);
    }

    @Bean
    public CreditRepository creditRepository(DSLContext dsl) {
        return new JooqCreditRepository(dsl);
    }

    @Bean
    public CreditService creditService(CreditRepository credits, ModelCatalogRepository catalog, Clock clock) {
        return new CreditService(credits, catalog, clock, CreditService.DEFAULT_RESERVATION_TTL);
    }

    @Bean
    public AuthService authService(
            UserAccountRepository users,
            UserSessionRepository sessions,
            AdminAccountRepository admins,
            CreditRepository credits,
            PasswordHasher passwordHasher,
            JwtService jwtService,
            Clock clock) {
        return new AuthService(users, sessions, admins, credits, passwordHasher, jwtService, clock);
    }

    @Bean
    public ApplicationRunner bootstrapAdminRunner(
            AuthService authService,
            @Value("${YUKI_BOOTSTRAP_ADMIN_EMAIL:}") String email,
            @Value("${YUKI_BOOTSTRAP_ADMIN_PASSWORD:}") String password) {
        return args -> authService.bootstrapAdminIfEmpty(email, password);
    }
}
