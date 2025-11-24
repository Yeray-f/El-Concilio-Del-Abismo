import java.util.ArrayList;

/**
 * Clase Mago
 * Representa a un mago jugable, con estadísticas y habilidades base.
 * 
 * También guarda un registro estático de todos los magos disponibles.
 */
public class Mago {

    private String nombre;
    private String arquetipo;
    private int hp;
    private int mana;
    private int ataque;
    private int defensa;
    private String elemento;

    // Lista que almacena todos los magos del juego.
    public static ArrayList<Mago> magos = new ArrayList<>();

    public Mago(String nombre, String arquetipo, int hp, int mana, int ataque, int defensa, String elemento) {
        this.nombre = nombre;
        this.arquetipo = arquetipo;
        this.hp = hp;
        this.mana = mana;
        this.ataque = ataque;
        this.defensa = defensa;
        this.elemento = elemento;
    }

    // Getters y setters estándar
    public String getNombre() { return nombre; }
    public String getArquetipo() { return arquetipo; }
    public int getHp() { return hp; }
    public int getMana() { return mana; }
    public int getAtaque() { return ataque; }
    public int getDefensa() { return defensa; }
    public String getElemento() { return elemento; }

    public void setElemento(String elemento) { this.elemento = elemento; }
    public void setHp(int hp) { this.hp = Math.max(hp, 0); }
    public void setMana(int mana) { this.mana = Math.max(mana, 0); }

    public static void guardarMagos(Mago mago) {
        magos.add(mago);
    }

    @Override
    public String toString() {
        return " [nombre=" + nombre + ", arquetipo=" + arquetipo + 
               ", hp=" + hp + ", mana=" + mana + 
               ", ataque=" + ataque + ", defensa=" + defensa + "]";
    }
}
