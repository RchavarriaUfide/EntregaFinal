package fidness.servicio;
//Imports
import fidness.excepciones.CampoVacioException;
import fidness.excepciones.CredencialesInvalidasException;
import fidness.modelo.Usuario;
import java.io.IOException;

//Servicio para autenticar, ahora se le pregunta al servidor 
public class AutenticacionService {

//Pantalla para el inicio de sesion
    public Usuario iniciarSesion(String nombreUsuario, String contrasena)
            throws CampoVacioException, CredencialesInvalidasException, IOException {

        if (nombreUsuario.isEmpty() || contrasena.isEmpty()) {
            throw new CampoVacioException("Debe ingresar usuario y contraseña.");
        }

        String respuesta = ClienteRed.enviar("LOGIN;" + ClienteRed.limpiar(nombreUsuario) + ";" + ClienteRed.limpiar(contrasena));

        if (respuesta.startsWith("OK;")) {//El servidor responde OK
            int id = Integer.parseInt(respuesta.substring(3));
            return new Usuario(id, nombreUsuario, contrasena);
        }
///Si el usuario no es correcto
        if (respuesta.equals("DENEGADO")) {
            throw new CredencialesInvalidasException("Usuario o contraseña incorrectos.");
        }

        ClienteRed.verificar(respuesta);//Si fue un ERROR del servidor lanza la excepcion
        throw new IOException("Respuesta inesperada del servidor.");
    }
}
