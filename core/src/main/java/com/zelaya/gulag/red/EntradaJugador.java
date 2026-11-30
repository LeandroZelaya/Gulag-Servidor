package com.zelaya.gulag.red;

public final class EntradaJugador {
    public static final int IZQUIERDA = 1;
    public static final int DERECHA = 2;
    public static final int ARRIBA = 4;
    public static final int ABAJO = 8;
    public static final int APUNTAR = 32;
    public static final int CONTINUAR = 64;
    public static final int CORRER = 128;
    static final int ACCIONES_VALIDAS = IZQUIERDA | DERECHA | ARRIBA | ABAJO | APUNTAR | CONTINUAR | CORRER;
    public static final EntradaJugador NEUTRA = new EntradaJugador(0, 0, 0, 0, 0f, 0f);

    public final int ronda;
    public final int acciones;
    public final int recogidas;
    public final int ataques;
    public final float objetivoX;
    public final float objetivoY;

    public EntradaJugador(int ronda, int acciones, int recogidas, int ataques, float objetivoX, float objetivoY) {
        this.ronda = ronda;
        this.acciones = acciones;
        this.recogidas = recogidas;
        this.ataques = ataques;
        this.objetivoX = objetivoX;
        this.objetivoY = objetivoY;
    }

    public boolean tiene(int accion) {
        return (acciones & accion) != 0;
    }

    public float movimientoX() {
        return (tiene(DERECHA) ? 1f : 0f) - (tiene(IZQUIERDA) ? 1f : 0f);
    }

    public float movimientoY() {
        return (tiene(ARRIBA) ? 1f : 0f) - (tiene(ABAJO) ? 1f : 0f);
    }

    String mensaje(long revision, long secuencia) {
        return ProtocoloRed.ENTRADA + ";" + revision + ";" + secuencia + ";" + ronda + ";" + acciones
            + ";" + recogidas + ";" + ataques + ";" + objetivoX + ";" + objetivoY;
    }
}
