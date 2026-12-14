package fidness.servidor;
//Imports
import fidness.servicio.ClienteRed;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;

//Hilo que atiende a un cliente conectado. El servidor crea uno por cada conexion
public class ManejadorCliente extends Thread {

    private final Socket socket;
    private final VentanaServidor servidor;

    public ManejadorCliente(Socket socket, VentanaServidor servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {
        String origen = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
        servidor.log("Cliente conectado: " + origen);
        try (Socket s = socket;
                BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
                PrintWriter salida = new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), true)) {

            String linea;
            while ((linea = entrada.readLine()) != null) {
                //No se muestra la contraseña en el log
                servidor.log("[" + origen + "] Petición: " + (linea.startsWith("LOGIN") ? "LOGIN;..." : linea));
                String respuesta = procesar(linea);
                salida.println(respuesta);
                servidor.log("[" + origen + "] Respuesta: " + respuesta);
            }
        } catch (IOException e) {
            servidor.log("[" + origen + "] Error de conexión: " + e.getMessage());
        }
        servidor.log("Cliente desconectado: " + origen);
    }

    private String procesar(String linea) {
        String[] p = linea.split(";", -1);
        String comando = p[0];

        try {
            switch (comando) {
                case "LOGIN":
                    if (p.length != 3) {
                        return "ERROR;Petición incompleta.";
                    }
                    int id = BaseDatos.login(p[1], p[2]);
                    return id == -1 ? "DENEGADO" : "OK;" + id;

                case "LISTAR":
                    if (p.length != 3 || !BaseDatos.tipoValido(p[1])) {
                        return "ERROR;Petición inválida.";
                    }
                    return BaseDatos.listarEjercicios(p[1], p[2]);

                case "AGREGAR":
                    if (p.length != 5 || !BaseDatos.tipoValido(p[2]) || p[2].equals("Todos")) {
                        return "ERROR;Petición inválida.";
                    }
                    if (p[1].trim().isEmpty() || p[3].trim().isEmpty()) {
                        return "ERROR;El nombre y las instrucciones son obligatorios.";
                    }
                    BaseDatos.agregarEjercicio(p[1], p[2], ClienteRed.restaurar(p[3]), p[4]);
                    return "OK";

                case "GUARDAR_RUTINA":
                    if (p.length != 4 || p[2].trim().isEmpty() || p[3].isEmpty()) {
                        return "ERROR;La rutina necesita un nombre y al menos un ejercicio.";
                    }
                    BaseDatos.guardarRutina(Integer.parseInt(p[1]), p[2], p[3].split(","));
                    return "OK";

                case "LISTAR_RUTINAS":
                    if (p.length != 2) {
                        return "ERROR;Petición incompleta.";
                    }
                    return BaseDatos.listarRutinas(Integer.parseInt(p[1]));

                case "LISTAR_EJERCICIOS_RUTINA":
                    if (p.length != 2) {
                        return "ERROR;Petición incompleta.";
                    }
                    return BaseDatos.listarEjerciciosDeRutina(Integer.parseInt(p[1]));

                default:
                    return "ERROR;Comando desconocido.";
            }
        } catch (NumberFormatException e) {
            return "ERROR;Datos numéricos inválidos.";
        } catch (SQLException e) {
            return "ERROR;Error de base de datos: " + ClienteRed.limpiar(e.getMessage());
        }
    }
}
