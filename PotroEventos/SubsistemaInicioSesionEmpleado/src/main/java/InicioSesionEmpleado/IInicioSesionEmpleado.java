package InicioSesionEmpleado;

import dtos.EmpleadoDTO;

/**
 *
 * @author Brian Sandoval - 262741
 */
public interface IInicioSesionEmpleado {

    EmpleadoDTO obtenerEmpleado(EmpleadoDTO empleado) throws EmpleadoException;
}
