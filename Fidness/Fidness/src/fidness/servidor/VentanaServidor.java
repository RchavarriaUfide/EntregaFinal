package fidness.servidor;
//Imports
import fidness.servicio.ClienteRed;
import java.awt.BorderLayout;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

//Aplicacion del Servidor
public class VentanaServidor extends JFrame {

    private final JTextArea areaLog = new JTextArea();
    private ServerSocket serverSocket;

    public VentanaServidor() {
        setTitle("Servidor Fidness");
        setSize(650, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        areaLog.setEditable(false);
        add(new JLabel("  Servidor escuchando en el puerto " + ClienteRed.PUERTO), BorderLayout.NORTH);
        add(new JScrollPane(areaLog), BorderLayout.CENTER);
    }

    //Abre el ServerSocket y queda en escucha constante en un hilo aparte
    public void iniciar() {
        Thread hiloEscucha = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(ClienteRed.PUERTO);
                log("Servidor iniciado. Esperando clientes...");
                log(BaseDatos.probarConexion());
                while (true) {
                    Socket cliente = serverSocket.accept();          //Espera una conexion
                    new ManejadorCliente(cliente, this).start();     //Un hilo por cliente
                }
            } catch (IOException e) {
                log("Servidor detenido: " + e.getMessage());
            }
        });
        hiloEscucha.setDaemon(true);
        hiloEscucha.start();
    }

    public void log(String mensaje) {
        SwingUtilities.invokeLater(() -> areaLog.append(mensaje + "\n"));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaServidor v = new VentanaServidor();
            v.setVisible(true);
            v.iniciar();
        });
    }
}
