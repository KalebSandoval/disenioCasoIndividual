package adapters;

import dtos.ResumenBoletosEventoDTO;
import entidadesmongo.ResumenBoletosEvento;

/**
 * Adaptador encargado de convertir objetos {@link ResumenBoletosEvento} y
 * {@link ResumenBoletosEventoDTO}.
 *
 * @author Brian Sandoval - 262741
 */
public class ResumenBoletosEventoAdapter {

    /**
     * Convierte una entidad de persistencia a DTO.
     *
     * @param resumen Entidad a convertir.
     *
     * @return DTO equivalente o {@code null} si el parámetro es nulo.
     */
    public static ResumenBoletosEventoDTO entidadADTO(ResumenBoletosEvento resumen) {

        if (resumen == null) {
            return null;
        }

        return new ResumenBoletosEventoDTO(resumen.vendidos(), resumen.asistidos(), resumen.pendientes());
    }

    /**
     * Convierte un DTO a entidad de persistencia.
     *
     * @param dto DTO a convertir.
     *
     * @return Entidad equivalente o {@code null} si el parámetro es nulo.
     */
    public static ResumenBoletosEvento dtoAEntidad(ResumenBoletosEventoDTO dto) {

        if (dto == null) {
            return null;
        }

        return new ResumenBoletosEvento(dto.vendidos(), dto.asistidos(), dto.pendientes());
    }

}
