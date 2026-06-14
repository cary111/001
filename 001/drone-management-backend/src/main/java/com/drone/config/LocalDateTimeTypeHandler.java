package com.drone.config;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MyBatis LocalDateTime 类型处理器
 *
 * 问题背景：
 * Java 8 引入了新的时间类型 LocalDateTime，但 JDBC 标准尚未原生支持
 * 数据库中的 TIMESTAMP 类型无法直接映射到 Java 的 LocalDateTime
 *
 * 解决方案：
 * 自定义 TypeHandler，将 LocalDateTime 与数据库字符串进行双向转换
 *
 * @MappedTypes: 声明要处理的 Java 类型
 * 继承 BaseTypeHandler: MyBatis 提供的类型处理器基类
 */
@MappedTypes(LocalDateTime.class)
public class LocalDateTimeTypeHandler extends BaseTypeHandler<LocalDateTime> {

    // 日期时间格式化器，格式：yyyy-MM-dd HH:mm:ss
    // 与数据库的 TIMESTAMP 格式保持一致
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * 设置非空参数
     * 将 Java 的 LocalDateTime 转换为数据库字符串
     *
     * @param ps        PreparedStatement 对象
     * @param i         参数索引
     * @param parameter LocalDateTime 参数值
     * @param jdbcType  JDBC 类型
     */
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime parameter, JdbcType jdbcType) throws SQLException {
        // 将 LocalDateTime 格式化为字符串后设置到 PreparedStatement
        ps.setString(i, parameter.format(FORMATTER));
    }

    /**
     * 获取结果（通过列名）
     * 将数据库字符串转换为 Java 的 LocalDateTime
     */
    @Override
    public LocalDateTime getNullableResult(ResultSet rs, String columnName) throws SQLException {
        // 通过列名获取字符串值
        String value = rs.getString(columnName);
        // 如果为空，返回 null
        if (value == null) return null;
        // 将字符串解析为 LocalDateTime
        return LocalDateTime.parse(value, FORMATTER);
    }

    /**
     * 获取结果（通过列索引）
     * 将数据库字符串转换为 Java 的 LocalDateTime
     */
    @Override
    public LocalDateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        // 通过列索引获取字符串值
        String value = rs.getString(columnIndex);
        if (value == null) return null;
        return LocalDateTime.parse(value, FORMATTER);
    }

    /**
     * 获取结果（通过存储过程）
     * 将数据库字符串转换为 Java 的 LocalDateTime
     */
    @Override
    public LocalDateTime getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        if (value == null) return null;
        return LocalDateTime.parse(value, FORMATTER);
    }
}