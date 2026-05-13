/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adaptadores;

import Entitys.AsientoEvento;
import Entitys.Asistencia;
import Entitys.Boleto;
import Entitys.ENUMS.EstadoBoleto;
import Entitys.Empleado;
import daos.AsientoEventoDAO;
import daos.EmpleadoDAO;
import entidadesmongo.AsistenciaMongoEntidad;
import entidadesmongo.BoletoMongoEntidad;
import entidadesresumenmongo.AsientoEventoResumenMongo;
import entidadesresumenmongo.EmpleadoResumenMongo;
import excepciones.PersistenciaException;
import interfaces.IAsientoEventoDAO;
import interfaces.IEmpleadoDAO;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author maria
 */
public class BoletoPersistenciaAdapter {

    private static IAsientoEventoDAO asientoEventoDAO = AsientoEventoDAO.getInstance();
    private static IEmpleadoDAO empleadoDAO = EmpleadoDAO.getInstance();

    public static BoletoMongoEntidad convertirAMongo(Boleto dominio) throws PersistenciaException {
        if (dominio == null) {
            return null;
        }

        BoletoMongoEntidad mongo = new BoletoMongoEntidad();

        mongo.setCodigoQR(dominio.getCodigoQR());
        mongo.setPrecio(dominio.getPrecio());
        mongo.setEstado(dominio.getEstadoBoleto().name());
        mongo.setToken(dominio.getToken());

        if (dominio.getAsiento() != null) {
            AsientoEventoResumenMongo a = new AsientoEventoResumenMongo(
                    convertirStringAObjectId(dominio.getAsiento().getIdAsientoEvento()),
                    convertirStringAObjectId(dominio.getAsiento().getAsiento().getIdAsiento()),
                    convertirStringAObjectId(dominio.getAsiento().getEvento().getIdEvento()));

            mongo.setAsiento(a);
        } else {
            mongo.setAsiento(null);
        }

        if (dominio.getAsistencia() != null) {
            Empleado empleado = empleadoDAO.obtenerEmpleado(dominio.getAsistencia().getEmpleado());

            AsistenciaMongoEntidad asistenciaMongo = new AsistenciaMongoEntidad(new EmpleadoResumenMongo(convertirStringAObjectId(empleado.getIdEmpleado())), dominio.getAsistencia().getFechaHoraRegistro());

            mongo.setAsistencia(asistenciaMongo);
        } else {
            mongo.setAsistencia(null);
        }

        return mongo;
    }

    public static Boleto convertirADominio(BoletoMongoEntidad mongo) throws PersistenciaException {
        if (mongo == null) {
            return null;
        }

        Boleto dominio = new Boleto();

        dominio.setCodigoQR(mongo.getCodigoQR());
        dominio.setPrecio(mongo.getPrecio());
        dominio.setEstadoBoleto(EstadoBoleto.valueOf(mongo.getEstado()));
        dominio.setToken(mongo.getToken());

        if (mongo.getAsiento() != null) {
            AsientoEvento a = asientoEventoDAO.consultarPorId(mongo.getAsiento().getIdComoTexto());
            if (a != null) {
                dominio.setAsiento(a);
            }
        } else {
            mongo.setAsiento(null);
        }

        if (mongo.getAsistencia() != null) {
            Asistencia asistencia = new Asistencia(dominio.getAsistencia().getIdAsistencia(), dominio.getAsistencia().getEmpleado(), dominio.getAsistencia().getFechaHoraRegistro());
            dominio.setAsistencia(asistencia);
        } else {
            dominio.setAsistencia(null);
        }

        return dominio;
    }

    public static List<Boleto> convertirListaADominio(List<BoletoMongoEntidad> lista) throws PersistenciaException {
        List<Boleto> boletos = new ArrayList<>();

        if (lista == null) {
            return boletos;
        }

        for (BoletoMongoEntidad mongo : lista) {
            boletos.add(convertirADominio(mongo));
        }

        return boletos;
    }

    private static ObjectId convertirStringAObjectId(String id) throws PersistenciaException {
        if (id == null || id.isBlank()) {
            return null;
        }
        if (!ObjectId.isValid(id)) {
            throw new PersistenciaException(
                    "El id recibido no tiene formato válido de ObjectId."
            );
        }
        return new ObjectId(id);
    }
}
