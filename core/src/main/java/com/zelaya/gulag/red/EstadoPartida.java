package com.zelaya.gulag.red;

import com.zelaya.gulag.utiles.Config;

/** Guarda el estado actual de la partida. */
public final class EstadoPartida {
    public static final int SIN_BONIFICACION = 0;
    public static final int BOTIQUIN = 1;
    public static final int ESCUDO = 2;
    public static final int CANTIDAD_CELDAS = 4;
    public static final int EN_CURSO = 0;
    public static final int EMPATE = 3;

    public final long revision;
    public final long secuencia;
    public final int ronda;
    public final int segundosRestantes;
    private final int[] bonificaciones;
    public final int resultadoRonda;
    public final int victorias1;
    public final int victorias2;
    public final Personaje jugador1;
    public final Personaje jugador2;

    public EstadoPartida(long revision, long secuencia, int ronda, int resultadoRonda, int victorias1,
                         int victorias2, Personaje jugador1, Personaje jugador2,
                         int segundosRestantes, int[] bonificaciones) {
        this.revision = revision;
        this.secuencia = secuencia;
        this.ronda = ronda;
        this.segundosRestantes = segundosRestantes;
        this.bonificaciones = bonificaciones.clone();
        this.resultadoRonda = resultadoRonda;
        this.victorias1 = victorias1;
        this.victorias2 = victorias2;
        this.jugador1 = jugador1;
        this.jugador2 = jugador2;
    }

    public static int xCelda(int celda) {
        return Config.CELDAS_BONIFICACIONES_X[celda];
    }

    public static int yCelda(int celda) {
        return Config.CELDAS_BONIFICACIONES_Y[celda];
    }

    public boolean rondaFinalizada() {
        return resultadoRonda != EN_CURSO;
    }

    public boolean termino() {
        return victorias1 >= Config.VICTORIAS_PARA_GANAR || victorias2 >= Config.VICTORIAS_PARA_GANAR;
    }

    String mensaje() {
        String mensaje = ProtocoloRed.ESTADO + ";" + revision + ";" + secuencia + ";" + ronda + ";" + resultadoRonda
            + ";" + victorias1 + ";" + victorias2
            + ";" + jugador1.mensaje() + ";" + jugador2.mensaje() + ";" + segundosRestantes;
        for (int tipo : bonificaciones) mensaje += ";" + tipo;
        return mensaje;
    }

    public static final class Personaje {
        public final float x;
        public final float y;
        public final float angulo;
        public final float animacionPiernas;
        public final float animacionAtaque;
        public final int vida;
        public final float resistencia;
        public final int cargasEscudo;

        // Si el tiempo es negativo, la animación está apagada.
        public Personaje(float x, float y, float angulo, float animacionPiernas,
                         float animacionAtaque, int vida, float resistencia, int cargasEscudo) {
            this.x = x;
            this.y = y;
            this.angulo = angulo;
            this.animacionPiernas = animacionPiernas;
            this.animacionAtaque = animacionAtaque;
            this.vida = vida;
            this.resistencia = resistencia;
            this.cargasEscudo = cargasEscudo;
        }

        private String mensaje() {
            return x + ";" + y + ";" + angulo + ";" + animacionPiernas + ";" + animacionAtaque
                + ";" + vida + ";" + resistencia + ";" + cargasEscudo;
        }
    }
}
