package fidness.modelo;
//Imports
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

//Clase de rutina, tiene una lista de ejercicios
public class Rutina {

    private int id;//Id de la rutina en la base de datos
    private String nombre;
    private List<Ejercicio> ejercicios = new ArrayList<>();//Coleccion de ejercicios de la rutina

    public Rutina(int id, String nombre) {
        this.id = id;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public List<Ejercicio> getEjercicios() {
        return ejercicios;
    }

    //Agrega el ejercicio, devuelve false si ya estaba en la rutina
    public boolean agregarEjercicio(Ejercicio nuevo) {
        for (Ejercicio e : ejercicios) {
            if (e.getId() == nuevo.getId()) {
                return false;
            }
        }
        ejercicios.add(nuevo);
        return true;
    }

    //Quita el ejercicio de la rutina antes de guardarla
    public void eliminarEjercicio(Ejercicio quitar) {
        ejercicios.removeIf(e -> e.getId() == quitar.getId());
    }

    //Texto con el nombre de la rutina y los datos de cada ejercicio 
    public String mostrarDetalles() {
        String texto = "Rutina: " + nombre + "\n\n";
        for (Ejercicio e : ejercicios) {
            texto += "Ejercicio: " + e.getNombre() + "\n"
                    + "Tipo: " + e.getTipo() + "\n"
                    + "Instrucciones:\n" + e.getInstrucciones() + "\n\n";
        }
        return texto;
    }

    //Historia 8: guarda la rutina en un archivo de texto
    public void exportarRutina(String ruta) throws IOException {
        try (FileWriter archivo = new FileWriter(ruta, StandardCharsets.UTF_8)) {
            archivo.write(mostrarDetalles());
        }
    }

    //Para que se vea el nombre en las listas
    @Override
    public String toString() {
        return nombre;
    }
}
