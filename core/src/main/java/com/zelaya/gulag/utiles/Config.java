package com.zelaya.gulag.utiles;

public class Config {
    // Pantalla
    public static final int ANCHO_PANTALLA = 1280;
    public static final int ALTO_PANTALLA = 720;
    public static final int FPS_PRIMER_PLANO = 30;

    // Jugador
    public static final float ANCHO_GRAFICO_JUGADOR = 32f;
    public static final float ALTO_GRAFICO_JUGADOR = 32f;
    public static final int VIDA_MAXIMA = 100;
    public static final float RESISTENCIA_MAXIMA = 100f;
    public static final float VELOCIDAD_BASE = 150f;
    public static final float FACTOR_CARRERA = 1.5f;
    public static final float CONSUMO_RESISTENCIA_POR_SEGUNDO = 25f;
    public static final float RECUPERACION_RESISTENCIA_POR_SEGUNDO = 10f;
    public static final float ANCHO_RECTANGULO_FISICO = 12f;
    public static final float ALTO_RECTANGULO_FISICO = 12f;
    public static final float DESPLAZAMIENTO_RECTANGULO_FISICO_X = 10f;
    public static final float DESPLAZAMIENTO_RECTANGULO_FISICO_Y = 10f;
    public static final float POSICION_INICIAL_JUGADOR_1_X = 16f;
    public static final float POSICION_INICIAL_JUGADOR_1_Y = 144f;
    public static final float POSICION_INICIAL_JUGADOR_2_X = 592f;
    public static final float POSICION_INICIAL_JUGADOR_2_Y = 144f;
    public static final float OBJETIVO_INICIAL_JUGADOR_2_X = 0f;
    public static final float OBJETIVO_INICIAL_JUGADOR_2_Y = 160f;
    public static final int DANO_ATAQUE = 20;
    public static final float INTERVALO_ATAQUES_SEGUNDOS = 0.4f;

    // Animaciones
    public static final int CANTIDAD_FOTOGRAMAS_ATAQUE = 7;
    public static final float DURACION_FOTOGRAMA_ATAQUE = 0.05f;
    public static final float DURACION_ATAQUE = CANTIDAD_FOTOGRAMAS_ATAQUE * DURACION_FOTOGRAMA_ATAQUE;

    // Rondas
    public static final int DURACION_RONDA_SEGUNDOS = 60;
    public static final int VICTORIAS_PARA_GANAR = 3;

    // Bonificaciones
    public static final int LADO_BONIFICACION = 16;
    public static final int CARGAS_MAXIMAS_ESCUDO = 2;
    public static final int[] CELDAS_BONIFICACIONES_X = {88, 520, 88, 520};
    public static final int[] CELDAS_BONIFICACIONES_Y = {272, 272, 72, 72};
    public static final int CURACION_BOTIQUIN = 25;
    public static final int INTERVALO_BONIFICACIONES_SEGUNDOS = 10;
}
