package com.replan.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.net.URI;

@Configuration
public class DataSourceConfig {

    @Value("${DATABASE_URL:}")
    private String databaseUrl;

    // Allow individual JDBC overrides (optional)
    @Value("${spring.datasource.url:}")
    private String jdbcUrl;

    @Value("${spring.datasource.username:}")
    private String dsUsername;

    @Value("${spring.datasource.password:}")
    private String dsPassword;

    // Defaults to PostgreSQL for real deployments, but must stay
    // overridable — application-test.properties sets this to org.h2.Driver
    // so tests can run against an in-memory H2 database; previously this
    // was hardcoded and silently ignored that override, so any test that
    // booted the Spring context tried to load the Postgres driver against
    // an H2 JDBC URL and failed at startup.
    @Value("${spring.datasource.driver-class-name:org.postgresql.Driver}")
    private String driverClassName;

    @Bean
    @Primary
    public DataSource dataSource() {
        String url;
        String username;
        String password;

        // If a JDBC URL was explicitly set, prefer it
        if (!jdbcUrl.isBlank()) {
            url = jdbcUrl;
            username = dsUsername;
            password = dsPassword;
        } else if (!databaseUrl.isBlank()) {
            // Parse PostgreSQL URL: postgresql://user:pass@host:port/dbname[?params]
            try {
                String normalized = databaseUrl
                        .replace("postgres://", "postgresql://");
                URI uri = new URI(normalized);
                String userInfo = uri.getUserInfo();
                if (userInfo != null && userInfo.contains(":")) {
                    String[] parts = userInfo.split(":", 2);
                    username = parts[0];
                    password = parts[1];
                } else {
                    username = userInfo != null ? userInfo : "";
                    password = "";
                }
                int port = uri.getPort() > 0 ? uri.getPort() : 5432;
                String query = uri.getQuery() != null ? "?" + uri.getQuery() : "";
                url = "jdbc:postgresql://" + uri.getHost() + ":" + port + uri.getPath() + query;
            } catch (Exception e) {
                throw new RuntimeException("Failed to parse DATABASE_URL: " + e.getMessage(), e);
            }
        } else {
            throw new IllegalStateException("No database URL configured. Set DATABASE_URL or spring.datasource.url");
        }

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driverClassName);
        config.setMaximumPoolSize(10);
        config.setConnectionTimeout(30000);
        return new HikariDataSource(config);
    }
}
