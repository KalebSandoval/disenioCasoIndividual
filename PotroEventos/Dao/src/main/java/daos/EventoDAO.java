package daos;

import Entitys.Categoria;
import Entitys.Evento;
import adaptadores.EventoPersistenciaAdapter;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Updates.inc;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import entidadesmongo.EventoMongoEntidad;
import excepciones.PersistenciaException;
import interfaces.IEventoDAO;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;

/**
 * Implementación mock de la DAO de Evento. Simula persistencia en memoria
 * utilizando una lista.
 *
 * * @author Kaleb
 */
public class EventoDAO implements IEventoDAO {

    private final MongoCollection<EventoMongoEntidad> coleccionEventos;

    private static EventoDAO instancia;

    private static final Logger LOG = Logger.getLogger(EventoDAO.class.getName());

    public EventoDAO() {
        this.coleccionEventos = ConexionMongo.obtenerColeccionEventos();
    }

    public static EventoDAO getInstance() {
        if (instancia == null) {
            instancia = new EventoDAO();
        }
        return instancia;
    }

    @Override
    public Evento buscarPorId(String idEvento) throws PersistenciaException {
        try {
            EventoMongoEntidad evento = this.coleccionEventos
                    .find(eq("_id", new ObjectId(idEvento)))
                    .first();

            return EventoPersistenciaAdapter.convertirADominio(evento);

        } catch (MongoException e) {
            throw new PersistenciaException("No fue posible buscar el evento");
        }
    }

    @Override
    public List<Evento> buscarTodosCategoria(Categoria categoria) throws PersistenciaException {
        try {
            Bson filtro = Filters.and(
                    Filters.eq("categoria._id", new ObjectId(categoria.getId())),
                    Filters.eq("estado", "ACTIVO"),
                    Filters.ne("disponibilidad", 0),
                    Filters.gt("fechaHora", LocalDateTime.now()));

            List<EventoMongoEntidad> eventos = coleccionEventos
                    .find(filtro)
                    .into(new ArrayList<>());
            return EventoPersistenciaAdapter.convetirListaADominio(eventos);
        } catch (MongoException e) {
            throw new PersistenciaException("No fue posible obtener los eventos");
        }
    }

    @Override
    public Evento guardar(Evento evento) throws PersistenciaException {
        if (evento == null) {
            throw new PersistenciaException("El evento no puede ser null");
        }

        if (evento.getFechaHora() == null) {
            evento.setFechaHora(LocalDateTime.now());
        }

        try {
            EventoMongoEntidad e = EventoPersistenciaAdapter.convertirAMongo(evento);
            InsertOneResult resultado = this.coleccionEventos.insertOne(e);

            if (resultado.getInsertedId() == null) {
                throw new PersistenciaException("Error al guardar.");
            }
            ObjectId idGenerado = resultado.getInsertedId().asObjectId().getValue();
            //String idGenerado = resultado.getInsertedId().asObjectId().getValue().toHexString();

            e.setId(idGenerado);

            return EventoPersistenciaAdapter.convertirADominio(e);

        } catch (MongoException e) {
            throw new PersistenciaException("No fue posible guardar el evento");
        }
    }

    /*
    creo q esto está mal ya q nunca actualizamos eventos nosotros, a lo mucho
    les restamos disponibilidad pero para eso está el método de abajo
     */
    @Override
    public Evento actualizarEvento(Evento evento) throws PersistenciaException {
        if (evento == null) {
            throw new PersistenciaException("El evento no puede ser null");
        }

        if (evento.getIdEvento() == null) {
            throw new PersistenciaException("El id del evento es requerido");
        }

        try {
            EventoMongoEntidad e = EventoPersistenciaAdapter.convertirAMongo(evento);

            UpdateResult resultado = this.coleccionEventos
                    .replaceOne(eq("_id", new ObjectId(evento.getIdEvento())), e);

            if (resultado.getMatchedCount() == 0) {
                throw new PersistenciaException("No se encontró el evento");
            }

            return EventoPersistenciaAdapter.convertirADominio(e);

        } catch (MongoException e) {
            throw new PersistenciaException("No fue posible actualizar el evento");
        }
    }

    @Override
    public boolean reducirDisponibilidad(String idEvento) throws PersistenciaException {
        if (idEvento == null) {
            throw new PersistenciaException("El id del evento es requerido.");
        }
        try {
            Bson filtro = Filters.and(
                    Filters.eq("_id", new ObjectId(idEvento)),
                    Filters.ne("disponibilidad", 0));

            Bson disminucion = inc("disponibilidad", -1);

            UpdateResult resultado = coleccionEventos.updateOne(filtro, disminucion);

            return resultado.getModifiedCount() > 0;

        } catch (MongoException me) {
            throw new PersistenciaException("No fue posible disminuir la capacidad del evento.");
        }
    }

