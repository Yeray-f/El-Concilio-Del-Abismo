🧙‍♂️ Juego de Batalla de Magos por Turnos en Java
📌 Descripción

Este proyecto implementa un juego de consola por turnos en Java, donde dos jugadores controlan magos con diferentes atributos y elementos. Cada mago debe administrar sus puntos de salud (HP) y maná (MP) para atacar, defenderse, meditar o responder a los ataques rivales, hasta que uno de ellos sea derrotado.

El sistema incluye una mecánica elemental (Fuego, Agua, Tierra, Aire), en la que ciertos elementos son fuertes o débiles contra otros, modificando el daño final.

⭐ Características Principales
🔁 Sistema por Turnos

La batalla avanza en rondas. Cada jugador actúa una vez por turno.

🧙 Selección de Personajes

Hay un roster de 10 magos predefinidos, cada uno con:

HP

Maná

Ataque

Defensa

Elemento inicial

🌪️ Sistema Elemental

Ventajas y desventajas:

Elemento	Ventaja sobre	Desventaja frente a
Fuego	Aire	Agua
Agua	Fuego	Tierra
Tierra	Agua	Aire
Aire	Tierra	Fuego

Ventaja → daño x2.0
Desventaja → daño x0.5

⚔️ Sistema de Ataque y Respuesta

Al atacar (costo: 20 maná), el defensor puede:

Contraatacar: Gasta maná y devuelve un ataque inmediato.

Defender: Reduce el daño recibido a la mitad.

No responder: Recibe el daño completo.

🔮 Gestión de Recursos

Meditar recupera 10 HP y 40 MP, sacrificando el turno.

Se garantiza un daño mínimo de 5, incluso contra defensas altas.

📂 Estructura del Proyecto

El juego se compone de cuatro clases principales:

🟦 App.java

Punto de entrada del programa. Contiene el método main() e inicia la batalla.

🟪 Batalla.java

Controla toda la lógica del combate:

Bucle principal

Turnos

Opciones del jugador

Cálculo de daño

Respuestas al ataque

Verificación del final del juego

🟩 Mago.java

Representa a cada mago:

Atributos (HP, maná, ataque, defensa, elemento)

Métodos para modificar estadísticas

Lista estática magos con todos los magos del juego

🟧 Jugador.java

Clase sencilla que asocia un jugador a su mago seleccionado.

🛠️ Requisitos Previos

Java Development Kit (JDK) 8 o superior

🎮 Cómo Jugar

Al iniciar, el juego carga automáticamente los magos disponibles.

Selección de magos:

Se muestran los magos numerados.

El Jugador 1 elige primero y después el Jugador 2.

No se permite elegir el mismo mago dos veces.

Menú principal durante la batalla:
Las acciones disponibles son:

1. Atacar:
Elegir elemento → gasta 20 MP → causa daño según afinidad elemental.
El defensor elige: Contraatacar / Defender / No responder.

2. Meditar: Recupera HP y MP.

3. Pasar turno

4. Salir

Fin del juego:
Cuando un mago llega a 0 HP o menos, el otro es declarado ganador.

🧩 Arquitectura UML

El diseño sigue principios de Programación Orientada a Objetos (POO) y una estructura modular basada en el siguiente diagrama de clases:

<img src="img/uml.png" alt="Diagrama de Clases UML">