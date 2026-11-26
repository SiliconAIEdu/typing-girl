package com.lab.config;

import io.lettuce.core.ClientOptions;
import io.lettuce.core.SslOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.data.redis.LettuceClientConfigurationBuilderCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/** 为公网 Redis 连接加载受信任的服务端证书。 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "spring.redis.ssl", havingValue = "true")
public class RedisTlsConfig {
    /** 使用配置中心的证书验证 Redis TLS 连接。 */
    @Bean
    public LettuceClientConfigurationBuilderCustomizer redisTlsCustomizer(@Value("${app.redis.trusted-certificate}") String certificate) {
        byte[] pem = certificate.getBytes(StandardCharsets.US_ASCII);
        SslOptions ssl = SslOptions.builder().trustManager(() -> new ByteArrayInputStream(pem)).build();
        return builder -> builder.clientOptions(ClientOptions.builder().sslOptions(ssl).build());
    }
}