    /**
     * Obtiene todos los eventos activos programados para el día actual.
     *
     * <p>
     * Este método realiza una consulta en la base de datos para recuperar todos
     * los eventos cuya fecha se encuentre dentro del rango del día actual,
     * desde las 00:00 horas hasta antes de las 00:00 horas del siguiente día.
     * </p>
     *
     * <p>
     * Solamente se consideran eventos que:
     * </p>
     *
     * <ul>
     * <li>Tengan estado {@code ACTIVO}.</li>
     * <li>Cuenten con disponibilidad mayor a cero.</li>
     * </ul>
     *
     * <p>
     * El resultado obtenido es convertido desde entidades de persistencia
     * {@link EventoMongoEntidad} a objetos del dominio {@link Evento}.
     * </p>
     *
     * @return Lista de eventos disponibles programados para el día actual.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * consulta de los eventos en MongoDB.
     */
    @Override
    public List<Evento> obtenerEventosActuales() throws PersistenciaException {

        try {

            LOG.info("Buscando eventos programados para el día actual.");

            LocalDateTime inicioDia = LocalDateTime.now()
                    .withHour(0)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);

            LocalDateTime finDia = inicioDia.plusDays(1);

            Bson filtro = Filters.and(
                    Filters.eq("estado", "ACTIVO"),
                    Filters.ne("disponibilidad", 0),
                    Filters.gte("fechaHora", inicioDia),
                    Filters.lt("fechaHora", finDia)
            );

            List<EventoMongoEntidad> eventos = coleccionEventos.find(filtro).into(new ArrayList<>());

            LOG.info(() -> "Eventos encontrados para el día actual: " + eventos.size());

            return EventoPersistenciaAdapter.convetirListaADominio(eventos);

        } catch (MongoException e) {

            LOG.severe(() -> "Error al obtener los eventos del día: " + e.getMessage());

            throw new PersistenciaException("No fue posible obtener los eventos del día.");
        }
    }

    /**
     * Busca eventos activos cuyo nombre coincida parcial o totalmente con el
     * texto proporcionado.
     *
     * <p>
     * Este método utiliza una expresión regular para realizar una búsqueda
     * flexible e insensible a mayúsculas y minúsculas sobre el campo
     * {@code nombreEvento}.
     * </p>
     *
     * <p>
     * Solamente se consideran eventos que:
     * </p>
     *
     * <ul>
     * <li>Tengan estado {@code ACTIVO}.</li>
     * <li>Cuenten con disponibilidad mayor a cero.</li>
     * <li>Tengan una fecha posterior a la actual.</li>
     * </ul>
     *
     * <p>
     * Este método es ideal para implementar buscadores dinámicos o filtros en
     * tiempo real dentro de la interfaz gráfica.
     * </p>
     *
     * @param nombre Texto utilizado para buscar coincidencias dentro del nombre
     * de los eventos.
     *
     * @return Lista de eventos que coinciden con el criterio de búsqueda
     * proporcionado.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * consulta en MongoDB.
     */
    @Override
    public List<Evento> buscarPorNombre(String nombre) throws PersistenciaException {

        if (nombre == null || nombre.isBlank()) {

            LOG.warning("Se intentó buscar eventos con un nombre vacío.");

            return obtenerEventosActuales();
        }

        try {

            LOG.info(() -> "Buscando eventos por nombre: " + nombre);

            Bson filtro = Filters.and(
                    Filters.regex("nombreEvento", nombre, "i"),
                    Filters.eq("estado", "ACTIVO"),
                    Filters.ne("disponibilidad", 0),
                    Filters.gt("fechaHora", LocalDateTime.now())
            );

            List<EventoMongoEntidad> eventos = coleccionEventos
                    .find(filtro)
                    .into(new ArrayList<>());

            LOG.info(() -> "Eventos encontrados con el filtro '" + nombre + "': " + eventos.size());

            return EventoPersistenciaAdapter
                    .convetirListaADominio(eventos);

        } catch (MongoException e) {

            LOG.severe(() -> "Error al buscar eventos por nombre: " + e.getMessage());

            throw new PersistenciaException("No fue posible buscar los eventos.");
        }
    }

}
