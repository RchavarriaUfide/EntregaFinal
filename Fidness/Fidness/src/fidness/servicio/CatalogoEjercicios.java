package fidness.servicio;
//Imports
import fidness.excepciones.CampoVacioException;
import fidness.modelo.Ejercicio;
import fidness.modelo.EjercicioBrazo;
import fidness.modelo.EjercicioEspalda;
import fidness.modelo.EjercicioPierna;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//Servicio del catalogo, los ejercicios se piden al servidor
public class CatalogoEjercicios {

//Listar todos los ejercicios
    public List<Ejercicio> listarTodos() throws IOException {
        return buscar("Todos", "");
    }

    // Historia 3 y 4: devuelve los ejercicios del tipo indicado y que nombre contenga el texto.
    public List<Ejercicio> buscar(String tipo, String texto) throws IOException {
        String respuesta = ClienteRed.enviar("LISTAR;" + tipo + ";" + ClienteRed.limpiar(texto));
        ClienteRed.verificar(respuesta);
        return convertirEjercicios(respuesta);
    }

    //Historia 2: manda el ejercicio nuevo al servidor para que lo guarde
    public void registrarEjercicio(Ejercicio ejercicio) throws CampoVacioException, IOException {
        if (ejercicio.getNombre().isEmpty() || ejercicio.getInstrucciones().isEmpty()) {
            throw new CampoVacioException("El nombre y las instrucciones son obligatorios.");
        }

        String respuesta = ClienteRed.enviar("AGREGAR;" + ClienteRed.limpiar(ejercicio.getNombre()) + ";"
                + ejercicio.getTipo() + ";" + ClienteRed.limpiar(ejercicio.getInstrucciones()) + ";"
                + ClienteRed.limpiar(ejercicio.getUrlVideo()));
        ClienteRed.verificar(respuesta);
    }

    //Convierte el texto que manda el servidor en una lista de ejercicios
    public static List<Ejercicio> convertirEjercicios(String respuesta) {
        //Coleccion de ejercicios.
        List<Ejercicio> lista = new ArrayList<>();
        String[] registros = respuesta.split("~");
        for (int i = 1; i < registros.length; i++) {//El primero es el OK
            String[] c = registros[i].split(";", -1);
            lista.add(crearEjercicio(Integer.parseInt(c[0]), c[1], c[2], ClienteRed.restaurar(c[3]), c[4]));
        }
        return lista;
    }

    //Crea la subclase que corresponde segun el tipo (Pierna, Espalda o Brazo)
    public static Ejercicio crearEjercicio(int id, String nombre, String tipo, String instrucciones, String urlVideo) {
        if (tipo.equals("Pierna")) {
            return new EjercicioPierna(id, nombre, instrucciones, urlVideo);
        }
        if (tipo.equals("Espalda")) {
            return new EjercicioEspalda(id, nombre, instrucciones, urlVideo);
        }
        return new EjercicioBrazo(id, nombre, instrucciones, urlVideo);
    }

    //Tipos para el filtro del catalogo
    public String[] getTipos() {
        return new String[]{"Todos", "Pierna", "Espalda", "Brazo"};
    }

    //Tipos para registrar un ejercicio 
    public String[] getTiposEjercicio() {
        return new String[]{"Pierna", "Espalda", "Brazo"};
    }
}
