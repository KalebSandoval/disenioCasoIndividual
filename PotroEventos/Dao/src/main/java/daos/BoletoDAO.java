package daos;

import Entitys.AsientoEvento;
import Entitys.Asistencia;
import Entitys.Boleto;
import adaptadores.BoletoPersistenciaAdapter;
import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.BsonField;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.UpdateResult;
import conexion.ConexionMongo;
import entidadesmongo.BoletoMongoEntidad;
import excepciones.PersistenciaException;
import interfaces.IBoletoDAO;
import java.util.logging.Logger;
import static com.mongodb.client.model.Filters.eq;
import entidadesmongo.AsistenciaMongoEntidad;
import entidadesmongo.ResumenBoletosEvento;
import entidadesresumenmongo.EmpleadoResumenMongo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.ObjectId;
import entidadesresumenmongo.AsientoEventoResumenMongo;

/**
 * DAO encargado de gestionar las operaciones de persistencia relacionadas con
 * boletos.
 *
 * <p>
 * Esta clase permite:
 * </p>
 *
 * <ul>
 * <li>Buscar boletos.</li>
 * <li>Validar boletos.</li>
 * <li>Actualizar estados.</li>
 * </ul>
 *
 * <p>
 * La clase implementa el patrón Singleton.
 * </p>
 *
 * @author Brian Sandoval - 262741
 */
public class BoletoDAO implements IBoletoDAO {

    /**
     * Instancia única del DAO.
     */
    private static BoletoDAO instancia;

    /**
     * Logger del sistema.
     */
    private static final Logger LOG = Logger.getLogger(BoletoDAO.class.getName());

    /**
     * Colección de boletos.
     */
    private final MongoCollection<BoletoMongoEntidad> coleccionBoletos;

    /**
     * Constructor privado.
     */
    private BoletoDAO() {
        this.coleccionBoletos = ConexionMongo.obtenerColeccionBoletos();
    }

    /**
     * Obtiene la instancia única del DAO.
     *
     * @return Instancia de {@link BoletoDAO}.
     */
    public static BoletoDAO getInstance() {

        if (instancia == null) {
            instancia = new BoletoDAO();
        }

        return instancia;
    }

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
    @Override
    public Boleto buscarPorToken(String token) throws PersistenciaException {

        if (token == null || token.isBlank()) {

            LOG.warning("Se intentó buscar un boleto con token vacío.");

            throw new PersistenciaException("El token es requerido.");
        }

        try {

            LOG.info(() -> "Buscando boleto con token: " + token);

            BoletoMongoEntidad boleto = coleccionBoletos.find(eq("token", token)).first();

            return BoletoPersistenciaAdapter.convertirADominio(boleto);

        } catch (MongoException e) {

            LOG.severe(() -> "Error al buscar boleto: " + e.getMessage());

            throw new PersistenciaException("No fue posible buscar el boleto.");
        }
    }

    /**
     * Actualiza el estado de un boleto.
     *
     * @param token Token del boleto.
     *
     * @param estado Nuevo estado.
     *
     * @return {@code true} si el estado fue actualizado correctamente.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * actualización.
     */
    @Override
    public boolean actualizarEstado(String token, String estado) throws PersistenciaException {

        if (token == null || token.isBlank()) {

            LOG.warning("Se intentó actualizar un boleto con token vacío.");

            throw new PersistenciaException("El token es requerido.");
        }

        try {

            LOG.info("Actualizando estado del boleto.");

            Bson actualizacion = Updates.set("estado", estado);

            UpdateResult resultado = coleccionBoletos.updateOne(eq("token", token), actualizacion);

            return resultado.getModifiedCount() > 0;

        } catch (MongoException e) {

            LOG.severe(() -> "Error al actualizar boleto: " + e.getMessage());

            throw new PersistenciaException("No fue posible actualizar el boleto.");
        }
    }

