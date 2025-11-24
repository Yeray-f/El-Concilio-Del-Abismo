/*
 * CONCILIO DEL ABISMO — Juego de Duelo Mágico
 *  
 *  Esta clase únicamente inicia el juego. 
 *  También despliega el lore antes de crear la batalla.
 */

public class App {

    public static void main(String[] args) {

        mostrarLore();

        Batalla batalla = new Batalla();
        batalla.iniciarBatalla();
    }

    /**
     * Lore del juego. Se muestra al inicio una sola vez.
     */
    public static void mostrarLore() {
        System.out.println("══════════════════════════════════════════════");
        System.out.println("        BIENVENIDO AL CONCILIO DEL ABISMO");
        System.out.println("══════════════════════════════════════════════");

        System.out.println("En un mundo consumido por sombras, nueve magos custodian un artefacto capaz de");
        System.out.println("reescribir la realidad misma. Cada uno tiene un propósito distinto:\n");

        System.out.println("Merlin, el Sabio - busca cambiar su pasado.");
        System.out.println("Gandalf, el Gris - escucha secretos en el viento.");
        System.out.println("Morgana, la Oscura - domina la mente y el miedo.");
        System.out.println("Ignis, el Piromante - prueba la lealtad con fuego.");
        System.out.println("Sylas, el Ilusionista - distorsiona la percepción.");
        System.out.println("Frost, el Helomante - congela emociones antes que cuerpos.");
        System.out.println("Kael, el Guerrero Arcano - cuerpo de hierro, voluntad de piedra.");
        System.out.println("Elara, la Sacerdotisa - su serenidad oculta un misterio.");
        System.out.println("Zogar, el Caótico - vive para destruir toda lógica.");
        System.out.println("Tim, el Aprendiz - silencioso, siempre observando.");

        System.out.println("Cada decisión puede torcer tu destino: atacar, meditar, resistir...");
        System.out.println("pero solo un mago logrará tocar el artefacto definitivo.");

        System.out.println("══════════════════════════════════════════════════");
        System.out.println("         Elige con sabiduría, joven conjurador.");
        System.out.println("══════════════════════════════════════════════════");
    }
}
