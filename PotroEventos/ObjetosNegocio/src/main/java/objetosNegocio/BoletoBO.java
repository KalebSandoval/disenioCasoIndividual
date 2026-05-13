package objetosNegocio;

import Entitys.Asistencia;
import Entitys.Boleto;
import adapters.AsientoEventoAdapter;
import adapters.AsistenciaAdapter;
import adapters.BoletoAdapter;
import adapters.ResumenBoletosEventoAdapter;
import daos.BoletoDAO;
import dtos.AsientoEventoDTO;
import dtos.AsistenciaDTO;
import dtos.BoletoDTO;
import dtos.ResumenBoletosEventoDTO;
import entidadesmongo.ResumenBoletosEvento;
import excepciones.NegocioException;
import excepciones.PersistenciaException;
import interfaces.IBoletoBO;
import interfaces.IBoletoDAO;
import java.util.List;

/**
 * Objeto de negocio encargado de gestionar las operaciones relacionadas con
 * boletos.
 *
 * <p>
 * Esta clase contiene la lógica de negocio necesaria para:
 * </p>
 *
 * <ul>
 * <li>Buscar boletos.</li>
 * <li>Actualizar estados de boletos.</li>
 * <li>Registrar asistencias.</li>
 * <li>Consultar estadísticas de acceso.</li>
 * <li>Obtener asientos utilizados.</li>
 * </ul>
 *
 * <p>
 * La clase implementa el patrón Singleton para garantizar una única instancia
 * durante toda la ejecución de la aplicación.
 * </p>
 *
 * @author Brian Sandoval - 262741
 */
public class BoletoBO implements IBoletoBO {

    /**
     * Instancia única del BO.
     */
    private static BoletoBO instancia;

    /**
     * DAO encargado de la persistencia de boletos.
     */
    private final IBoletoDAO boletoDAO = BoletoDAO.getInstance();

    /**
     * Constructor privado de la clase.
     */
    private BoletoBO() {

    }

    /**
     * Obtiene la instancia única del BO.
     *
     * @return Instancia de {@link BoletoBO}.
     */
    public static BoletoBO getInstance() {

        if (instancia == null) {
            instancia = new BoletoBO();
        }

        return instancia;
    }

    /**
     * Busca un boleto utilizando su token.
     *
     * @param token Token único del boleto.
     *
     * @return Boleto encontrado convertido a DTO.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>El token es inválido.</li>
     * <li>Ocurre un error durante la búsqueda.</li>
     * </ul>
     */
    @Override
    public BoletoDTO buscarPorToken(String token) throws NegocioException {

        if (token == null || token.isBlank()) {
            throw new NegocioException("El token es requerido.");
        }

        try {

            Boleto boleto = boletoDAO.buscarPorToken(token);

            return BoletoAdapter.entidadADTO(boleto);

        } catch (PersistenciaException ex) {

            throw new NegocioException(ex.getMessage());
        }
    }

    /**
     * Actualiza el estado de un boleto.
     *
     * @param token Token del boleto.
     *
     * @param estado Nuevo estado del boleto.
     *
     * @return {@code true} si la actualización fue realizada correctamente.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>El token es inválido.</li>
     * <li>El estado es inválido.</li>
     * <li>Ocurre un error durante la actualización.</li>
     * </ul>
     */
    @Override
    public boolean actualizarEstado(String token, String estado) throws NegocioException {

        if (token == null || token.isBlank()) {
            throw new NegocioException("El token es requerido.");
        }

        if (estado == null || estado.isBlank()) {
            throw new NegocioException("El estado es requerido.");
        }

        try {

            return boletoDAO.actualizarEstado(token, estado);

        } catch (PersistenciaException ex) {

            throw new NegocioException(ex.getMessage());
        }
    }

    /**
     * Registra la asistencia de un boleto utilizando su token.
     *
     * @param token Token único del boleto.
     *
     * @param asistenciaDTO Información de asistencia.
     *
     * @return Asistencia registrada convertida a DTO.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>El token es inválido.</li>
     * <li>La asistencia es inválida.</li>
     * <li>Ocurre un error durante el registro.</li>
     * </ul>
     */
    @Override
    public AsistenciaDTO registrarAsistencia(String token, AsistenciaDTO asistenciaDTO) throws NegocioException {

        if (token == null || token.isBlank()) {
            throw new NegocioException("El token es requerido.");
        }

        if (asistenciaDTO == null) {
            throw new NegocioException("La asistencia es requerida.");
        }

        try {

            Asistencia asistencia = boletoDAO.registrarAsistencia(token, AsistenciaAdapter.convertirAsistenciaEntidad(asistenciaDTO));

            return AsistenciaAdapter.convertirAsistenciaDTO(asistencia);

        } catch (PersistenciaException ex) {

            throw new NegocioException(ex.getMessage());
        }
    }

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
     * @return Resumen estadístico de boletos.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>El identificador del evento es inválido.</li>
     * <li>Ocurre un error durante la consulta.</li>
     * </ul>
     */
    @Override
    public ResumenBoletosEventoDTO obtenerResumenBoletosEvento(String idEvento) throws NegocioException {

        if (idEvento == null || idEvento.isBlank()) {
            throw new NegocioException("El id del evento es requerido.");
        }

        try {
            return ResumenBoletosEventoAdapter.entidadADTO(boletoDAO.obtenerResumenBoletosEvento(idEvento));

        } catch (PersistenciaException ex) {

            throw new NegocioException(ex.getMessage());
        }
    }

    /**
     * Obtiene los asientos correspondientes a boletos que ya registraron
     * asistencia.
     *
     * @param idEvento Identificador del evento.
     *
     * @return Lista de asientos utilizados convertidos a DTO.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>El identificador del evento es inválido.</li>
     * <li>Ocurre un error durante la consulta.</li>
     * </ul>
     */
    @Override
    public List<AsientoEventoDTO> obtenerAsientosConAsistencia(String idEvento
    ) throws NegocioException {

        if (idEvento == null || idEvento.isBlank()) {
            throw new NegocioException("El id del evento es requerido.");
        }

        try {

            return AsientoEventoAdapter.listaEntidadADTO(boletoDAO.obtenerAsientosConAsistencia(idEvento));

        } catch (PersistenciaException ex) {

            throw new NegocioException(ex.getMessage());
        }
    }

}
