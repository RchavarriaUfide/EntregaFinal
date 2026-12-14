package fidness.modelo;
//Clase de usuario
public class Usuario {

    private int id;//Id del usuario en la base de datos
    private String nombreUsuario;
    private String contrasena;

    public Usuario(int id, String nombreUsuario, String contrasena) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
    }

    public int getId() {
        return id;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public boolean validarContrasena(String intento) {//Validar contraseña 
        return contrasena.equals(intento);
    }
}
