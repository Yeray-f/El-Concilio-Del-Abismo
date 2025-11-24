import java.util.InputMismatchException;
import java.util.ArrayList;
import java.util.Random;
import java.util.Scanner;

/**
 * Batalla.java
 *
 * Controla la lógica de la batalla entre dos jugadores/magos.
 * - Robustez total frente a entradas inválidas (no debe romperse).
 * - Batallas más largas y tácticas (HP/Maná aumentados, daño suavizado).
 * - Meditar revela PISTAS sobre el rival (lore integrado).
 *
 * REQUISITOS:
 * - Mago.java debe existir con getters y setters públicos (se asume el Mago.java provisto contigo).
 * - Jugador.java debe existir (simple contenedor).
 *
 * Nota: NO cerramos System.in (Scanner) para evitar problemas en algunos entornos.
 */
public class Batalla {

    private final Scanner scanner = new Scanner(System.in);
    private final Random random = new Random();

    public Jugador jugador1;
    public Jugador jugador2;

    // Estadísticas para finales secretos
    private int meditacionesJ1 = 0;
    private int meditacionesJ2 = 0;
    private int contraataquesJ1 = 0;
    private int contraataquesJ2 = 0;

    /**
     * Inicia la batalla:
     * - carga magos
     * - muestra breve introducción adaptada (ya aparece el Lore en App)
     * - selecciona magos y lanza el menú de batalla
     */
    public void iniciarBatalla() {
        cargarMagos();
        mostrarBienvenidaCorta();
        seleccionarMagos();
        mostrarMenuDeBatalla();
    }

    /**
     * Mensaje corto de bienvenida antes de selección (refuerza el mood).
     */
    private void mostrarBienvenidaCorta() {
        System.out.println("──────────────────────────────────────────────");
        System.out.println("      EL CONCILIO DEL ABISMO - BATALLA");
        System.out.println("──────────────────────────────────────────────");
        System.out.println("Recuerda: tus decisiones importan. Meditar puede revelar secretos...");
        System.out.println("Prepara tu mente y tu maná. Que comience el duelo.\n");
    }

