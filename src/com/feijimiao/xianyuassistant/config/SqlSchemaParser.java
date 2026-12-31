/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  lombok.Generated
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.springframework.core.io.ClassPathResource
 *  org.springframework.stereotype.Component
 */
package com.feijimiao.xianyuassistant.config;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import lombok.Generated;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

@Component
public class SqlSchemaParser {
    @Generated
    private static final Logger log = LoggerFactory.getLogger(SqlSchemaParser.class);

    public SchemaDefinition parseSchemaFile(String schemaFilePath) {
        try {
            String line;
            log.info("\u5f00\u59cb\u89e3\u6790Schema\u6587\u4ef6: {}", (Object)schemaFilePath);
            ClassPathResource resource = new ClassPathResource(schemaFilePath);
            BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream()));
            StringBuilder content = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            reader.close();
            String sqlContent = content.toString();
            sqlContent = this.removeComments(sqlContent);
            SchemaDefinition schema = new SchemaDefinition();
            schema.setTables(this.parseTables(sqlContent));
            log.info("\u89e3\u6790\u5230 {} \u4e2a\u8868\u5b9a\u4e49", (Object)schema.getTables().size());
            schema.setIndexes(this.parseIndexes(sqlContent));
            log.info("\u89e3\u6790\u5230 {} \u4e2a\u7d22\u5f15\u5b9a\u4e49", (Object)schema.getIndexes().size());
            schema.setTriggers(this.parseTriggers(sqlContent));
            log.info("\u89e3\u6790\u5230 {} \u4e2a\u89e6\u53d1\u5668\u5b9a\u4e49", (Object)schema.getTriggers().size());
            return schema;
        }
        catch (Exception e) {
            log.error("\u89e3\u6790Schema\u6587\u4ef6\u5931\u8d25: {}", (Object)schemaFilePath, (Object)e);
            throw new RuntimeException("\u89e3\u6790Schema\u6587\u4ef6\u5931\u8d25", e);
        }
    }

    private String removeComments(String sql) {
        String result = sql.replaceAll("--.*?\\n", "\n");
        result = result.replaceAll("/\\*.*?\\*/", "");
        return result;
    }

    private Map<String, TableDefinition> parseTables(String sqlContent) {
        LinkedHashMap<String, TableDefinition> tables = new LinkedHashMap<String, TableDefinition>();
        Pattern tablePattern = Pattern.compile("CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?(\\w+)\\s*\\((.*?)\\);", 34);
        Matcher matcher = tablePattern.matcher(sqlContent);
        while (matcher.find()) {
            String tableName = matcher.group(1);
            String tableBody = matcher.group(2);
            TableDefinition table = new TableDefinition();
            table.setName(tableName);
            table.setCreateSql(matcher.group(0));
            table.setColumns(this.parseColumns(tableBody));
            tables.put(tableName, table);
        }
        return tables;
    }

    private List<ColumnDefinition> parseColumns(String tableBody) {
        ArrayList<ColumnDefinition> columns = new ArrayList<ColumnDefinition>();
        List<String> parts = this.splitByComma(tableBody);
        for (String part : parts) {
            ColumnDefinition column;
            if ((part = part.trim()).isEmpty() || part.toUpperCase().startsWith("PRIMARY KEY") || part.toUpperCase().startsWith("FOREIGN KEY") || part.toUpperCase().startsWith("UNIQUE") || part.toUpperCase().startsWith("CHECK") || part.toUpperCase().startsWith("CONSTRAINT") || (column = this.parseColumn(part)) == null) continue;
            columns.add(column);
        }
        return columns;
    }

    private ColumnDefinition parseColumn(String columnDef) {
        Pattern pattern = Pattern.compile("^(\\w+)\\s+(\\w+(?:\\([^)]*\\))?)(.*)$");
        Matcher matcher = pattern.matcher(columnDef);
        if (matcher.find()) {
            ColumnDefinition column = new ColumnDefinition();
            column.setName(matcher.group(1));
            column.setType(matcher.group(2));
            column.setConstraints(matcher.group(3).trim());
            column.setDefinition(columnDef);
            return column;
        }
        return null;
    }

    private List<String> splitByComma(String str) {
        ArrayList<String> parts = new ArrayList<String>();
        StringBuilder current = new StringBuilder();
        int depth = 0;
        for (char c : str.toCharArray()) {
            if (c == '(') {
                ++depth;
                current.append(c);
                continue;
            }
            if (c == ')') {
                --depth;
                current.append(c);
                continue;
            }
            if (c == ',' && depth == 0) {
                parts.add(current.toString());
                current = new StringBuilder();
                continue;
            }
            current.append(c);
        }
        if (current.length() > 0) {
            parts.add(current.toString());
        }
        return parts;
    }

    private Map<String, IndexDefinition> parseIndexes(String sqlContent) {
        LinkedHashMap<String, IndexDefinition> indexes = new LinkedHashMap<String, IndexDefinition>();
        Pattern indexPattern = Pattern.compile("CREATE\\s+(?:UNIQUE\\s+)?INDEX\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?(\\w+)\\s+ON\\s+(\\w+)\\s*\\(([^)]+)\\);", 34);
        Matcher matcher = indexPattern.matcher(sqlContent);
        while (matcher.find()) {
            String indexName = matcher.group(1);
            String tableName = matcher.group(2);
            String columns = matcher.group(3);
            IndexDefinition index = new IndexDefinition();
            index.setName(indexName);
            index.setTableName(tableName);
            index.setColumns(Arrays.asList(columns.split(",")));
            index.setCreateSql(matcher.group(0));
            index.setUnique(matcher.group(0).toUpperCase().contains("UNIQUE"));
            indexes.put(indexName, index);
        }
        return indexes;
    }

    private Map<String, TriggerDefinition> parseTriggers(String sqlContent) {
        LinkedHashMap<String, TriggerDefinition> triggers = new LinkedHashMap<String, TriggerDefinition>();
        Pattern triggerPattern = Pattern.compile("CREATE\\s+TRIGGER\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?(\\w+)\\s+(.*?)\\s+BEGIN\\s+(.*?)\\s+END;?", 34);
        Matcher matcher = triggerPattern.matcher(sqlContent);
        while (matcher.find()) {
            String triggerName = matcher.group(1);
            String triggerHeader = matcher.group(2);
            String triggerBody = matcher.group(3);
            TriggerDefinition trigger = new TriggerDefinition();
            trigger.setName(triggerName);
            trigger.setDefinition(matcher.group(0));
            trigger.setCreateSql("CREATE TRIGGER IF NOT EXISTS " + triggerName + " " + triggerHeader + " BEGIN " + triggerBody + " END");
            triggers.put(triggerName, trigger);
        }
        return triggers;
    }

    public static class SchemaDefinition {
        private Map<String, TableDefinition> tables;
        private Map<String, IndexDefinition> indexes;
        private Map<String, TriggerDefinition> triggers;

        public Map<String, TableDefinition> getTables() {
            return this.tables;
        }

        public void setTables(Map<String, TableDefinition> tables) {
            this.tables = tables;
        }

        public Map<String, IndexDefinition> getIndexes() {
            return this.indexes;
        }

        public void setIndexes(Map<String, IndexDefinition> indexes) {
            this.indexes = indexes;
        }

        public Map<String, TriggerDefinition> getTriggers() {
            return this.triggers;
        }

        public void setTriggers(Map<String, TriggerDefinition> triggers) {
            this.triggers = triggers;
        }
    }

    public static class TableDefinition {
        private String name;
        private String createSql;
        private List<ColumnDefinition> columns;

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getCreateSql() {
            return this.createSql;
        }

        public void setCreateSql(String createSql) {
            this.createSql = createSql;
        }

        public List<ColumnDefinition> getColumns() {
            return this.columns;
        }

        public void setColumns(List<ColumnDefinition> columns) {
            this.columns = columns;
        }
    }

    public static class ColumnDefinition {
        private String name;
        private String type;
        private String constraints;
        private String definition;

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getType() {
            return this.type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getConstraints() {
            return this.constraints;
        }

        public void setConstraints(String constraints) {
            this.constraints = constraints;
        }

        public String getDefinition() {
            return this.definition;
        }

        public void setDefinition(String definition) {
            this.definition = definition;
        }
    }

    public static class IndexDefinition {
        private String name;
        private String tableName;
        private List<String> columns;
        private boolean unique;
        private String createSql;

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getTableName() {
            return this.tableName;
        }

        public void setTableName(String tableName) {
            this.tableName = tableName;
        }

        public List<String> getColumns() {
            return this.columns;
        }

        public void setColumns(List<String> columns) {
            this.columns = columns;
        }

        public boolean isUnique() {
            return this.unique;
        }

        public void setUnique(boolean unique) {
            this.unique = unique;
        }

        public String getCreateSql() {
            return this.createSql;
        }

        public void setCreateSql(String createSql) {
            this.createSql = createSql;
        }
    }

    public static class TriggerDefinition {
        private String name;
        private String definition;
        private String createSql;

        public String getName() {
            return this.name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getDefinition() {
            return this.definition;
        }

        public void setDefinition(String definition) {
            this.definition = definition;
        }

        public String getCreateSql() {
            return this.createSql;
        }

        public void setCreateSql(String createSql) {
            this.createSql = createSql;
        }
    }
}

