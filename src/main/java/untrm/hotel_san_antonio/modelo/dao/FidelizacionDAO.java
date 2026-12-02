package untrm.hotel_san_antonio.modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import untrm.hotel_san_antonio.modelo.MovimientoPuntos;
import untrm.hotel_san_antonio.modelo.NivelFidelizacion;
import untrm.hotel_san_antonio.modelo.ReglaFidelizacion;
import untrm.hotel_san_antonio.modelo.util.Registro;

public class FidelizacionDAO {
    private final NotificacionCRMDAO notificaciones = new NotificacionCRMDAO();
    public int[] estadisticas(Connection c) throws SQLException {
        String q="SELECT (SELECT COUNT(DISTINCT id_huesped) FROM crm_movimiento_puntos),"
                +"(SELECT COALESCE(SUM(CASE WHEN puntos>0 AND tipo_saldo='CANJEABLE' THEN puntos ELSE 0 END),0) FROM crm_movimiento_puntos),"
                +"(SELECT COUNT(*) FROM crm_beneficio_cliente),(SELECT COUNT(*) FROM crm_beneficio_cliente WHERE estado='UTILIZADO')";
        try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){s.next();return new int[]{s.getInt(1),s.getInt(2),s.getInt(3),s.getInt(4)};}
    }
    /** Carga valores iniciales solo si la base aún no tiene configuración del programa. */
    public void asegurarConfiguracion(Connection c, int usuario) throws SQLException {
        String regla = "INSERT INTO crm_regla_fidelizacion(nombre,descripcion,importe_por_punto,fecha_inicio,estado,id_usuario) "
                + "SELECT ?,?,?,CURRENT_DATE,'ACTIVA',? FROM DUAL WHERE NOT EXISTS "
                + "(SELECT 1 FROM crm_regla_fidelizacion WHERE nombre=?)";
        Object[][] reglas = {{"Estadía hotel", "Un punto por cada sol pagado en alojamiento.", new java.math.BigDecimal("1.00")},
                {"Consumo tienda", "Puntos por consumos adicionales del huésped.", new java.math.BigDecimal("2.00")}};
        for (Object[] r : reglas) try (PreparedStatement p=c.prepareStatement(regla)) {
            p.setString(1,(String)r[0]); p.setString(2,(String)r[1]); p.setBigDecimal(3,(java.math.BigDecimal)r[2]);
            p.setInt(4,usuario); p.setString(5,(String)r[0]); p.executeUpdate();
        }
        String beneficio = "INSERT INTO crm_beneficio(nombre,descripcion,tipo_beneficio,id_nivel,puntos_requeridos,fecha_inicio,estado) "
                + "SELECT ?,?,?,(SELECT id_nivel FROM crm_nivel WHERE nombre=?),?,CURRENT_DATE,'ACTIVO' FROM DUAL WHERE NOT EXISTS "
                + "(SELECT 1 FROM crm_beneficio WHERE nombre=?)";
        Object[][] beneficios = {{"Bebida de cortesía","Una bebida sin costo durante la estadía.","CORTESIA","Bronce",100},
                {"Descuento 10%","Descuento en una reserva futura.","DESCUENTO","Plata",250},
                {"Check-in preferente","Atención prioritaria en recepción.","SERVICIO","Oro",500},
                {"Noche especial","Beneficio exclusivo para clientes Platino.","ESTADIA","Platino",900}};
        for (Object[] b : beneficios) try (PreparedStatement p=c.prepareStatement(beneficio)) {
            p.setString(1,(String)b[0]); p.setString(2,(String)b[1]); p.setString(3,(String)b[2]);
            p.setString(4,(String)b[3]); p.setInt(5,(Integer)b[4]); p.setString(6,(String)b[0]); p.executeUpdate();
        }
    }
    public List<NivelFidelizacion> niveles(Connection c)throws SQLException{List<NivelFidelizacion>r=new ArrayList<>();String q="SELECT id_nivel,nombre,descripcion,orden_nivel,estadias_minimas,puntos_minimos,color_visual,estado FROM crm_nivel ORDER BY orden_nivel";try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){while(s.next())r.add(new NivelFidelizacion(s.getInt(1),s.getString(2),s.getString(3),s.getInt(4),s.getInt(5),s.getInt(6),s.getString(7),s.getString(8)));}return r;}
    public Map<String,Integer> distribucionMiembros(Connection c)throws SQLException{Map<String,Integer>r=new LinkedHashMap<>();String q="SELECT COALESCE(n.nombre,'Sin nivel'),COUNT(*) FROM huesped h LEFT JOIN (SELECT id_huesped,COUNT(*) estadias FROM reserva WHERE estado='FINALIZADA' GROUP BY id_huesped) e ON e.id_huesped=h.id_huesped LEFT JOIN (SELECT id_huesped,SUM(CASE WHEN tipo_saldo='CATEGORIA' OR referencia_unica NOT LIKE '%:CANJEABLE' THEN puntos ELSE 0 END) puntos FROM crm_movimiento_puntos GROUP BY id_huesped) p ON p.id_huesped=h.id_huesped LEFT JOIN crm_nivel n ON n.estado='ACTIVO' AND n.id_nivel=(SELECT n2.id_nivel FROM crm_nivel n2 WHERE n2.estado='ACTIVO' AND n2.estadias_minimas<=COALESCE(e.estadias,0) AND n2.puntos_minimos<=COALESCE(p.puntos,0) ORDER BY n2.orden_nivel DESC LIMIT 1) GROUP BY n.nombre ORDER BY COUNT(*) DESC";try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){while(s.next())r.put(s.getString(1),s.getInt(2));}return r;}
    public List<String[]> beneficiosMasUsados(Connection c)throws SQLException{List<String[]>r=new ArrayList<>();String q="SELECT b.nombre,COUNT(bc.id_asignacion),COALESCE(SUM(b.valor),0) FROM crm_beneficio_cliente bc JOIN crm_beneficio b ON b.id_beneficio=bc.id_beneficio WHERE bc.estado='UTILIZADO' GROUP BY b.id_beneficio,b.nombre ORDER BY COUNT(bc.id_asignacion) DESC LIMIT 5";try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){while(s.next())r.add(new String[]{s.getString(1),String.valueOf(s.getInt(2)),s.getBigDecimal(3)==null?"0.00":s.getBigDecimal(3).toPlainString()});}return r;}
    public void crearNivel(Connection c,String nombre,String descripcion,int orden,int estadias,int puntos,String color)throws SQLException{String q="INSERT INTO crm_nivel(nombre,descripcion,orden_nivel,estadias_minimas,puntos_minimos,color_visual,estado) VALUES(?,?,?,?,?,?, 'ACTIVO')";try(PreparedStatement p=c.prepareStatement(q)){p.setString(1,nombre);p.setString(2,descripcion);p.setInt(3,orden);p.setInt(4,estadias);p.setInt(5,puntos);p.setString(6,color);p.executeUpdate();}}
    public void actualizarNivel(Connection c,int id,String nombre,String descripcion,int orden,int estadias,int puntos,String color)throws SQLException{String q="UPDATE crm_nivel SET nombre=?,descripcion=?,orden_nivel=?,estadias_minimas=?,puntos_minimos=?,color_visual=? WHERE id_nivel=?";try(PreparedStatement p=c.prepareStatement(q)){p.setString(1,nombre);p.setString(2,descripcion);p.setInt(3,orden);p.setInt(4,estadias);p.setInt(5,puntos);p.setString(6,color);p.setInt(7,id);p.executeUpdate();}}
    public void eliminarNivel(Connection c,int id)throws SQLException{try(PreparedStatement p=c.prepareStatement("DELETE FROM crm_nivel WHERE id_nivel=?")){p.setInt(1,id);p.executeUpdate();}}
    public List<ReglaFidelizacion> reglas(Connection c)throws SQLException{List<ReglaFidelizacion>r=new ArrayList<>();String q="SELECT id_regla,nombre,descripcion,importe_por_punto,fecha_inicio,fecha_fin,estado FROM crm_regla_fidelizacion ORDER BY fecha_inicio DESC";try(PreparedStatement p=c.prepareStatement(q);ResultSet s=p.executeQuery()){while(s.next())r.add(new ReglaFidelizacion(s.getInt(1),s.getString(2),s.getString(3),s.getBigDecimal(4),s.getDate(5).toLocalDate(),s.getDate(6)==null?null:s.getDate(6).toLocalDate(),s.getString(7)));}return r;}
    public void crearBeneficio(Connection c,String nombre,String descripcion,String tipo,String nivel,int puntos)throws SQLException{String q="INSERT INTO crm_beneficio(nombre,descripcion,tipo_beneficio,id_nivel,puntos_requeridos,fecha_inicio,estado) VALUES(?,?,?,(SELECT id_nivel FROM crm_nivel WHERE nombre=?),?,CURRENT_DATE,'ACTIVO')";try(PreparedStatement p=c.prepareStatement(q)){p.setString(1,nombre);p.setString(2,descripcion);p.setString(3,tipo);p.setString(4,nivel);p.setInt(5,puntos);p.executeUpdate();}}
    /** Saldo canjeable. El filtro evita mezclarlo con los puntos de categoría. */
    public int saldo(Connection c,int huesped)throws SQLException{return saldo(c,huesped,"CANJEABLE");}
    public int saldo(Connection c,int huesped,String tipoSaldo)throws SQLException{try(PreparedStatement p=c.prepareStatement("SELECT COALESCE(SUM(puntos),0) FROM crm_movimiento_puntos WHERE id_huesped=? AND tipo_saldo=?")){p.setInt(1,huesped);p.setString(2,tipoSaldo);try(ResultSet s=p.executeQuery()){s.next();return s.getInt(1);}}}
    public int saldoCategoria(Connection c,int huesped)throws SQLException{String q="SELECT COALESCE(SUM(CASE WHEN tipo_saldo='CATEGORIA' OR referencia_unica NOT LIKE '%:CANJEABLE' THEN puntos ELSE 0 END),0) FROM crm_movimiento_puntos WHERE id_huesped=?";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,huesped);try(ResultSet s=p.executeQuery()){s.next();return s.getInt(1);}}}
    public List<MovimientoPuntos> movimientos(Connection c,int huesped)throws SQLException{List<MovimientoPuntos>r=new ArrayList<>();String q="SELECT id_movimiento,id_huesped,id_reserva,tipo_movimiento,puntos,descripcion,fecha_registro FROM crm_movimiento_puntos WHERE id_huesped=? ORDER BY fecha_registro DESC";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,huesped);try(ResultSet s=p.executeQuery()){while(s.next())r.add(new MovimientoPuntos(s.getLong(1),s.getInt(2),(Integer)s.getObject(3),s.getString(4),s.getInt(5),s.getString(6),s.getTimestamp(7).toLocalDateTime()));}}return r;}
    public boolean existeReferencia(Connection c,String referencia)throws SQLException{try(PreparedStatement p=c.prepareStatement("SELECT 1 FROM crm_movimiento_puntos WHERE referencia_unica=?")){p.setString(1,referencia);try(ResultSet s=p.executeQuery()){return s.next();}}}
    /** Puntos canjeables ya acreditados para una reserva. Permite completar solo el importe nuevo. */
    public int puntosCanjeablesAcreditadosReserva(Connection c,int reserva)throws SQLException{
        String q="SELECT COALESCE(SUM(puntos),0) FROM crm_movimiento_puntos WHERE id_reserva=? AND tipo_saldo='CANJEABLE' AND puntos>0";
        try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,reserva);try(ResultSet s=p.executeQuery()){s.next();return s.getInt(1);}}
    }
    public void movimiento(Connection c,int huesped,Integer reserva,Integer regla,String tipo,int puntos,String referencia,String descripcion,Integer usuario)throws SQLException{movimiento(c,huesped,reserva,regla,tipo,"CANJEABLE",puntos,referencia,descripcion,usuario);}
    public void movimiento(Connection c,int huesped,Integer reserva,Integer regla,String tipo,String tipoSaldo,int puntos,String referencia,String descripcion,Integer usuario)throws SQLException{String q="INSERT INTO crm_movimiento_puntos(id_huesped,id_reserva,id_regla,tipo_movimiento,tipo_saldo,puntos,referencia_unica,descripcion,id_usuario) VALUES(?,?,?,?,?,?,?,?,?)";try(PreparedStatement p=c.prepareStatement(q)){p.setInt(1,huesped);if(reserva==null)p.setNull(2,java.sql.Types.INTEGER);else p.setInt(2,reserva);if(regla==null)p.setNull(3,java.sql.Types.INTEGER);else p.setInt(3,regla);p.setString(4,tipo);p.setString(5,tipoSaldo);p.setInt(6,puntos);p.setString(7,referencia);p.setString(8,descripcion);if(usuario==null)p.setNull(9,java.sql.Types.INTEGER);else p.setInt(9,usuario);p.executeUpdate();}}
    /** Acredita puntos al cerrar una estadía; la referencia única vuelve la operación idempotente. */
    public int acreditarCheckout(Connection c, int huesped, int reserva, java.math.BigDecimal importe, int usuario) throws SQLException {
        String reglaSql = "SELECT id_regla,importe_por_punto FROM crm_regla_fidelizacion WHERE estado='ACTIVA' AND fecha_inicio<=CURRENT_DATE AND (fecha_fin IS NULL OR fecha_fin>=CURRENT_DATE) ORDER BY fecha_inicio DESC LIMIT 1";
        try (PreparedStatement p=c.prepareStatement(reglaSql); ResultSet s=p.executeQuery()) {
            if (!s.next()) return 0;
            int idRegla=s.getInt(1); java.math.BigDecimal porPunto=s.getBigDecimal(2);
            int puntos=importe.divide(porPunto,0,java.math.RoundingMode.FLOOR).intValue();
            String referencia="RESERVA:"+reserva+":CHECKOUT";
            puntos=Math.max(0,puntos-puntosCanjeablesAcreditadosReserva(c,reserva));
            if (puntos<=0 || existeReferencia(c,referencia+":CATEGORIA") || existeReferencia(c,referencia+":CANJEABLE")) return 0;
            movimiento(c,huesped,reserva,idRegla,"ACUMULACION","CATEGORIA",puntos,referencia+":CATEGORIA","Puntos de categoría por estadía finalizada",usuario);
            movimiento(c,huesped,reserva,idRegla,"ACUMULACION","CANJEABLE",puntos,referencia+":CANJEABLE","Puntos canjeables por estadía finalizada",usuario);
            registrarAscensoSeguro(c,huesped,reserva,usuario,referencia);
            return puntos;
        }
    }

    /** Acredita el pago confirmado del registro inicial, sin duplicarlo si se reintenta. */
    public int acreditarPagoConfirmado(Connection c,int huesped,int reserva,java.math.BigDecimal importe,int usuario)throws SQLException{
        String reglaSql="SELECT id_regla,importe_por_punto FROM crm_regla_fidelizacion WHERE estado='ACTIVA' AND fecha_inicio<=CURRENT_DATE AND (fecha_fin IS NULL OR fecha_fin>=CURRENT_DATE) ORDER BY fecha_inicio DESC LIMIT 1";
        try(PreparedStatement p=c.prepareStatement(reglaSql);ResultSet s=p.executeQuery()){
            if(!s.next())return 0;
            int idRegla=s.getInt(1); java.math.BigDecimal porPunto=s.getBigDecimal(2);
            int puntos=importe.divide(porPunto,0,java.math.RoundingMode.FLOOR).intValue();
            String referencia="RESERVA:"+reserva+":REGISTRO_PAGO";
            if(puntos<=0 || puntosCanjeablesAcreditadosReserva(c,reserva)>0 || existeReferencia(c,referencia+":CATEGORIA") || existeReferencia(c,referencia+":CANJEABLE"))return 0;
            movimiento(c,huesped,reserva,idRegla,"ACUMULACION","CATEGORIA",puntos,referencia+":CATEGORIA","Puntos de categoría por pago confirmado",usuario);
            movimiento(c,huesped,reserva,idRegla,"ACUMULACION","CANJEABLE",puntos,referencia+":CANJEABLE","Puntos canjeables por pago confirmado",usuario);
            registrarAscensoSeguro(c,huesped,reserva,usuario,referencia);
            return puntos;
        }
    }

    private void registrarAscensoSeguro(Connection c,int huesped,int reserva,int usuario,String referencia)throws SQLException{
        try { notificaciones.registrarAscenso(c,huesped,reserva,usuario,referencia); }
        catch(SQLException e){
            String m=e.getMessage()==null?"":e.getMessage().toLowerCase();
            if(m.contains("crm_notificacion")||m.contains("crm_historial_rango")||m.contains("consentimiento_whatsapp"))
                Registro.fallo("FidelizacionDAO.outboxPendienteMigracion",e);
            else throw e;
        }
    }
}
