package fidness.vista;
//Imports
import fidness.modelo.Ejercicio;
import fidness.modelo.Usuario;
import fidness.servicio.AutenticacionService;
import fidness.servicio.CatalogoEjercicios;
import fidness.servicio.RutinaService;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

// Historia 3: Filtrar catálogo por tipo, Historia 4: Buscar por nombre e Historia 9: Cerrar sesión.
//Frame para el catalogo
public class CatalogoFrame extends JFrame {

    private Usuario usuario;
    private AutenticacionService auth;
    private CatalogoEjercicios catalogo;
    private RutinaService rutinas;

    private JComboBox<String> cmbTipo;
    private JTextField txtBuscar = new JTextField(12);
    private JPanel panelLista = new JPanel(new GridLayout(0, 2, 10, 10));

    public CatalogoFrame(Usuario usuario, AutenticacionService auth, CatalogoEjercicios catalogo, RutinaService rutinas) {
        this.usuario = usuario;
        this.auth = auth;
        this.catalogo = catalogo;
        this.rutinas = rutinas;

        setTitle("Fidness - Catálogo de ejercicios (" + usuario.getNombreUsuario() + ")");
        setSize(560, 640);
        setDefaultCloseOperation(EXIT_ON_CLOSE);//Exit on close, sin esto se me cerraba el software cuando cerraba sub ventanas
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        //Filtro por tipo y busqueda por nombre
        cmbTipo = new JComboBox<>(catalogo.getTipos());
        JButton btnBuscar = new JButton("Buscar");
        JPanel panelFiltro = new JPanel(new FlowLayout());
        panelFiltro.add(new JLabel("Filtros - Tipo:"));
        panelFiltro.add(cmbTipo);
        panelFiltro.add(new JLabel("Nombre:"));
        panelFiltro.add(txtBuscar);
        panelFiltro.add(btnBuscar);
        add(panelFiltro, BorderLayout.NORTH);

        //Lista de ejercicios
        panelLista.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelLista, BorderLayout.NORTH);
        add(new JScrollPane(contenedor), BorderLayout.CENTER);

        //Barra de botones del prototipo
        add(crearBarraInferior(), BorderLayout.SOUTH);

        cmbTipo.addActionListener(e -> cargarEjercicios());
        btnBuscar.addActionListener(e -> cargarEjercicios());
        txtBuscar.addActionListener(e -> cargarEjercicios());//Tambien busca al presionar Enter
        cargarEjercicios();
    }

    private void cargarEjercicios() {
        String tipo = (String) cmbTipo.getSelectedItem();
        String texto = txtBuscar.getText().trim();

        panelLista.removeAll();

        try {
            //Se le piden los ejercicios al servidor
            List<Ejercicio> lista = catalogo.buscar(tipo, texto);

            if (lista.isEmpty()) {
                if (texto.isEmpty()) {//Si no se escribio nada es por el filtro del tipo, si no es por la busqueda
                    panelLista.add(new JLabel("No hay ejercicios disponibles"));
                } else {
                    panelLista.add(new JLabel("Sin resultados"));
                }
            }

            for (Ejercicio ej : lista) {
                JButton btn = new JButton("<html><center>" + ej.getNombre()
                        + "<br>(" + ej.getTipo() + ")</center></html>");
                btn.setPreferredSize(new Dimension(180, 80));
                btn.addActionListener(e -> new DetalleEjercicioDialog(this, ej).setVisible(true));
                panelLista.add(btn);
            }

        } catch (IOException ex) {//Si no hay conexion con el servidor
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error de red", JOptionPane.ERROR_MESSAGE);
        }

        panelLista.revalidate();
        panelLista.repaint();
    }

    private JPanel crearBarraInferior() {
        JPanel barra = new JPanel(new GridLayout(1, 4));

        JButton btnRutinas = new JButton("Mis rutinas");
        JButton btnCrear = new JButton("Crear rutina");
        JButton btnRegistrar = new JButton("Registrar Ejercicio");
        JButton btnSalir = new JButton("Salir");

        //Cada boton abre su ventana
        btnRutinas.addActionListener(e -> new MisRutinasDialog(this, usuario, rutinas).setVisible(true));
        btnCrear.addActionListener(e -> new CrearRutinaDialog(this, usuario, catalogo, rutinas).setVisible(true));
        btnRegistrar.addActionListener(e -> {
            new RegistrarEjercicioDialog(this, catalogo).setVisible(true);
            cargarEjercicios();//Para que el ejercicio nuevo aparezca de inmediato
        });
        btnSalir.addActionListener(e -> cerrarSesion());

        barra.add(btnRutinas);
        barra.add(btnCrear);
        barra.add(btnRegistrar);
        barra.add(btnSalir);
        return barra;
    }
    //Historia 9.
    private void cerrarSesion() {
        new LoginFrame(auth, catalogo, rutinas).setVisible(true);
        dispose();
    }
}
