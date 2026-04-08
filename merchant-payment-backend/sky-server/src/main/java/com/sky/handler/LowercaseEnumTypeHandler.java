package com.sky.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.*;

@MappedTypes({
    com.sky.enumeration.UserRole.class,
    com.sky.enumeration.MerchantStatus.class,
    com.sky.enumeration.PaymentStatus.class,
    com.sky.enumeration.PaymentMethodType.class,
    com.sky.enumeration.OrderStatus.class,
    com.sky.enumeration.ProductStatus.class,
    com.sky.enumeration.RefundStatus.class,
    com.sky.enumeration.TransactionStatus.class,
    com.sky.enumeration.DeliveryStatus.class
})
public class LowercaseEnumTypeHandler<E extends Enum<E>> extends BaseTypeHandler<E> {

    private final Class<E> type;

    public LowercaseEnumTypeHandler(Class<E> type) {
        this.type = type;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, E parameter, JdbcType jdbcType) throws SQLException {
        // Use Types.OTHER so PostgreSQL enum columns can accept named values (especially with Enum type in DB)
        if (jdbcType == null || jdbcType == JdbcType.OTHER) {
            ps.setObject(i, parameter.name().toLowerCase(), Types.OTHER);
        } else {
            ps.setString(i, parameter.name().toLowerCase());
        }
    }

    @Override
    public E getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return parse(rs.getString(columnName));
    }

    @Override
    public E getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return parse(rs.getString(columnIndex));
    }

    @Override
    public E getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return parse(cs.getString(columnIndex));
    }

    private E parse(String value) {
        if (value == null) return null;
        return Enum.valueOf(type, value.toUpperCase());
    }
}
