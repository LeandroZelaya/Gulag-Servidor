# Changelog

## [1.0.0]

### Agregado

- Aplicación de escritorio independiente con menú de inicio y pantalla de supervisión de la sala.
- Partidas por UDP para dos jugadores, con descubrimiento automático en red local y en la misma computadora.
- Rondas, marcador, resistencia y bonificaciones. Ambos jugadores confirman el inicio de la siguiente ronda.
- JAR ejecutable con los recursos y las dependencias de escritorio.

### Cambiado

- Se centralizan en `Config.java` los valores de pantalla, jugador, animaciones, rondas y bonificaciones.
- El servidor calcula el movimiento, las colisiones y el combate y envía el estado a los clientes.
- El movimiento usa un paso fijo y comprueba cada eje por separado. Cada jugador reutiliza sus rectángulos de movimiento y de ataque.

### Corregido

- Se descartan entradas viejas o repetidas. El movimiento se detiene si dejan de llegar controles y la sala se libera si un jugador se desconecta.

### Eliminado

- Interfaz anterior de Swing y vista previa del mapa en el servidor. La pantalla actual muestra los datos de la partida.
