package untrm.hotel_san_antonio.modelo;

import java.time.LocalDateTime;

public class PerfilCliente {
    private int idPerfil;
    private int idHuesped;
    private String estadoParticipacion = "ACTIVO";
    private String canalContacto;
    private boolean consentimientoComercial;
    private LocalDateTime fechaConsentimiento;

    public PerfilCliente() { }
    public PerfilCliente(int idPerfil, int idHuesped, String estadoParticipacion, String canalContacto,
                         boolean consentimientoComercial, LocalDateTime fechaConsentimiento) {
        this.idPerfil = idPerfil; this.idHuesped = idHuesped; this.estadoParticipacion = estadoParticipacion;
        this.canalContacto = canalContacto; this.consentimientoComercial = consentimientoComercial;
        this.fechaConsentimiento = fechaConsentimiento;
    }
    public int getIdPerfil() { return idPerfil; }
    public int getIdHuesped() { return idHuesped; }
    public String getEstadoParticipacion() { return estadoParticipacion; }
    public String getCanalContacto() { return canalContacto; }
    public boolean isConsentimientoComercial() { return consentimientoComercial; }
    public LocalDateTime getFechaConsentimiento() { return fechaConsentimiento; }
    public void setEstadoParticipacion(String v) { estadoParticipacion = v; }
    public void setCanalContacto(String v) { canalContacto = v; }
    public void setConsentimientoComercial(boolean v) { consentimientoComercial = v; }
    public void setFechaConsentimiento(LocalDateTime v) { fechaConsentimiento = v; }
}
