package untrm.hotel_san_antonio.modelo.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** Operaciones comunes para consultas agrupadas por fecha en los DAO. */
final class DaoFechaUtil {

    private DaoFechaUtil() {
    }

    static Map<LocalDate, BigDecimal> sumarPorDia(Connection con, LocalDate desde, LocalDate hasta,
                                                   String sql) throws SQLException {
        Map<LocalDate, BigDecimal> porDia = new LinkedHashMap<>();
        for (LocalDate dia = desde; !dia.isAfter(hasta); dia = dia.plusDays(1)) {
            porDia.put(dia, BigDecimal.ZERO);
        }
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    porDia.put(rs.getDate("dia").toLocalDate(), rs.getBigDecimal("total"));
                }
            }
        }
        return porDia;
    }
}
