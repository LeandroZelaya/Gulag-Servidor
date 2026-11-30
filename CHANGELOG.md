# Changelog

## Próxima versión

- Aplicación LibGDX independiente con módulos `core` y `lwjgl3`, menú de inicio, espera para dos jugadores y vista de observador con mapa y HUD.
- Simulación autoritativa del movimiento, las colisiones con el mapa y entre personajes, la orientación y las animaciones.
- Estado compartido de vida, ataques, bonificaciones, resistencia, rondas y marcador. La siguiente ronda requiere confirmación de ambos jugadores.
- Entradas y estados UDP secuenciados, con caducidad de entradas y revisión de sala. Se conserva el descubrimiento automático en el puerto 5000.
- Regreso automático a la espera después de una desconexión y posibilidad de alojar otra partida en la misma aplicación.
- Retiro de la interfaz anterior de Swing.