    /**
     * Registra la asistencia de un boleto utilizando su token.
     *
     * <p>
     * Este método realiza las siguientes validaciones:
     * </p>
     *
     * <ul>
     * <li>Verifica que el token no sea nulo o vacío.</li>
     * <li>Comprueba que el boleto exista.</li>
     * <li>Valida que el boleto no tenga una asistencia previamente
     * registrada.</li>
     * <li>Verifica que el boleto no tenga estado {@code USADO}.</li>
     * </ul>
     *
     * <p>
     * Si las validaciones son correctas:
     * </p>
     *
     * <ul>
     * <li>Se registra la asistencia dentro del boleto.</li>
     * <li>Se actualiza la fecha y hora actual.</li>
     * <li>Se cambia el estado del boleto a {@code USADO}.</li>
     * </ul>
     *
     * @param token Token único del boleto.
     *
     * @param asistencia Información de asistencia a registrar.
     *
     * @return Asistencia registrada.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * operación o alguna validación no se cumple.
     */
    @Override
    public Asistencia registrarAsistencia(String token, Asistencia asistencia) throws PersistenciaException {

        if (token == null || token.isBlank()) {
            LOG.warning("Se intentó registrar asistencia con un token vacío.");
            throw new PersistenciaException("El token es requerido.");
        }

        if (asistencia == null) {
            LOG.warning("La asistencia enviada es nula.");
            throw new PersistenciaException("La asistencia es requerida.");
        }

        try {

            LOG.info(() -> "Buscando boleto con token: " + token);

            BoletoMongoEntidad boleto = coleccionBoletos.find(Filters.eq("token", token)).first();

            if (boleto == null) {
                LOG.warning(() -> "No se encontró un boleto con el token: " + token);

                throw new PersistenciaException("No se encontró el boleto.");
            }

            if ("USADO".equalsIgnoreCase(boleto.getEstado())) {

                LOG.warning("El boleto ya fue utilizado.");

                throw new PersistenciaException("El boleto ya fue utilizado.");
            }

            if (boleto.getAsistencia() != null) {

                LOG.warning("La asistencia ya fue registrada.");

                throw new PersistenciaException("La asistencia ya fue registrada.");
            }

            AsistenciaMongoEntidad asistenciaMongo = new AsistenciaMongoEntidad();

            asistenciaMongo.setEmpleado(new EmpleadoResumenMongo(new ObjectId(asistencia.getEmpleado().getIdEmpleado())));

            asistenciaMongo.setFechaHoraRegistro(LocalDateTime.now());

            Bson actualizacion = Updates.combine(Updates.set("estado", "USADO"), Updates.set("asistencia", asistenciaMongo));

            UpdateResult resultado = coleccionBoletos.updateOne(Filters.eq("token", token), actualizacion);

            if (resultado.getModifiedCount() == 0) {

                LOG.warning("No fue posible registrar la asistencia.");

                throw new PersistenciaException("No fue posible registrar la asistencia.");
            }

            LOG.info("Asistencia registrada correctamente.");

            return asistencia;

        } catch (MongoException e) {

            LOG.severe(() -> "Error al registrar asistencia: " + e.getMessage());

            throw new PersistenciaException("No fue posible registrar la asistencia.");
        }
    }

