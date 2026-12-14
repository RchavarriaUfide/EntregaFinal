package fidness;
//Imports
import fidness.servicio.AutenticacionService;
import fidness.servicio.CatalogoEjercicios;
import fidness.servicio.RutinaService;
import fidness.vista.LoginFrame;
import javax.swing.SwingUtilities;

//Clase Main. Primero se debe ejecutar VentanaServidor
public class Main {

    public static void main(String[] args) {
        AutenticacionService auth = new AutenticacionService(); //Objeto de autenticacion
        CatalogoEjercicios catalogo = new CatalogoEjercicios();//Objeto de catalogo
        RutinaService rutinas = new RutinaService();//Objeto de rutinas

        SwingUtilities.invokeLater(() -> new LoginFrame(auth, catalogo, rutinas).setVisible(true));//GUI
    }
}
