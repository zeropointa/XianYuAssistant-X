/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.beans.factory.annotation.Autowired
 *  org.springframework.boot.context.event.ApplicationReadyEvent
 *  org.springframework.context.ApplicationListener
 *  org.springframework.core.env.Environment
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.config;

import com.feijimiao.xianyuassistant.config.SqlSchemaParser;
import java.io.File;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.sql.DataSource;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitListener
implements ApplicationListener<ApplicationReadyEvent> {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(DatabaseInitListener.class);
    @Autowired
    private DataSource dataSource;
    @Autowired
    private SqlSchemaParser schemaParser;
    @Autowired
    private Environment environment;
    private static final String SCHEMA_FILE = "sql/schema.sql";

    public void onApplicationEvent(ApplicationReadyEvent event) {
        Connection conn;
        try {
            conn = this.dataSource.getConnection();
            try {
                String url = conn.getMetaData().getURL();
                String dbPath = url.replace("jdbc:sqlite:", "");
                File dbFile = new File(dbPath);
                log.info("\u6570\u636e\u5e93\u6587\u4ef6\u8def\u5f84: {}", (Object)dbFile.getCanonicalPath());
            }
            finally {
                if (conn != null) {
                    conn.close();
                }
            }
        }
        catch (Exception e) {
            log.warn("\u83b7\u53d6\u6570\u636e\u5e93\u6587\u4ef6\u8def\u5f84\u5931\u8d25: {}", (Object)e.getMessage());
        }
        log.info("=".repeat(60));
        log.info("\u5f00\u59cb\u68c0\u67e5\u6570\u636e\u5e93\u8868\u548c\u5b57\u6bb5\uff08\u57fa\u4e8eschema.sql\uff09...");
        log.info("=".repeat(60));
        try {
            conn = this.dataSource.getConnection();
            try (Statement stmt = conn.createStatement();){
                log.info("\ud83d\udcc4 \u89e3\u6790Schema\u6587\u4ef6: {}", (Object)SCHEMA_FILE);
                SqlSchemaParser.SchemaDefinition schema = this.schemaParser.parseSchemaFile(SCHEMA_FILE);
                this.checkAndCreateTables(stmt, schema);
                this.ensureColumnExists(conn, "xianyu_account", "auto_connect", "TINYINT DEFAULT 1");
                this.checkAndAddColumns(stmt, schema);
                this.checkAndCreateIndexes(stmt, schema);
                this.checkAndCreateTriggers(stmt, schema);
                log.info("=".repeat(60));
                log.info("\u6570\u636e\u5e93\u8868\u548c\u5b57\u6bb5\u5df2\u5b8c\u5584\uff0c\u5f00\u59cb\u68c0\u67e5\u6570\u636e\u5e93\u5b8c\u6574\u6027...");
                log.info("=".repeat(60));
                this.verifyDatabase(stmt);
                log.info("=".repeat(60));
                log.info("\u2705 \u6570\u636e\u5e93\u5b8c\u6574\u6027\u68c0\u67e5\u5b8c\u6210\uff0c\u7cfb\u7edf\u5c31\u7eea\uff01");
                log.info("=".repeat(60));
                this.printAccessUrl();
            }
            finally {
                if (conn != null) {
                    conn.close();
                }
            }
        }
        catch (Exception e) {
            log.error("\u6570\u636e\u5e93\u521d\u59cb\u5316\u5931\u8d25", (Throwable)e);
        }
    }

    private void checkAndCreateTables(Statement stmt, SqlSchemaParser.SchemaDefinition schema) throws Exception {
        log.info("\ud83d\udd0d \u68c0\u67e5\u6570\u636e\u5e93\u8868...");
        HashSet<String> existingTables = new HashSet<String>();
        ResultSet tables = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%'");
        while (tables.next()) {
            existingTables.add(tables.getString("name"));
        }
        tables.close();
        int createdCount = 0;
        for (Map.Entry<String, SqlSchemaParser.TableDefinition> entry : schema.getTables().entrySet()) {
            String tableName = entry.getKey();
            SqlSchemaParser.TableDefinition table = entry.getValue();
            if (!existingTables.contains(tableName)) {
                log.info("  \u2795 \u521b\u5efa\u8868: {}", (Object)tableName);
                stmt.execute(table.getCreateSql());
                ++createdCount;
                continue;
            }
            log.info("  \u2713 \u8868\u5df2\u5b58\u5728: {}", (Object)tableName);
        }
        if (createdCount > 0) {
            log.info("\u2705 \u521b\u5efa\u4e86 {} \u4e2a\u65b0\u8868", (Object)createdCount);
        }
    }

    private void checkAndAddColumns(Statement stmt, SqlSchemaParser.SchemaDefinition schema) throws Exception {
        log.info("\ud83d\udd0d \u68c0\u67e5\u8868\u5b57\u6bb5...");
        int addedCount = 0;
        int checkedCount = 0;
        for (Map.Entry<String, SqlSchemaParser.TableDefinition> entry : schema.getTables().entrySet()) {
            String tableName = entry.getKey();
            SqlSchemaParser.TableDefinition table = entry.getValue();
            if (!this.tableExists(stmt, tableName)) {
                log.debug("  \u23ed\ufe0f \u8868\u4e0d\u5b58\u5728\uff0c\u8df3\u8fc7\u5b57\u6bb5\u68c0\u67e5: {}", (Object)tableName);
                continue;
            }
            Set<String> existingColumns = this.getTableColumns(stmt, tableName);
            log.debug("  \ud83d\udccb \u8868 {} \u73b0\u6709\u5b57\u6bb5: {}", (Object)tableName, existingColumns);
            List<SqlSchemaParser.ColumnDefinition> schemaColumns = table.getColumns();
            log.debug("  \ud83d\udcc4 \u8868 {} Schema\u5b9a\u4e49\u5b57\u6bb5\u6570: {}", (Object)tableName, (Object)schemaColumns.size());
            for (SqlSchemaParser.ColumnDefinition column : schemaColumns) {
                ++checkedCount;
                String columnName = column.getName().toLowerCase();
                if (!existingColumns.contains(columnName)) {
                    log.info("  \u2795 \u6dfb\u52a0\u5b57\u6bb5: {}.{}", (Object)tableName, (Object)column.getName());
                    StringBuilder alterSql = new StringBuilder();
                    alterSql.append("ALTER TABLE ").append(tableName);
                    alterSql.append(" ADD COLUMN ").append(column.getName());
                    alterSql.append(" ").append(column.getType());
                    if (column.getConstraints() != null && !column.getConstraints().isEmpty()) {
                        alterSql.append(" ").append(column.getConstraints());
                    }
                    String sql = alterSql.toString().trim();
                    log.debug("  \ud83d\udcdd \u6267\u884cSQL: {}", (Object)sql);
                    try {
                        stmt.execute(sql);
                        ++addedCount;
                        log.info("  \u2705 \u5b57\u6bb5\u6dfb\u52a0\u6210\u529f: {}.{}", (Object)tableName, (Object)column.getName());
                    }
                    catch (Exception e) {
                        log.error("  \u274c \u6dfb\u52a0\u5b57\u6bb5\u5931\u8d25: {}.{}, SQL: {}", new Object[]{tableName, column.getName(), sql, e});
                    }
                    continue;
                }
                log.debug("  \u2713 \u5b57\u6bb5\u5df2\u5b58\u5728: {}.{}", (Object)tableName, (Object)column.getName());
            }
        }
        log.info("\ud83d\udcca \u5b57\u6bb5\u68c0\u67e5\u7edf\u8ba1: \u68c0\u67e5 {} \u4e2a\u5b57\u6bb5, \u6dfb\u52a0 {} \u4e2a\u65b0\u5b57\u6bb5", (Object)checkedCount, (Object)addedCount);
        if (addedCount > 0) {
            log.info("\u2705 \u6dfb\u52a0\u4e86 {} \u4e2a\u65b0\u5b57\u6bb5", (Object)addedCount);
        } else {
            log.info("\u2713 \u6240\u6709\u5b57\u6bb5\u90fd\u5df2\u5b58\u5728");
        }
    }

    private void checkAndCreateIndexes(Statement stmt, SqlSchemaParser.SchemaDefinition schema) throws Exception {
        log.info("\ud83d\udd0d \u68c0\u67e5\u6570\u636e\u5e93\u7d22\u5f15...");
        HashSet<String> existingIndexes = new HashSet<String>();
        ResultSet indexes = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='index' AND name NOT LIKE 'sqlite_%'");
        while (indexes.next()) {
            existingIndexes.add(indexes.getString("name"));
        }
        indexes.close();
        int createdCount = 0;
        for (Map.Entry<String, SqlSchemaParser.IndexDefinition> entry : schema.getIndexes().entrySet()) {
            String indexName = entry.getKey();
            SqlSchemaParser.IndexDefinition index = entry.getValue();
            if (this.shouldSkipUniqueAccountIndex(stmt, indexName)) continue;
            if (!existingIndexes.contains(indexName)) {
                log.info("  \u2795 \u521b\u5efa\u7d22\u5f15: {}", (Object)indexName);
                stmt.execute(index.getCreateSql());
                ++createdCount;
                continue;
            }
            log.debug("  \u2713 \u7d22\u5f15\u5df2\u5b58\u5728: {}", (Object)indexName);
        }
        if (createdCount > 0) {
            log.info("\u2705 \u521b\u5efa\u4e86 {} \u4e2a\u65b0\u7d22\u5f15", (Object)createdCount);
        } else {
            log.info("\u2713 \u6240\u6709\u7d22\u5f15\u90fd\u5df2\u5b58\u5728");
        }
    }

    private void ensureColumnExists(Connection conn, String tableName, String columnName, String columnDef) throws Exception {
        if (!tableName.matches("[A-Za-z_][A-Za-z0-9_]*") || !columnName.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("\u6570\u636e\u5e93\u8fc1\u79fb\u6807\u8bc6\u7b26\u65e0\u6548");
        }
        try (Statement statement = conn.createStatement();
             ResultSet columns = statement.executeQuery("PRAGMA table_info(" + tableName + ")");){
            while (columns.next()) {
                if (!columnName.equalsIgnoreCase(columns.getString("name"))) continue;
                return;
            }
        }
        statement = conn.createStatement();
        try {
            statement.execute("ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " " + columnDef);
            log.info("\u5df2\u5e42\u7b49\u8fc1\u79fb\u5b57\u6bb5: {}.{}", (Object)tableName, (Object)columnName);
        }
        finally {
            if (statement != null) {
                statement.close();
            }
        }
    }

    private boolean shouldSkipUniqueAccountIndex(Statement statement, String indexName) throws Exception {
        String duplicateQuery;
        if ("idx_account_unb_unique".equalsIgnoreCase(indexName)) {
            duplicateQuery = "SELECT COUNT(*) FROM (SELECT unb FROM xianyu_account WHERE unb IS NOT NULL AND TRIM(unb) != '' GROUP BY unb HAVING COUNT(*) > 1)";
        } else if ("idx_cookie_account_id_unique".equalsIgnoreCase(indexName)) {
            duplicateQuery = "SELECT COUNT(*) FROM (SELECT xianyu_account_id FROM xianyu_cookie GROUP BY xianyu_account_id HAVING COUNT(*) > 1)";
        } else {
            return false;
        }
        try (ResultSet resultSet = statement.executeQuery(duplicateQuery);){
            int duplicateGroups;
            int n = duplicateGroups = resultSet.next() ? resultSet.getInt(1) : 0;
            if (duplicateGroups > 0) {
                log.warn("\u68c0\u6d4b\u5230 {} \u4e2a\u91cd\u590d\u952e\u7ec4\uff0c\u8df3\u8fc7\u552f\u4e00\u7d22\u5f15 {}\uff1b\u8bf7\u4eba\u5de5\u6838\u5bf9\uff0c\u6570\u636e\u672a\u5220\u9664", (Object)duplicateGroups, (Object)indexName);
                boolean bl = true;
                return bl;
            }
        }
        return false;
    }

    private void checkAndCreateTriggers(Statement stmt, SqlSchemaParser.SchemaDefinition schema) throws Exception {
        log.info("\ud83d\udd0d \u68c0\u67e5\u6570\u636e\u5e93\u89e6\u53d1\u5668...");
        HashSet<String> existingTriggers = new HashSet<String>();
        ResultSet triggers = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='trigger'");
        while (triggers.next()) {
            existingTriggers.add(triggers.getString("name"));
        }
        triggers.close();
        int createdCount = 0;
        for (Map.Entry<String, SqlSchemaParser.TriggerDefinition> entry : schema.getTriggers().entrySet()) {
            String triggerName = entry.getKey();
            SqlSchemaParser.TriggerDefinition trigger = entry.getValue();
            if (!existingTriggers.contains(triggerName)) {
                log.info("  \u2795 \u521b\u5efa\u89e6\u53d1\u5668: {}", (Object)triggerName);
                stmt.execute(trigger.getCreateSql());
                ++createdCount;
                continue;
            }
            log.debug("  \u2713 \u89e6\u53d1\u5668\u5df2\u5b58\u5728: {}", (Object)triggerName);
        }
        if (createdCount > 0) {
            log.info("\u2705 \u521b\u5efa\u4e86 {} \u4e2a\u65b0\u89e6\u53d1\u5668", (Object)createdCount);
        } else {
            log.info("\u2713 \u6240\u6709\u89e6\u53d1\u5668\u90fd\u5df2\u5b58\u5728");
        }
    }

    private void verifyDatabase(Statement stmt) throws Exception {
        ResultSet tables = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name NOT LIKE 'sqlite_%' ORDER BY name");
        log.info("\ud83d\udcca \u6570\u636e\u5e93\u8868\u5217\u8868:");
        while (tables.next()) {
            String tableName = tables.getString("name");
            ResultSet count = stmt.executeQuery("SELECT COUNT(*) as cnt FROM " + tableName);
            int recordCount = 0;
            if (count.next()) {
                recordCount = count.getInt("cnt");
            }
            count.close();
            log.info("  \u2713 {} (\u8bb0\u5f55\u6570: {})", (Object)tableName, (Object)recordCount);
        }
        tables.close();
    }

    private boolean tableExists(Statement stmt, String tableName) throws Exception {
        ResultSet rs = stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='" + tableName + "'");
        boolean exists = rs.next();
        rs.close();
        return exists;
    }

    private Set<String> getTableColumns(Statement stmt, String tableName) throws Exception {
        HashSet<String> columns = new HashSet<String>();
        ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + tableName + ")");
        while (rs.next()) {
            columns.add(rs.getString("name").toLowerCase());
        }
        rs.close();
        return columns;
    }

    private void printAccessUrl() {
        try {
            Integer port = (Integer)this.environment.getProperty("server.port", Integer.class, (Object)8080);
            List<String> ipAddresses = this.getAvailableIpAddresses();
            log.info("=".repeat(60));
            log.info("\ud83d\ude80 \u7a0b\u5e8f\u5df2\u7ecf\u542f\u52a8\uff0c\u53ef\u4ee5\u901a\u8fc7\u4ee5\u4e0b\u5730\u5740\u8bbf\u95ee\uff1a");
            log.info("=".repeat(60));
            log.info("  \ud83c\udf10 http://localhost:{}", (Object)port);
            log.info("  \ud83c\udf10 http://127.0.0.1:{}", (Object)port);
            for (String ip : ipAddresses) {
                log.info("  \ud83c\udf10 http://{}:{}", (Object)ip, (Object)port);
            }
            log.info("=".repeat(60));
        }
        catch (Exception e) {
            log.warn("\u83b7\u53d6\u8bbf\u95ee\u5730\u5740\u5931\u8d25: {}", (Object)e.getMessage());
            log.info("\ud83d\ude80 \u7a0b\u5e8f\u5df2\u7ecf\u542f\u52a8\uff0c\u53ef\u4ee5\u8bbf\u95ee\uff1ahttp://localhost:8080");
        }
    }

    private List<String> getAvailableIpAddresses() {
        ArrayList<String> ipAddresses = new ArrayList<String>();
        try {
            Enumeration<NetworkInterface> networkInterfaces = NetworkInterface.getNetworkInterfaces();
            while (networkInterfaces.hasMoreElements()) {
                NetworkInterface networkInterface = networkInterfaces.nextElement();
                if (networkInterface.isLoopback() || !networkInterface.isUp()) continue;
                Enumeration<InetAddress> inetAddresses = networkInterface.getInetAddresses();
                while (inetAddresses.hasMoreElements()) {
                    String ip;
                    InetAddress inetAddress = inetAddresses.nextElement();
                    if (!(inetAddress instanceof Inet4Address) || "127.0.0.1".equals(ip = inetAddress.getHostAddress())) continue;
                    ipAddresses.add(ip);
                }
            }
        }
        catch (Exception e) {
            log.debug("\u83b7\u53d6\u7f51\u7edc\u63a5\u53e3\u5931\u8d25: {}", (Object)e.getMessage());
        }
        return ipAddresses;
    }
}