    /**
     * Obtiene un resumen estadístico de los boletos pertenecientes a un evento.
     *
     * <p>
     * Este método utiliza un pipeline de agregación de MongoDB para calcular:
     * </p>
     *
     * <ul>
     * <li><b>Vendidos:</b> boletos cuyo estado es diferente de DISPONIBLE.</li>
     * <li><b>Asistidos:</b> boletos que ya tienen una asistencia
     * registrada.</li>
     * <li><b>Pendientes:</b> boletos vendidos que aún no registran
     * asistencia.</li>
     * </ul>
     *
     * <p>
     * La consulta se realiza directamente sobre la colección de boletos,
     * utilizando operaciones de agregación para evitar traer documentos
     * innecesarios a memoria.
     * </p>
     *
     * @param idEvento Identificador del evento del cual se desea obtener el
     * resumen estadístico.
     *
     * @return Objeto {@link ResumenBoletosEvento} con la información calculada.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * ejecución de la consulta en MongoDB.
     */
    @Override
    public ResumenBoletosEvento obtenerResumenBoletosEvento(String idEvento) throws PersistenciaException {

        try {

            LOG.info(() -> "Obteniendo resumen de boletos del evento: " + idEvento);

            /**
             * Pipeline de agregación.
             *
             * <p>
             * Primera etapa: Filtra únicamente los boletos que pertenecen al
             * evento indicado.
             * </p>
             *
             * <p>
             * Segunda etapa: Agrupa todos los documentos y calcula estadísticas
             * usando expresiones condicionales.
             * </p>
             */
            List<Bson> pipeline = List.of(
                    /**
                     * Filtra los boletos cuyo asiento pertenece al evento.
                     */
                    Aggregates.match(Filters.eq("asiento.evento", new ObjectId(idEvento))),
                    /**
                     * Agrupa todos los resultados en un único documento
                     * estadístico.
                     */
                    Aggregates.group(null,
                            /**
                             * Cuenta boletos vendidos.
                             *
                             * <p>
                             * Se considera vendido todo boleto cuyo estado no
                             * sea DISPONIBLE.
                             * </p>
                             */
                            new BsonField("vendidos", new Document("$sum", new Document("$cond", List.of(new Document("$ne", List.of("$estado", "DISPONIBLE")), 1, 0)))),
                            /**
                             * Cuenta boletos asistidos.
                             *
                             * <p>
                             * Se considera asistido todo boleto que tenga
                             * información de asistencia registrada.
                             * </p>
                             */
                            new BsonField("asistidos", new Document("$sum", new Document("$cond", List.of(new Document("$ne", List.of("$asistencia", null)), 1, 0)))),
                            /**
                             * Cuenta boletos pendientes.
                             *
                             * <p>
                             * Un boleto pendiente es aquel que:
                             * </p>
                             *
                             * <ul>
                             * <li>Ya fue vendido.</li>
                             * <li>No tiene asistencia registrada.</li>
                             * </ul>
                             */
                            new BsonField("pendientes", new Document("$sum", new Document("$cond", List.of(new Document("$and", List.of(new Document("$ne", List.of("$estado", "DISPONIBLE")), new Document("$eq", List.of("$asistencia", null)))), 1, 0))))
                    )
            );

            /**
             * Ejecuta el pipeline y obtiene el primer resultado.
             *
             * <p>
             * El resultado será un documento con los campos: vendidos,
             * asistidos y pendientes.
             * </p>
             */
            Document resultado = coleccionBoletos
                    .withDocumentClass(Document.class)
                    .aggregate(pipeline)
                    .first();

            long vendidos = 0;
            long asistidos = 0;
            long pendientes = 0;

            /**
             * Extrae los valores numéricos del documento resultado.
             */
            if (resultado != null) {

                Number vendidosNumero = resultado.get("vendidos", Number.class);
                Number asistidosNumero = resultado.get("asistidos", Number.class);
                Number pendientesNumero = resultado.get("pendientes", Number.class);

                if (vendidosNumero != null) {
                    vendidos = vendidosNumero.longValue();
                }
                if (asistidosNumero != null) {
                    asistidos = asistidosNumero.longValue();
                }
                if (pendientesNumero != null) {
                    pendientes = pendientesNumero.longValue();
                }
            }

            LOG.info(
                    "Resumen obtenido correctamente. "
                    + "Vendidos: " + vendidos
                    + ", Asistidos: " + asistidos
                    + ", Pendientes: " + pendientes
            );

            /**
             * Retorna el resumen estadístico construido.
             */
            return new ResumenBoletosEvento(vendidos, asistidos, pendientes);

        } catch (MongoException e) {

            LOG.severe(()
                    -> "Error al obtener resumen de boletos: "
                    + e.getMessage()
            );

            throw new PersistenciaException(
                    "No fue posible obtener el resumen de boletos."
            );
        }
    }

    /**
     * Obtiene los asientos correspondientes a boletos que ya registraron
     * asistencia.
     *
     * <p>
     * Este método recupera únicamente los asientos pertenecientes a boletos que
     * cuentan con una asistencia registrada.
     * </p>
     *
     * @param idEvento Identificador del evento.
     *
     * @return Lista de asientos utilizados.
     *
     * @throws PersistenciaException Se lanza cuando ocurre un error durante la
     * consulta.
     */
    @Override
    public List<AsientoEvento> obtenerAsientosConAsistencia(
            String idEvento
    ) throws PersistenciaException {

        try {

            LOG.info(() -> "Buscando asientos con asistencia del evento: " + idEvento);

            Bson filtro = Filters.and(
                    Filters.eq(
                            "asiento.evento",
                            new ObjectId(idEvento)
                    ),
                    Filters.ne(
                            "asistencia",
                            null
                    )
            );

            List<BoletoMongoEntidad> boletos = coleccionBoletos.find(filtro).into(new ArrayList<>());

            List<AsientoEvento> asientos = new ArrayList<>();

            for (BoletoMongoEntidad boleto : boletos) {
                AsientoEventoResumenMongo resumen = boleto.getAsiento();

                if (resumen != null) {
                    AsientoEvento asiento = new AsientoEvento();
                    asiento.setIdAsientoEvento(resumen.getIdComoTexto());
                    asientos.add(asiento);
                }
            }

            LOG.info(() -> "Asientos encontrados con asistencia: " + asientos.size());

            return asientos;

        } catch (MongoException e) {

            LOG.severe(() -> "Error al obtener asientos con asistencia: " + e.getMessage());

            throw new PersistenciaException("No fue posible obtener los asientos.");
        }
    }

}
