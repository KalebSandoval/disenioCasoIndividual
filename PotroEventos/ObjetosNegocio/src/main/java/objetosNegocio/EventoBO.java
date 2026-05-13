package objetosNegocio;

import Entitys.ENUMS.CategoriaEvento;
import Entitys.Categoria;
import adapters.EventoAdapter;
import daos.EventoDAO;
import dtos.CategoriaDTO;
import dtos.EventoDTO;
import excepciones.NegocioException;
import excepciones.PersistenciaException;
import interfaces.IEventoBO;
import interfaces.IEventoDAO;
import java.util.List;

/**
 * Objeto de negocio para Evento. Implementa patrón Singleton.
 */
public class EventoBO implements IEventoBO {

    private static EventoBO instancia;
    private final IEventoDAO eventoDAO = EventoDAO.getInstance();

    private EventoBO() {

    }

    public static EventoBO getInstance() {
        if (instancia == null) {
            instancia = new EventoBO();
        }
        return instancia;
    }

    @Override
    public EventoDTO guardarEvento(EventoDTO evento) throws NegocioException {
        if (!validarDatos(evento)) {
            throw new NegocioException("Evento inválido.");
        }
        try {
            return EventoAdapter.entidadADTO(eventoDAO.guardar(EventoAdapter.dtoAEntidad(evento)));
        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    @Override
    public List<EventoDTO> obtenerEventosPorCategoria(CategoriaDTO categoria) throws NegocioException {
        try {
            return EventoAdapter.listaDTOs(eventoDAO.buscarTodosCategoria(new Categoria(categoria.getIdCategoria(), CategoriaEvento.valueOf(categoria.getNombreCategoria().name()), categoria.getUrlImagen())));
        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    @Override
    public EventoDTO obtenerEventoPorId(String id) throws NegocioException {
        try {
            return EventoAdapter.entidadADTO(eventoDAO.buscarPorId(id));
        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    @Override
    public boolean reducirDisponibilidadEvento(String id) throws NegocioException {
        try {
            return eventoDAO.reducirDisponibilidad(id);
        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    /**
     * Obtiene todos los eventos activos programados para el día actual.
     *
     * <p>
     * Este método consulta la capa de persistencia para recuperar todos los
     * eventos cuya fecha corresponda al día actual.
     * </p>
     *
     * <p>
     * Solamente se retornan eventos que:
     * </p>
     *
     * <ul>
     * <li>Se encuentren activos.</li>
     * <li>Tengan disponibilidad disponible.</li>
     * </ul>
     *
     * <p>
     * Los resultados obtenidos son convertidos desde entidades del dominio
     * hacia objetos {@link EventoDTO} para ser utilizados por la capa de
     * presentación.
     * </p>
     *
     * @return Lista de eventos programados para el día actual.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * obtención de los eventos.
     */
    @Override
    public List<EventoDTO> obtenerEventosActuales() throws NegocioException {
        try {

            List<EventoDTO> eventos = EventoAdapter.listaDTOs(
                    eventoDAO.obtenerEventosActuales()
            );

            return eventos;

        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    /**
     * Busca eventos cuyo nombre coincida parcial o totalmente con el texto
     * proporcionado.
     *
     * <p>
     * Este método es utilizado principalmente para implementar funcionalidades
     * de búsqueda dinámica o filtros dentro de la interfaz gráfica de usuario.
     * </p>
     *
     * <p>
     * La búsqueda es flexible e insensible a mayúsculas y minúsculas.
     * </p>
     *
     * <p>
     * Antes de realizar la búsqueda, el texto recibido es normalizado
     * eliminando espacios innecesarios al inicio y al final mediante el método
     * {@code trim()}.
     * </p>
     *
     * @param nombre Texto utilizado para buscar coincidencias dentro del nombre
     * de los eventos.
     *
     * @return Lista de eventos que coinciden con el criterio de búsqueda
     * proporcionado.
     *
     * @throws NegocioException Se lanza cuando ocurre un error durante la
     * búsqueda de eventos.
     */
    @Override
    public List<EventoDTO> buscarEventosPorNombre(String nombre) throws NegocioException {
        try {

            if (nombre != null) {
                nombre = nombre.trim();
            }

            List<EventoDTO> eventos = EventoAdapter.listaDTOs(eventoDAO.buscarPorNombre(nombre));

            return eventos;

        } catch (PersistenciaException ex) {
            throw new NegocioException(ex.getMessage());
        }
    }

    public boolean validarDatos(EventoDTO eventoDTO) {
        // 1. Validar que el objeto no sea nulo
        if (eventoDTO == null) {
            return false;
        }

        // 2. Validar Nombre (No nulo, no vacío y aplicar trim/lowercase)
        if (eventoDTO.getNombreEvento() == null || eventoDTO.getNombreEvento().isBlank()) {
            return false;
        }
        // Formateo simple
        eventoDTO.setNombreEvento(eventoDTO.getNombreEvento().trim().toLowerCase());

        // 3. Validar Ubicación
        if (eventoDTO.getUbicacion() == null) {
            return false;
        }
        eventoDTO.setUbicacion(eventoDTO.getUbicacion());

        // 4. Validar Categoría y Estado (Enums)
        if (eventoDTO.getCategoriaEvento() == null || eventoDTO.getEstadoEvento() == null || eventoDTO.getTipoEvento() == null) {
            return false;
        }

        // 5. Validar Fecha (Que no sea nula)
        if (eventoDTO.getFechaHora() == null) {
            return false;
        }

        // 6. Formatear campos opcionales (Información)
        if (eventoDTO.getInformacionEvento() != null) {
            eventoDTO.setInformacionEvento(eventoDTO.getInformacionEvento().trim().toLowerCase());
        }

        if (eventoDTO.getDisponibilidad() == null || eventoDTO.getDisponibilidad() < 0) {
            return false;
        }

        return true; // Si pasó todos los filtros
    }
}
