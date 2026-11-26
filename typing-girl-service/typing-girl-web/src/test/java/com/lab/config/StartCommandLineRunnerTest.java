package com.lab.config;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = "server.servlet.context-path=/game")
@ExtendWith(OutputCaptureExtension.class)
class StartCommandLineRunnerTest {
    @LocalServerPort
    private int port;

    @Autowired
    private StartCommandLineRunner startCommandLineRunner;

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Test
    void documentsRawTokenForProtectedOperationsOnly() {
        JsonNode api = testRestTemplate.getForObject("/v3/api-docs/typing-girl", JsonNode.class);
        JsonNode scheme = api.at("/components/securitySchemes/token");
        assertEquals("header", scheme.path("in").asText());
        assertEquals("token", scheme.path("name").asText());
        assertFalse(api.has("security"));
        assertFalse(api.at("/paths/~1api~1auth~1login/post").has("security"));
        assertTrue(api.at("/paths/~1api~1auth~1me/get/security/0").has("token"));
    }

    /**
     * 输出地址必须包含实际端口及应用路径。
     */
    @Test
    void printsBoundAddress(CapturedOutput output) {
        startCommandLineRunner.run();
        String base = "http://localhost:" + port + "/game";
        assertTrue(output.getOut().contains("Local: " + base + "/"));
        assertTrue(output.getOut().contains("Swagger: " + base + "/doc.html"));
    }
}
