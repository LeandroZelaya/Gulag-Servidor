# Gulag-Servidor

Aplicación de escritorio LibGDX para alojar y observar una partida UDP de Gulag. Es un proyecto Gradle independiente con módulos `core` y `lwjgl3`, recursos propios y JDK 21.

## Compilar y ejecutar en Windows

Desde esta carpeta, ejecutá `.\gradlew.bat build` para compilar y `.\gradlew.bat lwjgl3:run` para abrir el servidor. En IntelliJ, seleccioná JDK 21 como JVM de Gradle.

## Alojar una partida

1. Elegí **Iniciar servidor**. El servidor abre el puerto UDP y muestra la pantalla de supervisión, incluso sin jugadores conectados.
2. En dos instancias de Gulag-Cliente, elegí **Jugar**. La pantalla muestra la conexión de cada jugador, el total, el estado de la partida, la ronda actual y el marcador.
3. El servidor actúa como observador. Calcula el movimiento, las colisiones, los ataques, la recogida de botiquines y escudos, las vidas y el marcador. Cada ronda se reanuda cuando ambos clientes confirman con **Enter**. La partida termina al llegar a tres victorias.
4. Si alguien abandona o pierde la conexión, la sala queda disponible para otra partida. **Detener servidor** o **Esc** cierra el servicio UDP y vuelve al menú. **Salir** o cerrar la ventana libera el puerto.

## Red y simulación

El servidor usa UDP en el puerto `5000`. Responde al descubrimiento por broadcast y por localhost. El inicio y cada estado llevan una revisión de sala. Las entradas y los estados llevan números de secuencia para descartar datos atrasados. Si se dejan de recibir entradas, el personaje deja de moverse. Si se pierde la conexión, la sala se libera después del plazo de actividad.

La clase `Servidor` procesa los datagramas y ejecuta los pasos de simulación en su hilo. `Partida` aplica las reglas sobre los dos objetos `Jugador`, las hitboxes y la capa `colisiones` del mapa Tiled. La pantalla de supervisión lee los estados publicados por el servidor.
