package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Operaciones comunes para consultas parametrizadas que devuelven listas. */
final class DaoSqlUtil {

    @FunctionalInterface
    interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    private DaoSqlUtil() {
    }

    static <T> List<T> listar(Connection con, String sql, List<?> parametros,
                              Mapeador<T> mapeador) throws SQLException {
        List<T> resultado = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultado.add(mapeador.mapear(rs));
                }
            }
        }
        return resultado;
    }
}
