package fidness.vista;
//Imports
import fidness.excepciones.CampoVacioException;
import fidness.modelo.Ejercicio;
import fidness.modelo.Rutina;
import fidness.modelo.Usuario;
import fidness.servicio.CatalogoEjercicios;
import fidness.servicio.RutinaService;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

//Historia 6: Crear rutina.
public class CrearRutinaDialog extends JDialog {

    private Usuario usuario;
    private RutinaService rutinas;
    private Rutina rutina = new Rutina(0, "");//La rutina que se va armando

    private JTextField txtNombre = new JTextField();
    private DefaultListModel<Ejercicio> modeloDisponibles = new DefaultListModel<>();
    private DefaultListModel<Ejercicio> modeloRutina = new DefaultListModel<>();
    private JList<Ejercicio> listaDisponibles = new JList<>(modeloDisponibles);
    private JList<Ejercicio> listaRutina = new JList<>(modeloRutina);

    public CrearRutinaDialog(JFrame padre, Usuario usuario, CatalogoEjercicios catalogo, RutinaService rutinas) {
        super(padre, "Crear rutina", true);
        this.usuario = usuario;
        this.rutinas = rutinas;

        setSize(560, 460);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout(5, 5));

        //Nombre de la rutina
        JPanel panelNombre = new JPanel(new BorderLayout(5, 5));
        panelNombre.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        panelNombre.add(new JLabel("Nombre de la rutina:"), BorderLayout.WEST);
        panelNombre.add(txtNombre, BorderLayout.CENTER);

        //Lista de la izquierda, todos los ejercicios del catalogo
        JButton btnAgregar = new JButton("Agregar →");
        btnAgregar.addActionListener(e -> agregarEjercicio());
        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.add(new JLabel("Ejercicios disponibles"), BorderLayout.NORTH);
        panelIzq.add(new JScrollPane(listaDisponibles), BorderLayout.CENTER);
        panelIzq.add(btnAgregar, BorderLayout.SOUTH);

        //Lista de la derecha, los ejercicios elegidos
        JButton btnQuitar = new JButton("← Quitar");
        btnQuitar.addActionListener(e -> quitarEjercicio());
        JPanel panelDer = new JPanel(new BorderLayout());
        panelDer.add(new JLabel("Ejercicios de mi rutina"), BorderLayout.NORTH);
        panelDer.add(new JScrollPane(listaRutina), BorderLayout.CENTER);
        panelDer.add(btnQuitar, BorderLayout.SOUTH);

        JPanel panelListas = new JPanel(new GridLayout(1, 2, 10, 0));
        panelListas.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        panelListas.add(panelIzq);
        panelListas.add(panelDer);

        JButton btnGuardar = new JButton("Guardar rutina");
        btnGuardar.addActionListener(e -> guardar());

        add(panelNombre, BorderLayout.NORTH);
        add(panelListas, BorderLayout.CENTER);
        add(btnGuardar, BorderLayout.SOUTH);

        cargarDisponibles(catalogo);
    }

    private void cargarDisponibles(CatalogoEjercicios catalogo) {
        try {
            for (Ejercicio e : catalogo.listarTodos()) {
                modeloDisponibles.addElement(e);
            }
        } catch (IOException ex) {//Si no hay conexion con el servidor
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarEjercicio() {
        Ejercicio elegido = listaDisponibles.getSelectedValue();
        if (elegido == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un ejercicio de la lista.");
            return;
        }
        if (!rutina.agregarEjercicio(elegido)) {
            JOptionPane.showMessageDialog(this, "Ese ejercicio ya está en la rutina.");
            return;
        }
        actualizarListaRutina();
    }

    //Puedo quitar un ejercicio antes de guardar la rutina
    private void quitarEjercicio() {
        Ejercicio elegido = listaRutina.getSelectedValue();
        if (elegido == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un ejercicio de su rutina.");
            return;
        }
        rutina.eliminarEjercicio(elegido);
        actualizarListaRutina();
    }

    //Vuelve a llenar la lista de la derecha con los ejercicios de la rutina
    private void actualizarListaRutina() {
        modeloRutina.clear();
        for (Ejercicio e : rutina.getEjercicios()) {
            modeloRutina.addElement(e);
        }
    }

    private void guardar() {
        rutina.setNombre(txtNombre.getText().trim());

        try {
            rutinas.guardarRutina(rutina, usuario);

            JOptionPane.showMessageDialog(this, "Rutina guardada.");
            dispose();

        } catch (CampoVacioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {//Si no hay conexion con el servidor
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
        }
    }
}
