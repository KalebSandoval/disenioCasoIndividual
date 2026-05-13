package interfaces;

import dtos.CategoriaDTO;
import dtos.EventoDTO;
import excepciones.NegocioException;
import java.util.List;

/**
 * Define la lógica de negocio para la gestión de eventos.
 *
 * Se encarga de validar reglas antes de interactuar con la DAO.
 *
 * @author Kaleb
 */
public interface IEventoBO {

    /*
    creo q esto está mal ya q nunca registramos eventos nosotros
     */
    EventoDTO guardarEvento(EventoDTO evento) throws NegocioException;

    List<EventoDTO> obtenerEventosPorCategoria(CategoriaDTO categoria) throws NegocioException;

    EventoDTO obtenerEventoPorId(String id) throws NegocioException;

    boolean reducirDisponibilidadEvento(String id) throws NegocioException;

    /**
     * Obtiene todos los eventos activos programados para el día actual.
     *
     * @return Lista de eventos disponibles del día actual.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * obtención de eventos.
     */
    List<EventoDTO> obtenerEventosActuales()
            throws NegocioException;

    /**
     * Busca eventos cuyo nombre coincida parcial o totalmente con el texto
     * proporcionado.
     *
     * @param nombre Texto utilizado para buscar eventos por nombre.
     *
     * @return Lista de eventos encontrados que coinciden con el criterio de
     * búsqueda.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * búsqueda.
     */
    List<EventoDTO> buscarEventosPorNombre(String nombre)
            throws NegocioException;
}
