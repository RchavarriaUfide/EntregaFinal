package fidness.vista;
//Imports
import fidness.modelo.Rutina;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

//Historia 7: ver los ejercicios de una rutina e Historia 8: Exportar la rutina.
public class DetalleRutinaDialog extends JDialog {

    private Rutina rutina;

    public DetalleRutinaDialog(JDialog padre, Rutina rutina) {
        super(padre, "Detalles de la rutina", true);
        this.rutina = rutina;

        setSize(420, 480);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        JTextArea txtDetalles = new JTextArea(rutina.mostrarDetalles());
        txtDetalles.setEditable(false);
        txtDetalles.setLineWrap(true);
        txtDetalles.setWrapStyleWord(true);
        txtDetalles.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnExportar = new JButton("Exportar");
        btnExportar.addActionListener(e -> exportar());
        JButton btnRegresar = new JButton("← Regresar");
        btnRegresar.addActionListener(e -> dispose());

        JPanel botones = new JPanel(new GridLayout(1, 2));
        botones.add(btnExportar);
        botones.add(btnRegresar);

        add(new JLabel("DETALLES DE LA RUTINA", SwingConstants.CENTER), BorderLayout.NORTH);
        add(new JScrollPane(txtDetalles), BorderLayout.CENTER);
        add(botones, BorderLayout.SOUTH);
    }

    private void exportar() {
        //El archivo se guarda en la carpeta donde corre el programa (la del proyecto en NetBeans)
        String nombreArchivo = "rutina_" + rutina.getNombre().replaceAll("[^a-zA-Z0-9]", "_") + ".txt";
        File archivo = new File(nombreArchivo);

        try {
            rutina.exportarRutina(archivo.getAbsolutePath());
            JOptionPane.showMessageDialog(this, "Rutina exportada correctamente en:\n" + archivo.getAbsolutePath());

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo exportar la rutina: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
