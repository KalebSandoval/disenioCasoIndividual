package entidadesmongo;

/**
 * Record que representa un resumen estadístico de los boletos de un evento.
 *
 * <p>
 * Esta estructura se utiliza exclusivamente para consultas y lectura de datos,
 * permitiendo almacenar información resumida sobre:
 * </p>
 *
 * <ul>
 * <li>Cantidad de boletos vendidos.</li>
 * <li>Cantidad de boletos utilizados.</li>
 * <li>Cantidad de boletos pendientes por utilizar.</li>
 * </ul>
 *
 * <p>
 * Al ser un {@code record}, sus valores son inmutables después de su creación.
 * </p>
 *
 * @param vendidos Cantidad total de boletos vendidos.
 * @param usados Cantidad total de boletos utilizados.
 * @param pendientes Cantidad total de boletos pendientes por utilizar.
 *
 * @author Brian Sandoval - 262741
 */
public record ResumenBoletosEvento(
        long vendidos,
        long asistidos,
        long pendientes
        ) {

}
