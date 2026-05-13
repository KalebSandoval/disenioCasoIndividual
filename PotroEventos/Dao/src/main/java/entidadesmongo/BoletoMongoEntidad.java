package entidadesmongo;

import entidadesresumenmongo.AsientoEventoResumenMongo;

/**
 *
 * @author maria
 */
public class BoletoMongoEntidad {

    private String codigoQR;
    private double precio;
    private String estado;
    private AsientoEventoResumenMongo asiento;
    private String token;
    private AsistenciaMongoEntidad asistencia;

    public BoletoMongoEntidad() {
    }

    public BoletoMongoEntidad(String codigoQR, double precio, String estado, AsientoEventoResumenMongo asiento, String token, AsistenciaMongoEntidad asistencia) {
        this.codigoQR = codigoQR;
        this.precio = precio;
        this.estado = estado;
        this.asiento = asiento;
        this.token = token;
        this.asistencia = asistencia;
    }

    public String getCodigoQR() {
        return codigoQR;
    }

    public void setCodigoQR(String codigoQR) {
        this.codigoQR = codigoQR;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public AsientoEventoResumenMongo getAsiento() {
        return asiento;
    }

    public void setAsiento(AsientoEventoResumenMongo asiento) {
        this.asiento = asiento;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public AsistenciaMongoEntidad getAsistencia() {
        return asistencia;
    }

    public void setAsistencia(AsistenciaMongoEntidad asistencia) {
        this.asistencia = asistencia;
    }

}
