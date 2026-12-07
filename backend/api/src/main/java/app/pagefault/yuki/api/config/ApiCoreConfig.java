package app.pagefault.yuki.api.config;

import app.pagefault.yuki.agent.billing.CreditService;
import app.pagefault.yuki.agent.context.ContextItemCodec;
import app.pagefault.yuki.api.auth.AuthService;
import app.pagefault.yuki.api.auth.JwtService;
import app.pagefault.yuki.api.auth.PasswordHasher;
import app.pagefault.yuki.api.conversation.ApiRunCancellationPort;
import app.pagefault.yuki.api.conversation.ConversationService;
import app.pagefault.yuki.api.stream.ApiRunEventPublisher;
import app.pagefault.yuki.common.crypto.CredentialCipher;
import app.pagefault.yuki.common.redis.RedisKeys;
import app.pagefault.yuki.domain.account.AdminAccountRepository;
import app.pagefault.yuki.domain.account.UserAccountRepository;
import app.pagefault.yuki.domain.account.UserSessionRepository;
import app.pagefault.yuki.domain.agent.AgentRunRepository;
import app.pagefault.yuki.domain.agent.ContextRepository;
import app.pagefault.yuki.domain.agent.RunCancellationPort;
import app.pagefault.yuki.domain.agent.RunEventPublisher;
import app.pagefault.yuki.domain.billing.CreditRepository;
import app.pagefault.yuki.domain.catalog.ModelCatalogRepository;
import app.pagefault.yuki.domain.conversation.ConversationRepository;
import app.pagefault.yuki.domain.conversation.FolderRepository;
import app.pagefault.yuki.domain.desktop.DesktopProvider;
import app.pagefault.yuki.domain.outbox.OutboxRepository;
import app.pagefault.yuki.domain.workspace.ObjectStoragePort;
import app.pagefault.yuki.domain.workspace.WorkspaceFileSystem;
import app.pagefault.yuki.domain.workspace.WorkspaceNodeRepository;
import app.pagefault.yuki.execution.desktop.DisabledDesktopProvider;
import app.pagefault.yuki.execution.workspace.InMemoryObjectStorage;
import app.pagefault.yuki.execution.workspace.ManagedWorkspaceFileSystem;
import app.pagefault.yuki.execution.workspace.S3ObjectStorage;
import app.pagefault.yuki.persistence.JooqAdminAccountRepository;
import app.pagefault.yuki.persistence.JooqAgentRunRepository;
import app.pagefault.yuki.persistence.JooqContextRepository;
import app.pagefault.yuki.persistence.JooqConversationRepository;
import app.pagefault.yuki.persistence.JooqCreditRepository;
import app.pagefault.yuki.persistence.JooqFolderRepository;
import app.pagefault.yuki.persistence.JooqModelCatalogRepository;
import app.pagefault.yuki.persistence.JooqOutboxRepository;
import app.pagefault.yuki.persistence.JooqUserAccountRepository;
import app.pagefault.yuki.persistence.JooqUserSessionRepository;
import app.pagefault.yuki.persistence.JooqWorkspaceNodeRepository;
import org.jooq.DSLContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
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
    public FolderRepository folderRepository(DSLContext dsl) {
        return new JooqFolderRepository(dsl);
    }

    @Bean
    public ConversationRepository conversationRepository(DSLContext dsl) {
        return new JooqConversationRepository(dsl);
    }

    @Bean
    public AgentRunRepository agentRunRepository(DSLContext dsl) {
        return new JooqAgentRunRepository(dsl);
    }

    @Bean
    public ContextRepository contextRepository(DSLContext dsl) {
        return new JooqContextRepository(dsl);
    }

    @Bean
    public OutboxRepository outboxRepository(DSLContext dsl) {
        return new JooqOutboxRepository(dsl);
    }

    @Bean
    public WorkspaceNodeRepository workspaceNodeRepository(DSLContext dsl) {
        return new JooqWorkspaceNodeRepository(dsl);
    }

    @Bean
    public ObjectStoragePort apiObjectStorage(
            @Value("${yuki.workspace.storage:s3}") String storageMode,
            @Value("${yuki.s3.endpoint:http://localhost:9000}") String endpoint,
            @Value("${yuki.s3.region:us-east-1}") String region,
            @Value("${yuki.s3.access-key:yuki}") String accessKey,
            @Value("${yuki.s3.secret-key:yukirustfssecret}") String secretKey,
            @Value("${yuki.s3.bucket:yuki-workspaces}") String bucket) {
        if ("memory".equalsIgnoreCase(storageMode)) {
            return new InMemoryObjectStorage();
        }
        return new S3ObjectStorage(endpoint, region, accessKey, secretKey, bucket);
    }

    @Bean
    public RunEventPublisher apiRunEventPublisher(StringRedisTemplate redis, RedisKeys keys) {
        return new ApiRunEventPublisher(redis, keys);
    }

    @Bean
    public WorkspaceFileSystem workspaceFileSystem(
            WorkspaceNodeRepository repository,
            ObjectStoragePort objectStorage,
            RunEventPublisher eventPublisher,
            ObjectMapper mapper) {
        return new ManagedWorkspaceFileSystem(repository, objectStorage, eventPublisher, mapper);
    }

    @Bean
    public DesktopProvider desktopProvider() {
        return new DisabledDesktopProvider();
    }

    @Bean
    public RunCancellationPort apiRunCancellationPort(StringRedisTemplate redis, RedisKeys keys) {
        return new ApiRunCancellationPort(redis, keys);
    }

    @Bean
    public ContextItemCodec contextItemCodec(ObjectMapper mapper) {
        return new ContextItemCodec(mapper);
    }

    @Bean
    public ConversationService conversationService(
            FolderRepository folders,
            ConversationRepository conversations,
            AgentRunRepository runs,
            ContextRepository contexts,
            OutboxRepository outbox,
            RunCancellationPort cancellationPort,
            ContextItemCodec codec,
            ObjectMapper mapper) {
        return new ConversationService(
                folders, conversations, runs, contexts, outbox, cancellationPort, codec, mapper);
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
