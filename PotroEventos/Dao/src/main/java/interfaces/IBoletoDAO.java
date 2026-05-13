package interfaces;

import Entitys.AsientoEvento;
import Entitys.Asistencia;
import Entitys.Boleto;
import entidadesmongo.ResumenBoletosEvento;
import excepciones.PersistenciaException;
import java.util.List;

/**
 * Interfaz que define las operaciones de persistencia relacionadas con boletos.
 *
 * <p>
 * Esta interfaz permite:
 * </p>
 *
 * <ul>
 * <li>Buscar boletos.</li>
 * <li>Validar boletos.</li>
 * <li>Actualizar estados.</li>
 * </ul>
 *
 * @author Brian Sandoval - 262741
 */
public interface IBoletoDAO {

    /**
     * Busca un boleto utilizando su token.
     *
     * @param token Token del boleto.
     *
     * @return Boleto encontrado o {@code null} si no existe.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * consulta.
     */
    Boleto buscarPorToken(String token) throws PersistenciaException;

    /**
     * Actualiza el estado de un boleto.
     *
     * @param token Token del boleto.
     *
     * @param estado Nuevo estado.
     *
     * @return {@code true} si la actualización fue exitosa.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * actualización.
     */
    boolean actualizarEstado(String token, String estado) throws PersistenciaException;

    /**
     * Registra una asistencia utilizando el token de un boleto.
     *
     * @param token Token del boleto.
     *
     * @param asistencia Asistencia a registrar.
     *
     * @return Asistencia registrada.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * operación.
     */
    Asistencia registrarAsistencia(String token, Asistencia asistencia) throws PersistenciaException;

    /**
     * Obtiene un resumen estadístico de los boletos pertenecientes a un evento.
     *
     * @param idEvento Identificador del evento del cual se desea obtener el
     * resumen estadístico.
     *
     * @return Objeto {@link ResumenBoletosEvento} con la información calculada.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * ejecución de la consulta en MongoDB.
     */
    ResumenBoletosEvento obtenerResumenBoletosEvento(String idEvento) throws PersistenciaException;

    /**
     * Obtiene los asientos correspondientes a boletos que registraron
     * asistencia.
     *
     * @param idEvento Identificador del evento.
     *
     * @return Lista de asientos utilizados.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * consulta.
     */
    List<AsientoEvento> obtenerAsientosConAsistencia(String idEvento) throws PersistenciaException;

}
