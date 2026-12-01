package com.design.shortenurl.config;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

@Component
public class SqlMigrationRunner implements ApplicationRunner {
    private static final Pattern NAME = Pattern.compile("V_\\d{3}_\\d{3}_[A-Z0-9_]+_(DDL|DML)_\\d{3}\\.sql");
    private final DataSource dataSource;
    private final JdbcTemplate jdbc;

    public SqlMigrationRunner(DataSource dataSource, JdbcTemplate jdbc) {
        this.dataSource = dataSource;
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        jdbc.execute("CREATE TABLE IF NOT EXISTS schema_migrations (filename VARCHAR(255) PRIMARY KEY)");
        Resource[] resources = new PathMatchingResourcePatternResolver()
                .getResources("classpath*:sql/V_*.sql");
        Arrays.sort(resources, Comparator.comparing(Resource::getFilename));

        for (Resource resource : resources) {
            String filename = resource.getFilename();
            if (filename == null || !NAME.matcher(filename).matches()) {
                throw new IllegalStateException("Invalid migration filename: " + filename);
            }
            Integer count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM schema_migrations WHERE filename = ?", Integer.class, filename);
            if (count != null && count > 0) {
                continue;
            }
            try (var connection = dataSource.getConnection()) {
                ScriptUtils.executeSqlScript(connection, resource);
                jdbc.update("INSERT INTO schema_migrations (filename) VALUES (?)", filename);
            }
        }
    }
}
