package fidness.vista;
//Imports
import fidness.modelo.Rutina;
import fidness.modelo.Usuario;
import fidness.servicio.RutinaService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

//Historia 7: Ver mis rutinas guardadas.
public class MisRutinasDialog extends JDialog {

    public MisRutinasDialog(JFrame padre, Usuario usuario, RutinaService rutinas) {
        super(padre, "Mis rutinas", true);
        setSize(420, 480);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        JPanel panelLista = new JPanel(new GridLayout(0, 1, 10, 10));
        panelLista.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        try {
            //Solo salen las rutinas del usuario que inicio sesion
            List<Rutina> lista = rutinas.listarPorUsuario(usuario);

            if (lista.isEmpty()) {
                panelLista.add(new JLabel("Todavía no tiene rutinas guardadas"));
            }

            for (Rutina r : lista) {
                JButton btn = new JButton("<html><center>" + r.getNombre()
                        + "<br>(" + r.getEjercicios().size() + " ejercicios)</center></html>");
                btn.setPreferredSize(new Dimension(300, 60));
                btn.addActionListener(e -> new DetalleRutinaDialog(this, r).setVisible(true));
                panelLista.add(btn);
            }

        } catch (IOException ex) {//Si no hay conexion con el servidor
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
        }

        //Se mete en otro panel para que los botones no se estiren
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelLista, BorderLayout.NORTH);

        JButton btnRegresar = new JButton("← Regresar al catálogo");
        btnRegresar.addActionListener(e -> dispose());

        add(new JLabel("MIS RUTINAS", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(contenedor), BorderLayout.CENTER);
        add(btnRegresar, BorderLayout.SOUTH);
    }
}
