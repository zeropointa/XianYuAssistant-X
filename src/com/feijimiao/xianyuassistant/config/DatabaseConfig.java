/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.zaxxer.hikari.HikariConfig
 *  com.zaxxer.hikari.HikariDataSource
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.context.annotation.Bean
 *  org.springframework.context.annotation.Configuration
 *  org.springframework.core.io.ClassPathResource
 *  org.springframework.util.FileCopyUtils
 */
package com.feijimiao.xianyuassistant.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.io.File;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.sql.DataSource;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.util.FileCopyUtils;

@Configuration
public class DatabaseConfig {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DatabaseConfig.class);
    @Value(value="${spring.datasource.url:jdbc:sqlite:xianyu_assistant.db}")
    private String databaseUrl;

    @Bean
    public DataSource dataSource() {
        boolean isNewDatabase;
        log.info("\u521d\u59cb\u5316SQLite\u6570\u636e\u5e93...");
        File dbFile = this.resolveDatabaseFile(this.databaseUrl);
        boolean bl = isNewDatabase = dbFile != null && !dbFile.exists();
        if (dbFile != null) {
            File dbDir = dbFile.getParentFile();
            if (dbDir != null && !dbDir.exists()) {
                if (dbDir.mkdirs()) {
                    log.info("\u521b\u5efa\u6570\u636e\u5e93\u76ee\u5f55: {}", (Object)dbDir.getAbsolutePath());
                } else if (!dbDir.exists()) {
                    throw new IllegalStateException("\u6570\u636e\u5e93\u76ee\u5f55\u521b\u5efa\u5931\u8d25: " + dbDir.getAbsolutePath());
                }
            }
            try {
                log.info("\u6570\u636e\u5e93\u6587\u4ef6\u8def\u5f84: {}", (Object)dbFile.getCanonicalPath());
            }
            catch (Exception e) {
                log.warn("\u83b7\u53d6\u6570\u636e\u5e93\u6587\u4ef6\u7edd\u5bf9\u8def\u5f84\u5931\u8d25: {}", (Object)e.getMessage());
                log.info("\u6570\u636e\u5e93\u6587\u4ef6\u8def\u5f84(\u76f8\u5bf9\u8def\u5f84): {}", (Object)dbFile.getPath());
            }
        }
        HikariConfig hikariConfig = new HikariConfig();
        hikariConfig.setDriverClassName("org.sqlite.JDBC");
        hikariConfig.setJdbcUrl(this.databaseUrl);
        hikariConfig.setMaximumPoolSize(1);
        hikariConfig.setMinimumIdle(1);
        hikariConfig.setConnectionTimeout(15000L);
        hikariConfig.setPoolName("xianyu-sqlite");
        hikariConfig.setConnectionInitSql("PRAGMA busy_timeout=10000");
        HikariDataSource dataSource = new HikariDataSource(hikariConfig);
        this.initializeSqlitePragmas((DataSource)dataSource);
        this.initDatabase((DataSource)dataSource, dbFile, isNewDatabase);
        log.info("SQLite\u6570\u636e\u5e93\u521d\u59cb\u5316\u5b8c\u6210");
        return dataSource;
    }

    private File resolveDatabaseFile(String jdbcUrl) {
        if (jdbcUrl == null || !jdbcUrl.startsWith("jdbc:sqlite:")) {
            return null;
        }
        String dbPath = jdbcUrl.substring("jdbc:sqlite:".length());
        int queryIndex = dbPath.indexOf(63);
        if (queryIndex >= 0) {
            dbPath = dbPath.substring(0, queryIndex);
        }
        if (dbPath.isEmpty() || ":memory:".equalsIgnoreCase(dbPath) || dbPath.startsWith("file::memory:")) {
            return null;
        }
        return new File(dbPath);
    }

    private void initializeSqlitePragmas(DataSource dataSource) {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();){
            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute("PRAGMA busy_timeout=10000");
            statement.execute("PRAGMA synchronous=NORMAL");
            statement.execute("PRAGMA foreign_keys=ON");
            statement.execute("PRAGMA temp_store=MEMORY");
        }
        catch (Exception e) {
            throw new RuntimeException("\u521d\u59cb\u5316SQLite WAL\u4e0e\u8fde\u63a5\u53c2\u6570\u5931\u8d25", e);
        }
    }

    private void initDatabase(DataSource dataSource, File dbFile, boolean isNewDatabase) {
        try {
            if (dbFile != null) {
                if (isNewDatabase) {
                    log.info("\u6570\u636e\u5e93\u6587\u4ef6\u4e0d\u5b58\u5728\uff0c\u5c06\u521b\u5efa\u65b0\u6570\u636e\u5e93: {}", (Object)dbFile.getAbsolutePath());
                } else {
                    log.info("\u4f7f\u7528\u73b0\u6709\u6570\u636e\u5e93\u6587\u4ef6: {}", (Object)dbFile.getAbsolutePath());
                }
            }
            ClassPathResource resource = new ClassPathResource("sql/schema.sql");
            String sql = FileCopyUtils.copyToString((Reader)new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8));
            try (Connection conn = dataSource.getConnection();
                 Statement stmt = conn.createStatement();){
                List<String> statements = this.splitSqlStatements(sql);
                int executedCount = 0;
                for (String sqlStatement : statements) {
                    String cleanSql = this.removeComments(sqlStatement.trim());
                    if (cleanSql.isEmpty() || this.shouldSkipUniqueAccountIndex(stmt, cleanSql)) continue;
                    try {
                        stmt.execute(cleanSql);
                        ++executedCount;
                        log.debug("\u6267\u884cSQL\u6210\u529f: {}", (Object)cleanSql.substring(0, Math.min(50, cleanSql.length())));
                    }
                    catch (Exception e) {
                        log.error("\u6267\u884cSQL\u5931\u8d25: {}", (Object)cleanSql, (Object)e);
                        throw e;
                    }
                }
                if (isNewDatabase) {
                    log.info("\u6570\u636e\u5e93\u8868\u7ed3\u6784\u521b\u5efa\u6210\u529f\uff0c\u6267\u884c\u4e86 {} \u6761SQL\u8bed\u53e5", (Object)executedCount);
                } else {
                    log.info("\u6570\u636e\u5e93\u8868\u7ed3\u6784\u68c0\u67e5\u5b8c\u6210\uff0c\u6267\u884c\u4e86 {} \u6761SQL\u8bed\u53e5", (Object)executedCount);
                }
            }
            this.verifyTables(dataSource);
        }
        catch (Exception e) {
            log.error("\u521d\u59cb\u5316\u6570\u636e\u5e93\u5931\u8d25", (Throwable)e);
            throw new RuntimeException("\u521d\u59cb\u5316\u6570\u636e\u5e93\u5931\u8d25: " + e.getMessage(), e);
        }
    }

    private boolean shouldSkipUniqueAccountIndex(Statement statement, String sql) throws Exception {
        String duplicateQuery;
        String indexName;
        String normalized = sql.toUpperCase(Locale.ROOT);
        if (normalized.contains("IDX_ACCOUNT_UNB_UNIQUE")) {
            indexName = "idx_account_unb_unique";
            duplicateQuery = "SELECT COUNT(*) FROM (SELECT unb FROM xianyu_account WHERE unb IS NOT NULL AND TRIM(unb) != '' GROUP BY unb HAVING COUNT(*) > 1)";
        } else if (normalized.contains("IDX_COOKIE_ACCOUNT_ID_UNIQUE")) {
            indexName = "idx_cookie_account_id_unique";
            duplicateQuery = "SELECT COUNT(*) FROM (SELECT xianyu_account_id FROM xianyu_cookie GROUP BY xianyu_account_id HAVING COUNT(*) > 1)";
        } else {
            return false;
        }
        try (ResultSet resultSet = statement.executeQuery(duplicateQuery);){
            int duplicateGroups;
            int n = duplicateGroups = resultSet.next() ? resultSet.getInt(1) : 0;
            if (duplicateGroups > 0) {
                log.warn("\u68c0\u6d4b\u5230 {} \u4e2a\u91cd\u590d\u952e\u7ec4\uff0c\u8df3\u8fc7\u552f\u4e00\u7d22\u5f15 {}\uff1b\u4e0d\u4f1a\u81ea\u52a8\u5220\u9664\u8d26\u53f7\u6216 Cookie \u6570\u636e", (Object)duplicateGroups, (Object)indexName);
                boolean bl = true;
                return bl;
            }
        }
        return false;
    }

    private List<String> splitSqlStatements(String sql) {
        ArrayList<String> statements = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        boolean inTrigger = false;
        for (String line : sql.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("--")) continue;
            if (trimmed.toUpperCase().startsWith("CREATE TRIGGER")) {
                inTrigger = true;
                current = new StringBuilder();
            }
            current.append(line).append("\n");
            if (inTrigger) {
                if (!trimmed.toUpperCase().equals("END;") && !trimmed.equals("END;")) continue;
                statements.add(current.toString().trim());
                current = new StringBuilder();
                inTrigger = false;
                continue;
            }
            if (!trimmed.endsWith(";")) continue;
            statements.add(current.toString().trim());
            current = new StringBuilder();
        }
        String remaining = current.toString().trim();
        if (!remaining.isEmpty()) {
            statements.add(remaining);
        }
        return statements;
    }

    private String removeComments(String sql) {
        if (sql == null || sql.isEmpty()) {
            return "";
        }
        StringBuilder result = new StringBuilder();
        for (String line : sql.split("\n")) {
            String trimmedLine = line.trim();
            if (trimmedLine.startsWith("--") || trimmedLine.isEmpty()) continue;
            result.append(line).append("\n");
        }
        return result.toString().trim();
    }

    private void verifyTables(DataSource dataSource) {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement();){
            ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'");
            log.info("\u6570\u636e\u5e93\u8868\u5217\u8868:");
            while (rs.next()) {
                String tableName = rs.getString("name");
                log.info("  - {}", (Object)tableName);
            }
        }
        catch (Exception e) {
            log.error("\u9a8c\u8bc1\u6570\u636e\u5e93\u8868\u5931\u8d25", (Throwable)e);
        }
    }
}

