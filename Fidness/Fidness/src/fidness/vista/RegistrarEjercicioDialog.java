package fidness.vista;
//Imports
import fidness.excepciones.CampoVacioException;
import fidness.modelo.Ejercicio;
import fidness.servicio.CatalogoEjercicios;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

//Historia 2: Registrar ejercicio.
public class RegistrarEjercicioDialog extends JDialog {

    private CatalogoEjercicios catalogo;

    private JTextField txtNombre = new JTextField();
    private JComboBox<String> cmbTipo;
    private JTextField txtUrl = new JTextField();//Igual que en el detalle, en vez de subir un video se usa un URL
    private JTextArea txtInstrucciones = new JTextArea(6, 20);

    public RegistrarEjercicioDialog(JFrame padre, CatalogoEjercicios catalogo) {
        super(padre, "Registrar Ejercicio", true);
        this.catalogo = catalogo;

        setSize(420, 460);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());

        cmbTipo = new JComboBox<>(catalogo.getTiposEjercicio());

        //Campos de arriba
        JPanel panelCampos = new JPanel(new GridLayout(0, 1, 5, 5));
        panelCampos.add(new JLabel("Nombre"));
        panelCampos.add(txtNombre);
        panelCampos.add(new JLabel("Tipo"));
        panelCampos.add(cmbTipo);
        panelCampos.add(new JLabel("URL del video o imagen (opcional)"));
        panelCampos.add(txtUrl);

        //Instrucciones
        txtInstrucciones.setLineWrap(true);
        txtInstrucciones.setWrapStyleWord(true);
        JPanel panelInstrucciones = new JPanel(new BorderLayout());
        panelInstrucciones.add(new JLabel("Instrucciones"), BorderLayout.NORTH);
        panelInstrucciones.add(new JScrollPane(txtInstrucciones), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout(0, 5));
        centro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        centro.add(panelCampos, BorderLayout.NORTH);
        centro.add(panelInstrucciones, BorderLayout.CENTER);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.addActionListener(e -> guardar());

        add(new JLabel("Registrar Ejercicio", SwingConstants.CENTER), BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(btnGuardar, BorderLayout.SOUTH);
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String tipo = (String) cmbTipo.getSelectedItem();
        String instrucciones = txtInstrucciones.getText().trim();
        String url = txtUrl.getText().trim();

        if (url.isEmpty()) {//El video no es obligatorio
            url = "Sin video";
        }

        try {
            Ejercicio nuevo = CatalogoEjercicios.crearEjercicio(0, nombre, tipo, instrucciones, url);
            catalogo.registrarEjercicio(nuevo);

            JOptionPane.showMessageDialog(this, "Ejercicio guardado.");
            dispose();

        } catch (CampoVacioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Campos vacíos", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {//Si no hay conexion con el servidor
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
        }
    }
}
