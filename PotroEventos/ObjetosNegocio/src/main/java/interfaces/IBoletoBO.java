package interfaces;

import dtos.AsientoEventoDTO;
import dtos.AsistenciaDTO;
import dtos.BoletoDTO;
import dtos.ResumenBoletosEventoDTO;
import entidadesmongo.ResumenBoletosEvento;
import excepciones.NegocioException;
import java.util.List;

/**
 * Interfaz que define las operaciones de negocio relacionadas con boletos.
 *
 * <p>
 * Esta interfaz permite:
 * </p>
 *
 * <ul>
 * <li>Buscar boletos.</li>
 * <li>Actualizar estados.</li>
 * <li>Registrar asistencias.</li>
 * <li>Consultar estadísticas de boletos.</li>
 * <li>Obtener asientos utilizados.</li>
 * </ul>
 *
 * @author Brian Sandoval - 262741
 */
public interface IBoletoBO {

    /**
     * Busca un boleto utilizando su token.
     *
     * @param token Token único del boleto.
     *
     * @return Boleto encontrado convertido a DTO.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * búsqueda o el token es inválido.
     */
    BoletoDTO buscarPorToken(String token) throws NegocioException;

    /**
     * Actualiza el estado de un boleto.
     *
     * @param token Token del boleto.
     *
     * @param estado Nuevo estado del boleto.
     *
     * @return {@code true} si la actualización fue realizada correctamente.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * actualización o los datos son inválidos.
     */
    boolean actualizarEstado(String token, String estado) throws NegocioException;

    /**
     * Registra la asistencia de un boleto.
     *
     * @param token Token único del boleto.
     *
     * @param asistenciaDTO Información de asistencia.
     *
     * @return Asistencia registrada.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante el
     * registro o los datos son inválidos.
     */
    AsistenciaDTO registrarAsistencia(String token, AsistenciaDTO asistenciaDTO) throws NegocioException;

    /**
     * Obtiene un resumen estadístico de los boletos de un evento.
     *
     * <p>
     * El resumen incluye:
     * </p>
     *
     * <ul>
     * <li>Boletos vendidos.</li>
     * <li>Boletos asistidos.</li>
     * <li>Boletos pendientes.</li>
     * </ul>
     *
     * @param idEvento Identificador del evento.
     *
     * @return Resumen estadístico del evento.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * consulta o el identificador es inválido.
     */
    ResumenBoletosEventoDTO obtenerResumenBoletosEvento(String idEvento) throws NegocioException;

    /**
     * Obtiene los asientos correspondientes a boletos que registraron
     * asistencia.
     *
     * @param idEvento Identificador del evento.
     *
     * @return Lista de asientos utilizados.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * consulta o el identificador es inválido.
     */
    List<AsientoEventoDTO> obtenerAsientosConAsistencia(String idEvento) throws NegocioException;

}
