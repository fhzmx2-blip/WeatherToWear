
package com.weather.WeatherToWear.postgres.typehandler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.postgresql.util.PGobject;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

public class VectorTypeHandler extends BaseTypeHandler<List<Float>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Float> parameter, JdbcType jdbcType
    ) throws SQLException {

        StringJoiner joiner = new StringJoiner(",", "[", "]");

        for (Float value : parameter) {
            if (value == null) {
                throw new IllegalArgumentException(
                        "임베딩 벡터에 null 값이 포함되어 있습니다."
                );
            }
            joiner.add(Float.toString(value));
        }

        PGobject pgObject = new PGobject();
        pgObject.setType("vector");
        pgObject.setValue(joiner.toString());

        ps.setObject(i, pgObject);
    }

    @Override
    public List<Float> getNullableResult(
            ResultSet rs,
            String columnName
    ) throws SQLException {
        return parseVector(rs.getObject(columnName));
    }

    @Override
    public List<Float> getNullableResult(
            ResultSet rs,
            int columnIndex
    ) throws SQLException {
        return parseVector(rs.getObject(columnIndex));
    }

    @Override
    public List<Float> getNullableResult(
            CallableStatement cs,
            int columnIndex
    ) throws SQLException {
        return parseVector(cs.getObject(columnIndex));
    }

    private List<Float> parseVector(Object value) throws SQLException {

        if (value == null) {
            return null;
        }

        String vector = value.toString().trim();

        if (vector.length() < 2 ||
                !vector.startsWith("[") ||
                !vector.endsWith("]")) {
            throw new SQLException("올바르지 않은 PostgreSQL vector 형식입니다.");
        }

        String content = vector.substring(1, vector.length() - 1).trim();

        List<Float> result = new ArrayList<>();

        if (content.isEmpty()) {
            return result;
        }

        try {
            for (String item : content.split(",")) {
                result.add(Float.parseFloat(item.trim()));
            }
        } catch (NumberFormatException e) {
            throw new SQLException("벡터 데이터 변환에 실패했습니다.", e);
        }

        return result;
    }
}
