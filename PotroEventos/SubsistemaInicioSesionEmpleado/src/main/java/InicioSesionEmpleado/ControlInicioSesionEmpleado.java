package InicioSesionEmpleado;

import dtos.EmpleadoDTO;
import excepciones.NegocioException;
import interfaces.IEmpleadoBO;
import java.util.logging.Logger;
import objetosNegocio.EmpleadoBO;

/**
 * Control encargado de gestionar el inicio de sesión de empleados.
 *
 * <p>
 * Esta clase coordina la validación de datos y la autenticación de empleados
 * dentro del sistema.
 * </p>
 *
 * <p>
 * Implementa el patrón Singleton para garantizar una única instancia durante la
 * ejecución de la aplicación.
 * </p>
 *
 * @author Brian Sandoval - 262741
 */
public class ControlInicioSesionEmpleado {

    /**
     * Instancia única del control.
     */
    private static ControlInicioSesionEmpleado instancia;

    /**
     * Logger del sistema.
     */
    private static final Logger LOG = Logger.getLogger(ControlInicioSesionEmpleado.class.getName());

    /**
     * Objeto de negocio de empleados.
     */
    private final IEmpleadoBO empleadoBO = EmpleadoBO.getInstance();

    /**
     * Constructor privado.
     */
    private ControlInicioSesionEmpleado() {

    }

    /**
     * Obtiene la instancia única del control.
     *
     * @return Instancia de {@link ControlInicioSesionEmpleado}.
     */
    public static ControlInicioSesionEmpleado getInstance() {

        if (instancia == null) {
            instancia = new ControlInicioSesionEmpleado();
        }

        return instancia;
    }

    /**
     * Obtiene un empleado utilizando sus credenciales.
     *
     * <p>
     * Antes de realizar la consulta, el método valida y formatea la información
     * del empleado.
     * </p>
     *
     * @param empleadoDTO Datos del empleado.
     *
     * @return Empleado autenticado.
     *
     * @throws NegocioException Se lanza cuando:
     * <ul>
     * <li>Los datos son inválidos.</li>
     * <li>El empleado no existe.</li>
     * <li>Ocurre un error durante la operación.</li>
     * </ul>
     */
    protected EmpleadoDTO obtenerEmpleado(EmpleadoDTO empleadoDTO) throws NegocioException {

        EmpleadoDTO empleado;

        if (!validarEmpleado(empleadoDTO)) {
            throw new NegocioException("Los datos del empleado son inválidos.");
        }

        empleado = empleadoBO.obtenerEmpleado(empleadoDTO);

        return empleado;
    }

    /**
     * Valida y formatea la información del empleado.
     *
     * <p>
     * Este método realiza las siguientes validaciones:
     * </p>
     *
     * <ul>
     * <li>Verifica que el empleado no sea nulo.</li>
     * <li>Valida que el correo no esté vacío.</li>
     * <li>Valida que la contraseña no esté vacía.</li>
     * <li>Aplica trim al correo y contraseña.</li>
     * <li>Convierte el correo a minúsculas.</li>
     * </ul>
     *
     * @param empleadoDTO Empleado a validar.
     *
     * @return {@code true} si los datos son válidos, {@code false} en caso
     * contrario.
     */
    private boolean validarEmpleado(
            EmpleadoDTO empleadoDTO
    ) {

        if (empleadoDTO == null) {

            LOG.warning("El empleado recibido es nulo.");

            return false;
        }

        if (empleadoDTO.getCorreo() == null || empleadoDTO.getCorreo().isBlank()) {

            LOG.warning("El correo del empleado es inválido.");

            return false;
        }

        if (empleadoDTO.getContrasenia() == null || empleadoDTO.getContrasenia().isBlank()) {

            LOG.warning("La contraseña del empleado es inválida.");

            return false;
        }

        empleadoDTO.setCorreo(empleadoDTO.getCorreo().trim().toLowerCase());

        empleadoDTO.setContrasenia(empleadoDTO.getContrasenia().trim());

        return true;
    }

}