    /**
     * Menú principal de batalla: controla turnos hasta que alguien gane o se salga.
     */
    public void mostrarMenuDeBatalla() {
        int opcion = 0;
        int turno = 1; // 1 => jugador1, 2 => jugador2

        // Comprobación inicial de integridad
        if (!magosAsignados()) {
            System.out.println("Error crítico: jugadores/magos no asignados correctamente. Reinicia el juego.");
            return;
        }

        // Loop principal
        do {
            // Si alguno murió, salimos del bucle
            if (jugador1.mago.getHp() <= 0 || jugador2.mago.getHp() <= 0) break;

            System.out.println("\n===== MENÚ DE BATALLA =====");
            System.out.println(jugador1);
            System.out.println(jugador2);
            System.out.println("Turno de: " + (turno == 1 ? jugador1.mago.getNombre() : jugador2.mago.getNombre()));
            System.out.println("1. Atacar (el rival debe responder si puede)");
            System.out.println("2. Meditar (recupera maná/vida y revela pistas)");
            System.out.println("3. Pasar turno");
            System.out.println("4. Salir de la batalla");
            System.out.print("Elige una opción (1-4): ");

            opcion = leerEnteroSeguro(1, 4);

            switch (opcion) {
                case 1:
                    if (turno == 1) atacarConRespuesta(jugador1, jugador2);
                    else atacarConRespuesta(jugador2, jugador1);

                    if (bothAlive()) turno = (turno == 1) ? 2 : 1;
                    break;
                case 2:
                    if (turno == 1) meditarTurno(jugador1, jugador2);
                    else meditarTurno(jugador2, jugador1);

                    if (bothAlive()) turno = (turno == 1) ? 2 : 1;
                    break;
                case 3:
                    System.out.println("Has pasado el turno.");
                    turno = (turno == 1) ? 2 : 1;
                    break;
                case 4:
                    System.out.println("Saliendo de la batalla...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }

            // Seguridad adicional: si por algún motivo un hp quedó negativo, lo normalizamos a 0
            sanitizarVidas();

        } while (opcion != 4 && bothAlive());

        // Resultado final
        mostrarResultadoFinal();
    }

    /**
     * Verifica si ambos jugadores aún tienen HP > 0.
     */
    private boolean bothAlive() {
        return jugador1 != null && jugador2 != null &&
               jugador1.mago != null && jugador2.mago != null &&
               jugador1.mago.getHp() > 0 && jugador2.mago.getHp() > 0;
    }

    /**
     * Comprueba que los magos hayan sido asignados correctamente.
     */
    private boolean magosAsignados() {
        return jugador1 != null && jugador2 != null && jugador1.mago != null && jugador2.mago != null;
    }

    /**
     * Atacar con posibilidad de respuesta por parte del defensor.
     * Fórmulas y costes ajustados para que las batallas duren más y sean tácticas.
     */
    public void atacarConRespuesta(Jugador atacador, Jugador defensor) {
        // Validaciones básicas
        if (atacador == null || defensor == null || atacador.mago == null || defensor.mago == null) {
            System.out.println("Error: datos de jugadores/magos inválidos.");
            return;
        }

        Mago atacante = atacador.mago;
        Mago defensorMago = defensor.mago;

        if (atacante.getHp() <= 0) {
            System.out.println(atacante.getNombre() + " no puede atacar (derrotado).");
            return;
        }
        if (defensorMago.getHp() <= 0) {
            System.out.println(defensorMago.getNombre() + " ya está derrotado.");
            return;
        }

        // Selección de elemento atacante
        System.out.println("\n" + atacante.getNombre() + " prepara un ataque.");
        mostrarElementos();
        System.out.print("Elige elemento (1-4): ");
        int opcAt = leerEnteroSeguro(1, 4);

        String elemAt = elementoDesdeOpcion(opcAt);
        atacante.setElemento(elemAt);

        // Costo de maná reducido para favorecer más turnos
        final int costoMana = 15;
        if (atacante.getMana() < costoMana) {
            System.out.println(atacante.getNombre() + " no tiene suficiente maná (" + atacante.getMana() + "). El ataque falla.");
            return;
        }

        // Decisión del defensor
        System.out.println("\n" + defensorMago.getNombre() + ", responde al ataque:");
        System.out.println("1. Contraatacar (gasta " + costoMana + " maná)");
        System.out.println("2. Defender (reduce daño)");
        System.out.println("3. No responder (recibir daño)");
        System.out.print("Elige (1-3): ");
        int resp = leerEnteroSeguro(1, 3);

        // Calculamos multiplicador elemental
        double mult = obtenerMultiplicador(atacante.getElemento(), defensorMago.getElemento());

        // Fórmula de daño suavizada: usamos fracción del ataque y penalizamos con defensa
        int danoBase = atacante.getAtaque();
        int danoCalculado = (int) Math.round((danoBase * 0.6 - defensorMago.getDefensa() * 0.15) * mult);
        danoCalculado = Math.max(danoCalculado, 0); // nunca negativo

        int danoFinalParaDefensor = danoCalculado;

        if (resp == 2) { // Defender
            if (danoFinalParaDefensor > 0) {
                // Reducción de daño al defender (mínimo 1 si hay daño)
                danoFinalParaDefensor = (int) Math.max(1, Math.round(danoFinalParaDefensor * 0.5));
            }
            System.out.println(defensorMago.getNombre() + " se coloca a la defensiva (daño reducido).");
            // El atacante aún consume su maná para lanzar.
            atacante.setMana(atacante.getMana() - costoMana);

        } else if (resp == 1) { // Contraatacar
            if (defensorMago.getMana() < costoMana) {
                System.out.println(defensorMago.getNombre() + " intenta contraatacar pero no tiene suficiente maná.");
                atacante.setMana(atacante.getMana() - costoMana);
            } else {
                // Selección de elemento defensor para contraataque
                System.out.println("\n" + defensorMago.getNombre() + " contraataca: elige elemento:");
                mostrarElementos();
                System.out.print("Elige elemento (1-4): ");
                int opcDefElem = leerEnteroSeguro(1, 4);
                String elemDef = elementoDesdeOpcion(opcDefElem);
                defensorMago.setElemento(elemDef);

                // Daño del contraataque (suavizado)
                double multContra = obtenerMultiplicador(defensorMago.getElemento(), atacante.getElemento());
                int danoContra = (int) Math.round((defensorMago.getAtaque() * 0.55 - atacante.getDefensa() * 0.15) * multContra);
                danoContra = Math.max(danoContra, 0);

                // Garantiza intercambios mínimos para que siempre haya impacto
                if (danoContra > 0 && danoContra < 5) danoContra = 5;
                if (danoFinalParaDefensor > 0 && danoFinalParaDefensor < 5) danoFinalParaDefensor = 5;

                // Consumimos maná y aplicamos daños simultáneos
                atacante.setMana(atacante.getMana() - costoMana);
                defensorMago.setMana(defensorMago.getMana() - costoMana);

                defensorMago.setHp(defensorMago.getHp() - danoFinalParaDefensor);
                atacante.setHp(atacante.getHp() - danoContra);

                // Contadores de contraataques (útiles para finales secretos)
                if (atacador == jugador1) contraataquesJ2++; else contraataquesJ1++;

                System.out.println("\nIntercambio:");
                System.out.println(atacante.getNombre() + " inflige " + danoFinalParaDefensor + " a " + defensorMago.getNombre());
                System.out.println(defensorMago.getNombre() + " contraataca e inflige " + danoContra + " a " + atacante.getNombre());
                return;
            }
        } else {
            // No responde: atacante consume maná, defensor recibe daño
            atacante.setMana(atacante.getMana() - costoMana);
            System.out.println(defensorMago.getNombre() + " no responde al ataque.");
        }

        // Aplica daño final (mínimo razonable si hay daño)
        if (danoFinalParaDefensor > 0 && danoFinalParaDefensor < 5) danoFinalParaDefensor = 5;
        defensorMago.setHp(defensorMago.getHp() - danoFinalParaDefensor);

        // Muestra estado post-ataque
        System.out.println("\n" + atacante.getNombre() + " inflige " + danoFinalParaDefensor + " a " + defensorMago.getNombre());
        System.out.println("\nEstado actual:");
        System.out.println(atacante.getNombre() + " -> HP: " + atacante.getHp() + " | Mana: " + atacante.getMana());
        System.out.println(defensorMago.getNombre() + " -> HP: " + defensorMago.getHp() + " | Mana: " + defensorMago.getMana());
    }

    /**
     * Meditar: recupera vida y maná; además revela una pista corta sobre el rival.
     *
     * @param meditador El jugador que medita.
     * @param oponente  El jugador rival (para generar pistas).
     */
    public void meditarTurno(Jugador meditador, Jugador oponente) {
        if (meditador == null || meditador.mago == null) {
            System.out.println("Error: jugador inválido.");
            return;
        }
        Mago m = meditador.mago;
        if (m.getHp() <= 0) {
            System.out.println(m.getNombre() + " está derrotado y no puede meditar.");
            return;
        }

        System.out.println("\n" + m.getNombre() + " se concentra en la meditación...");
        // Recuperaciones generosas para alargar combates
        int manaRecuperado = 60;
        int hpRecuperado = 20;
        m.setMana(m.getMana() + manaRecuperado);
        m.setHp(m.getHp() + hpRecuperado);
        System.out.println("Recuperó " + manaRecuperado + " de maná y " + hpRecuperado + " de vida.");

        // Contador de meditaciones (útil para finales secretos)
        if (meditador == jugador1) meditacionesJ1++; else if (meditador == jugador2) meditacionesJ2++;

        // Revela una pista (narrativa) sobre el oponente, si existe
        if (oponente != null && oponente.mago != null) {
            String pista = generarPistaSobre(oponente.mago);
            System.out.println("Pista revelada por la meditación: " + pista);
        }
    }

    /**
     * Genera una pista narrativa sobre un mago (basada en arquetipo/elemento/estado).
     * Las pistas son deliberadamente vagas, jugables y ligadas al lore.
     */
    private String generarPistaSobre(Mago m) {
        // Si el mago está casi sin maná o vida, eso puede ser una pista útil.
        if (m.getMana() < 40) return m.getNombre() + " parece debilitado en maná.";
        if (m.getHp() < 100) return m.getNombre() + " está físicamente herido; aprovecha la ofensiva.";
        // Pistas según elemento / arquetipo
        String arq = m.getArquetipo() != null ? m.getArquetipo().toLowerCase() : "";
        String elem = m.getElemento() != null ? m.getElemento().toLowerCase() : "";

        ArrayList<String> pistas = new ArrayList<>();
        pistas.add(m.getNombre() + " tiene una debilidad a los contraataques sorpresa.");
        pistas.add("Si fuerza un duelo frontal, podrías desgastarlo lentamente.");
        pistas.add("Su arquetipo sugiere que prefiere manipular en lugar de enfrentarse directamente.");

        if (arq.contains("oscura") || arq.contains("bruja")) pistas.add("Sus ataques pueden tener efectos secundarios mentales.");
        if (elem.contains("fuego")) pistas.add("El fuego lo vuelve agresivo; mantener la distancia puede beneficiarte.");
        if (elem.contains("agua")) pistas.add("La calma puede ser su fortaleza; busca romper su ritmo.");
        if (arq.contains("aprendiz")) pistas.add("Parece inexperto; podría cometer errores si le presionas.");

        // Elegimos una pista al azar
        return pistas.get(random.nextInt(pistas.size()));
    }

    /**
     * Obtiene multiplicador elemental: ventaja 2.0, desventaja 0.5, neutral 1.0.
     * Maneja nulos devolviendo 1.0.
     */
    private double obtenerMultiplicador(String atacante, String defensor) {
        if (atacante == null || defensor == null) return 1.0;
        atacante = atacante.toLowerCase();
        defensor = defensor.toLowerCase();

        if (atacante.equals("fuego") && defensor.equals("aire")) return 2.0;
        if (atacante.equals("agua") && defensor.equals("fuego")) return 2.0;
        if (atacante.equals("tierra") && defensor.equals("agua")) return 2.0;
        if (atacante.equals("aire") && defensor.equals("tierra")) return 2.0;

        if (atacante.equals("fuego") && defensor.equals("agua")) return 0.5;
        if (atacante.equals("agua") && defensor.equals("tierra")) return 0.5;
        if (atacante.equals("tierra") && defensor.equals("aire")) return 0.5;
        if (atacante.equals("aire") && defensor.equals("fuego")) return 0.5;

        return 1.0;
    }

    /**
     * Muestra los elementos disponibles.
     */
    private void mostrarElementos() {
        System.out.println("Elementos disponibles:");
        System.out.println("1. Fuego");
        System.out.println("2. Agua");
        System.out.println("3. Tierra");
        System.out.println("4. Aire");
    }

    /**
     * Convierte la opción numérica al nombre del elemento.
     */
    private String elementoDesdeOpcion(int opt) {
        return switch (opt) {
            case 1 -> "Fuego";
            case 2 -> "Agua";
            case 3 -> "Tierra";
            case 4 -> "Aire";
            default -> "Fuego";
        };
    }

    /**
     * Selección de magos por parte de los jugadores.
     * Validaciones robustas y creación de COPIAS de los magos (para que cada jugador tenga su propio estado).
     */
    public void seleccionarMagos() {
        System.out.println("\nSelecciona tus magos:");

        if (Mago.magos == null || Mago.magos.size() == 0) {
            System.out.println("No hay magos disponibles. Asegúrate de que Mago.magos se haya cargado.");
            System.exit(1);
        }

        // Mostramos lista con índices
        for (int i = 0; i < Mago.magos.size(); i++) {
            System.out.println((i + 1) + ". " + Mago.magos.get(i));
        }

        int idx1 = -1, idx2 = -1;

        // Lectura segura para jugador 1
        while (true) {
            System.out.print("Jugador 1 elige (número): ");
            idx1 = leerEnteroSeguro(1, Mago.magos.size()) - 1;
            if (idx1 < 0 || idx1 >= Mago.magos.size()) {
                System.out.println("Índice fuera de rango, intenta otra vez.");
                continue;
            }
            break;
        }

        // Lectura segura para jugador 2 (no puede escoger el mismo)
        while (true) {
            System.out.print("Jugador 2 elige (número): ");
            idx2 = leerEnteroSeguro(1, Mago.magos.size()) - 1;
            if (idx2 < 0 || idx2 >= Mago.magos.size()) {
                System.out.println("Índice fuera de rango, intenta otra vez.");
                continue;
            }
            if (idx2 == idx1) {
                System.out.println("No pueden elegir el mismo mago. Elige otro.");
                continue;
            }
            break;
        }

        // Creamos COPIAS de los magos seleccionados (no trabajamos con las instancias del pool)
        Mago base1 = Mago.magos.get(idx1);
        Mago base2 = Mago.magos.get(idx2);

        Mago copia1 = new Mago(base1.getNombre(), base1.getArquetipo(), base1.getHp(), base1.getMana(),
                               base1.getAtaque(), base1.getDefensa(), base1.getElemento());
        Mago copia2 = new Mago(base2.getNombre(), base2.getArquetipo(), base2.getHp(), base2.getMana(),
                               base2.getAtaque(), base2.getDefensa(), base2.getElemento());

        jugador1 = new Jugador(copia1);
        jugador2 = new Jugador(copia2);

        System.out.println("Magos seleccionados: " + jugador1.mago.getNombre() + " vs " + jugador2.mago.getNombre());
    }

    /**
     * Carga los magos al pool. Ajusté valores para peleas más largas.
     */
    public void cargarMagos() {
        // Si ya hay magos cargados, no duplicar
        if (Mago.magos != null && !Mago.magos.isEmpty()) return;

        Mago.guardarMagos(new Mago("Merlin", "El sabio", 800, 300, 140, 40, "Fuego"));
        Mago.guardarMagos(new Mago("Gandalf", "El gris", 800, 280, 130, 60, "Aire"));
        Mago.guardarMagos(new Mago("Morgana", "Bruja oscura", 800, 290, 150, 45, "Tierra"));
        Mago.guardarMagos(new Mago("Ignis", "Piromante", 800, 240, 170, 30, "Fuego"));
        Mago.guardarMagos(new Mago("Sylas", "Ilusionista", 800, 260, 110, 50, "Aire"));
        Mago.guardarMagos(new Mago("Frost", "Criomante", 800, 250, 120, 75, "Agua"));
        Mago.guardarMagos(new Mago("Kael", "Mago de Batalla", 800, 180, 100, 100, "Tierra"));
        Mago.guardarMagos(new Mago("Elara", "Sacerdotisa", 800, 350, 80, 35, "Agua"));
        Mago.guardarMagos(new Mago("Zogar", "Caótico", 800, 380, 200, 20, "Aire"));
        Mago.guardarMagos(new Mago("Tim", "Aprendiz", 800, 160, 60, 25, "Fuego"));
    }

    /**
     * Lee un entero entre min y max (inclusive) con robusta validación de entrada.
     */
    private int leerEnteroSeguro(int min, int max) {
        while (true) {
            try {
                int val = scanner.nextInt();
                scanner.nextLine(); // consume newline si existe
                if (val < min || val > max) {
                    System.out.println("Valor fuera de rango. Debe estar entre " + min + " y " + max + ".");
                    System.out.print("> ");
                    continue;
                }
                return val;
            } catch (InputMismatchException e) {
                System.out.println("Entrada inválida. Escribe un número entero.");
                scanner.nextLine(); // limpia buffer
                System.out.print("> ");
            } catch (Exception e) {
                // En caso raro, no dejar que el programa explote
                System.out.println("Error de entrada. Intenta de nuevo.");
                scanner.nextLine();
                System.out.print("> ");
            }
        }
    }

    /**
     * Muestra el resultado final cuando la batalla termina.
     * Aquí se integran epílogos, mensajes al jugador y finales secretos.
     */
    private void mostrarResultadoFinal() {
        // Normalizamos valores negativos a 0
        sanitizarVidas();

        boolean empate = false;
        Mago ganador = null;
        Mago perdedor = null;

        if (jugador1.mago.getHp() <= 0 && jugador2.mago.getHp() <= 0) {
            empate = true;
            System.out.println("\nEMPATE: ambos magos han caído en la oscuridad.");
        } else if (jugador1.mago.getHp() <= 0) {
            ganador = jugador2.mago;
            perdedor = jugador1.mago;
            System.out.println("\nVICTORIA: " + ganador.getNombre() + " ha vencido.");
        } else if (jugador2.mago.getHp() <= 0) {
            ganador = jugador1.mago;
            perdedor = jugador2.mago;
            System.out.println("\nVICTORIA: " + ganador.getNombre() + " ha vencido.");
        } else {
            System.out.println("\nLa batalla terminó sin un vencedor definitivo.");
        }

        if (empate) {
            // Epílogo de empate (eco del vacío)
            System.out.println("\n— EPÍLOGO DEL ECO —");
            System.out.println("El silencio se dobla sobre sí mismo. El artefacto no elige; el abismo solo repite.");
            System.out.println("Un eco, quizá una promesa, quizá una condena, regresa: nada volverá a ser igual.");
            System.out.println("----------------------------------");
            // Mensaje al jugador: mezcla Concilio + Abismo (D5)
            mensajeFinalParaJugadorEmpate();
            return;
        }

        if (ganador != null && perdedor != null) {
            // Epílogo ganador
            mostrarFinalNarrativo(ganador);

            // Epílogo perdedor
            mostrarFinalPerdedor(perdedor);

            // Mensajes para jugadores (ganador y perdedor)
            mensajeFinalParaJugador(true, ganador);
            mensajeFinalParaJugador(false, perdedor);

            // Generar y mostrar finales secretos (si aplican)
            generarFinalSecreto(ganador, perdedor);
        }
    }

    /**
     * Normaliza HP y Mana a mínimos lógicos (no negativos).
     */
    private void sanitizarVidas() {
        if (jugador1 != null && jugador1.mago != null) {
            jugador1.mago.setHp(Math.max(jugador1.mago.getHp(), 0));
            jugador1.mago.setMana(Math.max(jugador1.mago.getMana(), 0));
        }
        if (jugador2 != null && jugador2.mago != null) {
            jugador2.mago.setHp(Math.max(jugador2.mago.getHp(), 0));
            jugador2.mago.setMana(Math.max(jugador2.mago.getMana(), 0));
        }
    }

    /**
     * Muestra un epílogo/narrativa final basada en el mago victorioso (oscuridad + caos).
     */
    private void mostrarFinalNarrativo(Mago ganador) {
        if (ganador == null) return;
        System.out.println("\n— EPÍLOGO DEL VICTORIOSO —");

        switch (ganador.getNombre().toLowerCase()) {
            case "merlin" -> System.out.println(
                "Merlin contempla la grieta que el artefacto abrió en la memoria. " +
                "Palabras antiguas le prometen poder y reclaman precio; en la penumbra, algo se enreda a su pensamiento. " +
                "Hace un gesto. La realidad parpadea. Él ya no está seguro de cuál fue su primera decisión."
            );

            case "gandalf" -> System.out.println(
                "Gandalf escucha un rumor en la brisa: no es viento, son nombres. " +
                "Los nombres se pegan a su lengua como aletas. Ha ganado, pero el Concilio ha tomado nota. " +
                "Algo en la atmósfera se vuelve denso, y él comprende que ha activado una cadena."
            );

            case "morgana" -> System.out.println(
                "Morgana besa la sombra del artefacto. Su sonrisa estalla en ecos. " +
                "Esa noche, las voces le traen mapas de traición y reinos en ruinas. Ella ya no distingue qué piensa y qué la posee."
            );

            case "ignis" -> System.out.println(
                "Ignis siente la llama en su pecho cantar un idioma que no conoce. " +
                "Las llamas le susurran decretos, y cada decreto consume un recuerdo. " +
                "Ha ganado, y en cada victoria, pierde algo que no podrá recuperar."
            );

            case "sylas" -> System.out.println(
                "Sylas recoge los fragmentos de espejos rotos donde el tiempo se refleja distinto. " +
                "Cada reflejo le devuelve una versión distinta de sí, y todas le sonríen con dientes prestados."
            );

            case "frost" -> System.out.println(
                "Frost siente la epidermis del mundo volverse cristal. " +
                "Cada sonido se fragmenta en millones de agujas. En el centro, algo dentro del artefacto suspira con hambre helada."
            );

            case "kael" -> System.out.println(
                "Kael sostiene el artefacto con manos sudorosas. A su alrededor, la tierra late como un animal herido. " +
                "Ha ganado con fuerza, pero la fuerza le pesa: la victoria le trae un juramento que no pidió."
            );

            case "elara" -> System.out.println(
                "Elara susurra plegarias que no suenan humanas. " +
                "Las voces contestan con un coro que no desea redención; desea obediencia. " +
                "Su fe se curva ante algo que ofrece respuestas a cambio de renuncias."
            );

            case "zogar" -> System.out.println(
                "Zogar estalla en una carcajada que rasga la realidad. " +
                "El artefacto vibra como una gran bestia jugueteada; la risa se extiende como manchas de tinta. " +
                "El mundo a su alrededor se vuelve menos predecible, y eso le alimenta."
            );

            case "tim" -> System.out.println(
                "Tim siente que su nombre se alarga y se vuelve eco. " +
                "Alguien le susurra: \"Buen trabajo, aprendiz\", y la voz no suena del todo humana. " +
                "Su inocencia se quebranta en fragmentos que brillan fríos."
            );

            default -> System.out.println(
                "El artefacto brilla ante el vencedor. Una sombra se inclina sobre su destino mientras " +
                "el Concilio observa… y decide quién será el próximo en caer."
            );
        }

        System.out.println("----------------------------------");
    }

    /**
     * Epílogo oscuro para el mago perdedor.
     */
    private void mostrarFinalPerdedor(Mago perdedor) {
        if (perdedor == null) return;
        System.out.println("\n— EPÍLOGO DEL CAÍDO —");

        System.out.println(
            perdedor.getNombre() + " yace en silencio. No es sólo el cuerpo lo que cede… " +
            "es la certeza. En la penumbra, una entidad coloca una marca que no arde, pero duele al pensar. " +
            "No para consolarlo… sino para reclamarlo. Su último pensamiento es un nombre que no reconoce."
        );

        System.out.println("----------------------------------");
    }

    /**
     * Mensaje final dirigido al jugador (mezcla Concilio + Abismo - D5).
     * gano = true -> jugador ganador; false -> jugador perdedor
     */
    private void mensajeFinalParaJugador(boolean gano, Mago mago) {
        System.out.println("\n— MENSAJE PARA EL JUGADOR —");

        if (gano) {
            System.out.println(
                "Has guiado a " + mago.getNombre() + " hacia la victoria. El Concilio te observa ahora como un artefacto distinto: " +
                "útil, medible, identificable. Desde el Abismo susurran posibilidades y deudas. " +
                "No es una amenaza. Es una invitación con dientes. Lo que aceptes después de esta noche marcará " +
                "tu sombra para siempre."
            );
        } else {
            System.out.println(
                "Has caído junto a " + mago.getNombre() + ". El Concilio no olvida rostros que prueban su paciencia. " +
                "El Abismo ha depositado en ti una semilla silenciosa: crecerá en noches en que menos lo esperes. " +
                "Escucha el eco de tu nombre; si respondes, vendrá la curiosidad —y la curiosidad abrirá puertas."
            );
        }

        System.out.println("----------------------------------");
    }

    /**
     * Mensaje especial en caso de empate (mezcla Concilio + Abismo).
     */
    private void mensajeFinalParaJugadorEmpate() {
        System.out.println("\n— MENSAJE PARA EL JUGADOR —");
        System.out.println(
            "El empate no es alivio; es rotura. El Concilio sonríe con múltiples bocas y el Abismo ofrece un espejo " +
            "que devuelve versiones deformadas de ti. No todos los cristales muestran la misma cara. " +
            "El juego no terminó. Sólo cambió de manos."
        );
        System.out.println("----------------------------------");
    }

    /**
     * Genera finales secretos basados en estadísticas y condiciones.
     * Cubre: elemento del ganador, meditaciones, contraataques frecuentes,
     * maná final del ganador, vida final alta del ganador, Zogar (caos absoluto).
     */
    private void generarFinalSecreto(Mago ganador, Mago perdedor) {
        if (ganador == null || perdedor == null) return;

        System.out.println("\n— FINAL SECRETO —");

        // 1) Elemento del ganador (finales según elemento)
        String elem = ganador.getElemento() != null ? ganador.getElemento().toLowerCase() : "";
        switch (elem) {
            case "fuego" -> System.out.println("El fuego del ganador se alimenta de memorias: los recuerdos quemados vuelven en llamas perennes.");
            case "agua" -> System.out.println("El agua arrastra voces antiguas; en su corriente oyes peticiones que suenan como plegarias rotas.");
            case "tierra" -> System.out.println("La tierra reclama cuerpos y nombres; los nombres se hunden y brotan como raíces negras.");
            case "aire" -> System.out.println("El viento lleva fragmentos de futuros posibles; algunos de ellos se quedan clavados en la garganta.");
            default -> System.out.println("El elemento del vencedor imprime un sello oscuro en la noche.");
        }

        // 2) Muchas meditaciones -> final de "susurros"
        int meditacionesGanador = (jugador1 != null && jugador1.mago == ganador) ? meditacionesJ1 : meditacionesJ2;
        if (meditacionesGanador >= 3) { // umbral: 3 meditaciones o más
            System.out.println("Mientras meditabas, algo te escuchó. Las meditaciones dejan puertas abiertas; esas voces ahora caminan contigo.");
        }

        // 3) Contraataques frecuentes por el lado del ganador (indica guerrero de reflejo)
        int contraGanador = (jugador1 != null && jugador1.mago == ganador) ? contraataquesJ1 : contraataquesJ2;
        if (contraGanador >= 2) { // umbral: 2 o más contraataques
            System.out.println("Tus reflejos llamaron la atención del Abismo. La sombra aprende tus respuestas y las devuelve con interés.");
        }

        // 4) Ganador con maná muy bajo -> final de "toma de alma"
        if (ganador.getMana() <= 50) { // umbral maná bajo
            System.out.println("El vencedor llegó exhausto. El artefacto no premia el cansancio; lo consume. Una porción de su voluntad se queda atrás.");
        }

        // 5) Ganador con muchísima vida -> final de "juramento"
        if (ganador.getHp() >= 700) { // umbral vida muy alta (casi intacto)
            System.out.println("Imperturbable, el vencedor se levanta con un juramento en la boca. El Concilio anota la fidelidad; el precio será caro.");
        }

        // 6) Zogar — Caos absoluto (final especial si el ganador es Zogar)
        if (ganador.getNombre().equalsIgnoreCase("zogar")) {
            System.out.println("Zogar ha dominado y el tejido de lo predecible se deshace. Las reglas se vuelven sugerencias sanguinolentas de lo que alguna vez fueron.");
        }

        // 7) Si la derrota fue muy cruel (perdedor con hp 0 y mana 0), mención adicional
        if (perdedor.getHp() == 0 && perdedor.getMana() == 0) {
            System.out.println("El Caído ha dejado un hueco que el Abismo comienza a llenar lentamente con sombras y nombres olvidados.");
        }

        System.out.println("----------------------------------");
    }
}
