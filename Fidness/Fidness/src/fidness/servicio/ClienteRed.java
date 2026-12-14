package fidness.servicio;
//Imports
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

//Utilidad del cliente, se conecta al servidor por socket y manda las peticiones
public class ClienteRed {

    public static final String HOST = "localhost";
    public static final int PUERTO = 21127;

    public static String enviar(String peticion) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(HOST, PUERTO), 3000); //3 s de espera maxima para conectar
            socket.setSoTimeout(5000);                                  //5 s de espera maxima para la respuesta
            PrintWriter salida = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), "UTF-8"), true);
            BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream(), "UTF-8"));
            salida.println(peticion);
            String respuesta = entrada.readLine();
            if (respuesta == null) {
                throw new IOException("El servidor cerró la conexión sin responder.");
            }
            return respuesta;
        } catch (IOException e) {
            throw new IOException("No se pudo comunicar con el servidor (¿está corriendo VentanaServidor?): " + e.getMessage());
        }
    }

    //Si el servidor respondio ERROR;mensaje, lanza una excepcion con ese mensaje
    public static void verificar(String respuesta) throws IOException {
        if (respuesta.startsWith("ERROR;")) {
            throw new IOException(respuesta.substring(6));
        }
    }

    //Quita los caracteres que usa el protocolo (; y ~) para que un texto no rompa el mensaje
    //El salto de linea se manda como ¬ para que el mensaje quede en una sola linea
    public static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("~", "-").replace("\r", "").replace("\n", "¬");
    }

    //Vuelve a poner los saltos de linea en un texto que se recibio del servidor
    public static String restaurar(String texto) {
        return texto.replace("¬", "\n");
    }
}
