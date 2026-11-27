package com.lab.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.web.ServerProperties;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * 启动完成后打印应用名、运行环境和本地访问入口。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StartCommandLineRunner implements CommandLineRunner {
    private static final String APPLICATION_NAME = "spring.application.name";
    private static final String LOCAL_PORT = "local.server.port";
    private static final String DOC_PATH = "/doc.html";
    private static final String WEB_RESOURCES = "classpath:/META-INF/resources";

    private final WebApplicationContext webApplicationContext;
    private final ServerProperties serverProperties;

    /**
     * 使用实际监听端口和 Servlet 上下文路径生成地址，支持随机端口。
     */
    @Override
    public void run(String... args) {
        Environment environment = webApplicationContext.getEnvironment();
        String port = environment.getProperty(LOCAL_PORT);
        // 仅在内嵌服务器实际监听后发布访问地址。
        if (port == null) {
            return;
        }
        String[] profiles = environment.getActiveProfiles();
        String profileNames = String.join(",", profiles.length == 0 ? environment.getDefaultProfiles() : profiles);
        String scheme = serverProperties.getSsl() != null && serverProperties.getSsl().isEnabled() ? "https" : "http";
        String baseUrl = scheme + "://localhost:" + port + webApplicationContext.getServletContext().getContextPath();
        String docs = webApplicationContext.getResource(WEB_RESOURCES + DOC_PATH).exists() ? "\n\tSwagger: " + baseUrl + DOC_PATH : "";
        log.info("\n----------------------------------------------------------\n\tApplication 【{}】 is running!\n\tActive Profiles: {}\n\tLocal: {}/{}\n----------------------------------------------------------", environment.getProperty(APPLICATION_NAME, webApplicationContext.getApplicationName()), profileNames, baseUrl, docs);
    }
}
