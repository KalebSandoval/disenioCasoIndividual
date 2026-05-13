package dtos;

/**
 * DTO que representa un resumen estadístico de los boletos de un evento.
 *
 * <p>
 * Esta clase se utiliza en la capa de presentación y negocio para transportar
 * información resumida sobre los boletos de un evento.
 * </p>
 *
 * @param vendidos Cantidad total de boletos vendidos.
 * @param asistidos Cantidad total de boletos utilizados.
 * @param pendientes Cantidad total de boletos pendientes por utilizar.
 *
 * @author Brian Sandoval - 262741
 */
public record ResumenBoletosEventoDTO(
        long vendidos,
        long asistidos,
        long pendientes
        ) {

}
