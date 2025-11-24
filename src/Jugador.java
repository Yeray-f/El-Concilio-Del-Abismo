/**
 * Clase Jugador
 * Básicamente un contenedor para el mago seleccionado.
 */
public class Jugador {

    public Mago mago;

    public Jugador(Mago mago) {
        this.mago = mago;
    }

    @Override
    public String toString() {
        return "Jugador [mago=" + mago + "]";
    }
}
