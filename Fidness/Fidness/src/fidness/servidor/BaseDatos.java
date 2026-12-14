package fidness.servidor;
//Imports
import fidness.servicio.ClienteRed;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

//Acceso a la base de datos MySQL (solo lo usa el servidor). Cada peticion abre su propia conexion, asi los hilos no se estorban
public class BaseDatos {

    //Ajustar usuario y contraseña de MySQL segun la instalacion local
    private static final String URL = "jdbc:mysql://localhost:3306/fidness?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USUARIO = "root";
    private static final String CLAVE = "root";

    private static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    //Se usa al iniciar el servidor para avisar en el log si la base de datos esta disponible
    public static String probarConexion() {
        try (Connection c = conectar()) {
            return "Conectado a MySQL correctamente.";
        } catch (SQLException e) {
            return "No se pudo conectar a MySQL: " + e.getMessage();
        }
    }

    public static boolean tipoValido(String tipo) {
        return tipo.equals("Todos") || tipo.equals("Pierna") || tipo.equals("Espalda") || tipo.equals("Brazo");
    }

    //Historia 1: devuelve el id del usuario, o -1 si el usuario o la contraseña no son correctos
    public static int login(String nombre, String clave) throws SQLException {
        String sql = "SELECT id FROM usuario WHERE BINARY nombre_usuario = ? AND BINARY contrasena = ?";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, clave);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    //Historia 3 y 4: devuelve el tipo elegido cuyo nombre contenga el texto
    public static String listarEjercicios(String tipo, String texto) throws SQLException {
        String sql = "SELECT id, nombre, tipo, instrucciones, url_video FROM ejercicio WHERE nombre LIKE ?";
        if (!tipo.equals("Todos")) {
            sql += " AND tipo = ?";
        }
        sql += " ORDER BY id";

        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            if (!tipo.equals("Todos")) {
                ps.setString(2, tipo);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return armarRespuestaEjercicios(rs);
            }
        }
    }

    //Historia 2: guarda un ejercicio nuevo
    public static void agregarEjercicio(String nombre, String tipo, String instrucciones, String url) throws SQLException {
        String sql = "INSERT INTO ejercicio (nombre, tipo, instrucciones, url_video) VALUES (?, ?, ?, ?)";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, tipo);
            ps.setString(3, instrucciones);
            ps.setString(4, url);
            ps.executeUpdate();
        }
    }

    //Historia 6: guarda la rutina del usuario y sus ejercicios
    public static void guardarRutina(int idUsuario, String nombre, String[] idsEjercicios) throws SQLException {
        try (Connection c = conectar()) {
            c.setAutoCommit(false);//Para que se guarde todo junto o no se guarde nada

            int idRutina;
            String sqlRutina = "INSERT INTO rutina (nombre, id_usuario) VALUES (?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sqlRutina, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, nombre);
                ps.setInt(2, idUsuario);
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    rs.next();
                    idRutina = rs.getInt(1);
                }
            }

            //Cada ejercicio de la rutina va a la tabla intermedia
            String sqlEjercicio = "INSERT INTO rutina_ejercicio (id_rutina, id_ejercicio) VALUES (?, ?)";
            try (PreparedStatement ps = c.prepareStatement(sqlEjercicio)) {
                for (String id : idsEjercicios) {
                    ps.setInt(1, idRutina);
                    ps.setInt(2, Integer.parseInt(id));
                    ps.executeUpdate();
                }
            }
            c.commit();
        }
    }

    //Historia 7: devuelve las rutinas de ese usuario
    public static String listarRutinas(int idUsuario) throws SQLException {
        String sql = "SELECT id, nombre FROM rutina WHERE id_usuario = ? ORDER BY id";
        StringBuilder sb = new StringBuilder("OK");
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sb.append("~").append(rs.getInt(1)).append(";").append(ClienteRed.limpiar(rs.getString(2)));
                }
            }
        }
        return sb.toString();
    }

    //Historia 7: devuelve los ejercicios de una rutina, con el mismo formato que listarEjercicios
    public static String listarEjerciciosDeRutina(int idRutina) throws SQLException {
        String sql = "SELECT e.id, e.nombre, e.tipo, e.instrucciones, e.url_video FROM ejercicio e "
                + "JOIN rutina_ejercicio re ON e.id = re.id_ejercicio WHERE re.id_rutina = ? ORDER BY e.id";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idRutina);
            try (ResultSet rs = ps.executeQuery()) {
                return armarRespuestaEjercicios(rs);
            }
        }
    }

    //Convierte los ejercicios del ResultSet en texto
    private static String armarRespuestaEjercicios(ResultSet rs) throws SQLException {
        StringBuilder sb = new StringBuilder("OK");
        while (rs.next()) {
            sb.append("~").append(rs.getInt(1));
            for (int i = 2; i <= 5; i++) {
                sb.append(";").append(ClienteRed.limpiar(rs.getString(i)));
            }
        }
        return sb.toString();
    }
}
