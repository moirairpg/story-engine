package me.moirai.storyengine;

import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.client.RestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import me.moirai.storyengine.common.testutil.DbTestHelper;
import me.moirai.storyengine.core.port.outbound.adventure.ChronicleVectorSearchPort;
import me.moirai.storyengine.core.port.outbound.adventure.LorebookVectorSearchPort;
import me.moirai.storyengine.core.port.outbound.character.PlayerCharacterVectorSearchPort;
import me.moirai.storyengine.core.port.outbound.discord.DiscordAuthenticationPort;
import me.moirai.storyengine.core.port.outbound.generation.EmbeddingPort;
import me.moirai.storyengine.core.port.outbound.generation.ActionEvaluationPort;
import me.moirai.storyengine.core.port.outbound.generation.TextCompletionPort;
import me.moirai.storyengine.core.port.outbound.generation.TextModerationPort;
import me.moirai.storyengine.core.port.outbound.storage.StoragePort;
import me.moirai.storyengine.infrastructure.config.DiscordApiConfig;
import me.moirai.storyengine.infrastructure.config.OpenAiApiConfig;
import me.moirai.storyengine.infrastructure.config.QdrantConfig;
import software.amazon.awssdk.services.s3.S3Client;

@ActiveProfiles({ "test", "prompts" })
@SpringBootTest(classes = MoiraiApplication.class)
public abstract class AbstractDatabaseIntegrationTest {

    @Autowired
    private DbTestHelper dbTestHelper;

    @Mock
    private DiscordAuthenticationPort discordAuthenticationPort;

    @MockitoBean
    private TextCompletionPort textCompletionPort;

    @MockitoBean
    private ActionEvaluationPort actionEvaluationPort;

    @MockitoBean
    private TextModerationPort textModerationPort;

    @MockitoBean
    private EmbeddingPort embeddingPort;

    @MockitoBean
    private LorebookVectorSearchPort vectorSearchPort;

    @MockitoBean
    private ChronicleVectorSearchPort chronicleVectorSearchPort;

    @MockitoBean
    private PlayerCharacterVectorSearchPort playerCharacterVectorSearchPort;

    @MockitoBean
    private OpenAiApiConfig openAiApiConfig;

    @MockitoBean
    private DiscordApiConfig discordApiConfig;

    @MockitoBean
    private QdrantConfig qdrantConfig;

    @MockitoBean
    private QdrantClient qdrantClient;

    @MockitoBean
    private QdrantGrpcClient qdrantGrpcClient;

    @MockitoBean
    private RestClient discordClient;

    @MockitoBean
    private RestClient openAiClient;

    @MockitoBean
    private S3Client s3Client;

    @MockitoBean
    private StoragePort storagePort;

    @MockitoBean
    private ApplicationRunner initStorageBucket;

    @MockitoBean
    private ApplicationRunner initLorebookCollection;

    @MockitoBean
    private ApplicationRunner initChronicleCollection;

    @MockitoBean
    private ApplicationRunner initPlayerCharacterCollection;

    private static final String POSTGRES_IMAGE_NAME = "postgres:19-alpine";

    @SuppressWarnings("resource")
    static PostgreSQLContainer container = new PostgreSQLContainer(POSTGRES_IMAGE_NAME)
            .withDatabaseName("moirai")
            .withUsername("moirai")
            .withPassword("moirai");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {

        container.start();

        registry.add("spring.datasource.url", container::getJdbcUrl);
        registry.add("spring.datasource.username", container::getUsername);
        registry.add("spring.datasource.password", container::getPassword);
    }

    protected <T> T insert(Object value, Class<T> type) {
        return dbTestHelper.insert(value, type);
    }

    protected <T> T clearAndInsert(Object value, Class<T> type) {
        return dbTestHelper.clearAndInsert(value, type);
    }

    protected <T> void update(Object value, Long primaryKeyValue, Class<T> type) {
        dbTestHelper.update(value, primaryKeyValue, type);
    }

    protected <T> void clear(Class<T> type) {
        dbTestHelper.clear(type);
    }

    protected void clearDatabase() {
        dbTestHelper.clearDatabase();
    }
}
