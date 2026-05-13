package InicioSesionEmpleado;

import dtos.EmpleadoDTO;
import excepciones.EmpleadoException;
import excepciones.NegocioException;

/**
 *
 * @author Brian Sandoval - 262741
 */
public class FachadaInicioSesionEmpleado implements IInicioSesionEmpleado {

    private final ControlInicioSesionEmpleado control = ControlInicioSesionEmpleado.getInstance();

    @Override
    public EmpleadoDTO obtenerEmpleado(EmpleadoDTO empleado) throws EmpleadoException {
        try {
            return control.obtenerEmpleado(empleado);
        } catch (NegocioException ex) {
            throw new EmpleadoException(ex.getMessage());
        }
    }

}
