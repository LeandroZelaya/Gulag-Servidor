package com.zelaya.gulag.utiles;

/** Guarda los tamaños de pantalla y del personaje. */
public class Config {
    public static final int ANCHO = 1280;
    public static final int ALTO = 720;

    // El cliente los usa para dibujar y el servidor para calcular el alcance del ataque.
    public static final float ANCHO_GRAFICO_JUGADOR = 32f;
    public static final float ALTO_GRAFICO_JUGADOR = 32f;
    public static final int CANTIDAD_FOTOGRAMAS_ATAQUE = 7;
    public static final float DURACION_FOTOGRAMA_ATAQUE = 0.05f;
}
