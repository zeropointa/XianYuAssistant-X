/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.ibatis.type.BaseTypeHandler
 *  org.apache.ibatis.type.JdbcType
 */
package com.feijimiao.xianyuassistant.config;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

public class CustomLocalDateTimeTypeHandler
extends BaseTypeHandler<LocalDateTime> {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.format(FORMATTER));
    }

    public LocalDateTime getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String ts = rs.getString(columnName);
        return ts == null ? null : LocalDateTime.parse(ts, FORMATTER);
    }

    public LocalDateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String ts = rs.getString(columnIndex);
        return ts == null ? null : LocalDateTime.parse(ts, FORMATTER);
    }

    public LocalDateTime getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String ts = cs.getString(columnIndex);
        return ts == null ? null : LocalDateTime.parse(ts, FORMATTER);
    }
}

