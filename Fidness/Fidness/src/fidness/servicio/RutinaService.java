package fidness.servicio;
//Imports
import fidness.excepciones.CampoVacioException;
import fidness.modelo.Ejercicio;
import fidness.modelo.Rutina;
import fidness.modelo.Usuario;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

//Servicio de rutinas, las rutinas se guardan y consultan a traves del servidor
public class RutinaService {

    //Historia 6: manda la rutina al servidor para que la guarde
    public void guardarRutina(Rutina rutina, Usuario usuario) throws CampoVacioException, IOException {
        if (rutina.getNombre().isEmpty()) {
            throw new CampoVacioException("La rutina debe tener un nombre.");
        }
        if (rutina.getEjercicios().isEmpty()) {
            throw new CampoVacioException("La rutina debe tener al menos un ejercicio.");
        }

        //Los ids de los ejercicios van separados por coma: 1,4,7
        String ids = "";
        for (Ejercicio e : rutina.getEjercicios()) {
            if (!ids.isEmpty()) {
                ids += ",";
            }
            ids += e.getId();
        }

        String respuesta = ClienteRed.enviar("GUARDAR_RUTINA;" + usuario.getId() + ";"
                + ClienteRed.limpiar(rutina.getNombre()) + ";" + ids);
        ClienteRed.verificar(respuesta);
    }

    //Historia 7: pide al servidor solo las rutinas del usuario, cada una con sus ejercicios
    public List<Rutina> listarPorUsuario(Usuario usuario) throws IOException {
        List<Rutina> rutinas = new ArrayList<>();

        String respuesta = ClienteRed.enviar("LISTAR_RUTINAS;" + usuario.getId());
        ClienteRed.verificar(respuesta);

        String[] registros = respuesta.split("~");
        for (int i = 1; i < registros.length; i++) {//El primero es el OK
            String[] c = registros[i].split(";", -1);
            Rutina rutina = new Rutina(Integer.parseInt(c[0]), c[1]);

            //Se piden los ejercicios de cada rutina
            String respuestaEjercicios = ClienteRed.enviar("LISTAR_EJERCICIOS_RUTINA;" + rutina.getId());
            ClienteRed.verificar(respuestaEjercicios);
            for (Ejercicio e : CatalogoEjercicios.convertirEjercicios(respuestaEjercicios)) {
                rutina.agregarEjercicio(e);
            }
            rutinas.add(rutina);
        }
        return rutinas;
    }
}
