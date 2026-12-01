# Gulag-Servidor

Gulag-Servidor aloja una partida de Gulag para dos jugadores. Calcula el movimiento, las colisiones, los ataques y el resultado de cada ronda. Su ventana muestra los jugadores conectados, la ronda y el marcador.

**Autor:** Leandro Zelaya.

Cliente de juego: [Gulag-Cliente](https://github.com/LeandroZelaya/Gulag-Cliente).

## Requisitos y tecnologías

- JDK 21 para compilar y ejecutar. La entrega se probó con Eclipse Temurin 21.0.11.
- Gradle 9.6.1 mediante el Wrapper incluido.
- LibGDX 1.14.2, LWJGL 3.4.1, mapas de Tiled y comunicación UDP.
- Para compilar, necesitás acceso a las dependencias de Gradle o una caché preparada. Para usar el JAR alcanza con Java 21.

## Abrir y ejecutar en Windows

En IntelliJ IDEA, elegí **File > Open** y abrí esta carpeta como proyecto Gradle en una ventana propia. Usá **JDK 21** como **Project SDK** y **Gradle JVM**, y seleccioná el Wrapper como distribución de Gradle.

Desde PowerShell, en la raíz del proyecto:

```powershell
.\gradlew.bat build
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:jar
java -jar .\lwjgl3\build\libs\Gulag-Servidor-1.0.0.jar
```

Si ya tenés las dependencias en caché, agregá `--offline` a los comandos de Gradle.

## Conectar dos jugadores

1. Abrí Gulag-Servidor y elegí **Iniciar servidor**.
2. En dos ventanas de Gulag-Cliente, elegí **Jugar**. Podés usar la misma computadora o equipos de la misma red local.
3. La pantalla del servidor debe mostrar dos jugadores. **Detener servidor** o **Esc** cierra la sala.

El cliente busca el servidor automáticamente. Si funciona en una sola PC y falla entre equipos, verificá que estén en la misma red y pedí al administrador que revise el tráfico UDP entrante al puerto **5000**.

## Controles del cliente

- **WASD** para moverse, **mouse** para apuntar y **clic izquierdo** para atacar.
- **Shift** para correr y **E** para recoger un botiquín o un escudo.
- **Esc** para pausar localmente. **Enter** para confirmar la siguiente ronda.
- Al final de la partida, **Revancha** vuelve a buscar una sala.

## Arquitectura y paquetes

Los clientes envían sus controles por UDP. El servidor actualiza la partida 60 veces por segundo y devuelve las posiciones, la vida, el tiempo y el marcador. Un número de secuencia ayuda a descartar mensajes atrasados.

El módulo `core` contiene las pantallas y la lógica del proyecto. `Main` cambia las pantallas a través de `Navegable`. El módulo `lwjgl3` abre la ventana con `Lwjgl3Launcher`. La carpeta `assets` contiene los recursos.

- `red`: `Servidor` recibe los mensajes y actualiza la partida en su hilo. `Partida` aplica las reglas y `EstadoPartida` reúne los datos que se envían a los clientes.
- `entidades`: `Jugador` actualiza el movimiento, la resistencia y las animaciones.
- `elementos`: `Mapa` lee la capa de colisiones de Tiled y `Obstaculos` comprueba los choques.
- `pantallas`: menú de inicio y pantalla para supervisar o detener el servidor.
- `utiles`: tamaños, rutas de recursos y ayuda para dibujar.
