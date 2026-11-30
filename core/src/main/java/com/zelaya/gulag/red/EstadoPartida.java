package com.zelaya.gulag.red;

public final class EstadoPartida {
    public static final int SIN_BONIFICACION = 0;
    public static final int BOTIQUIN = 1;
    public static final int ESCUDO = 2;
    public static final int MAX_CARGAS_ESCUDO = 2;
    public static final int LADO_BONIFICACION = 16;
    public static final int CANTIDAD_CELDAS = 4;
    public static final int EN_CURSO = 0;
    public static final int EMPATE = 3;

    // Esquina inferior izquierda de cada objeto, en coordenadas de LibGDX.
    private static final int[] CELDAS_X = {88, 520, 88, 520};
    private static final int[] CELDAS_Y = {272, 272, 72, 72};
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
        return CELDAS_X[celda];
    }

    public static int yCelda(int celda) {
        return CELDAS_Y[celda];
    }

    public int bonificacionEnCelda(int celda) {
        return bonificaciones[celda];
    }

    public boolean rondaFinalizada() {
        return resultadoRonda != EN_CURSO;
    }

    public boolean termino() {
        return victorias1 >= 3 || victorias2 >= 3;
    }

    String mensaje() {
        String mensaje = ProtocoloRed.ESTADO + ";" + revision + ";" + secuencia + ";" + ronda + ";" + resultadoRonda
            + ";" + victorias1 + ";" + victorias2
            + ";" + jugador1.mensaje() + ";" + jugador2.mensaje() + ";" + segundosRestantes;
        for (int tipo : bonificaciones) mensaje += ";" + tipo;
        return mensaje;
    }

    static EstadoPartida leer(String mensaje) {
        String[] campos = mensaje.split(";", -1);
        if (campos.length != 24 + CANTIDAD_CELDAS || !ProtocoloRed.ESTADO.equals(campos[0])) return null;
        try {
            int resultadoRonda = Integer.parseInt(campos[4]);
            if (resultadoRonda < EN_CURSO || resultadoRonda > EMPATE) return null;
            int segundos = Integer.parseInt(campos[23]);
            if (segundos < 0 || segundos > 60) return null;
            int[] bonificaciones = new int[CANTIDAD_CELDAS];
            for (int celda = 0; celda < bonificaciones.length; celda++) {
                int tipo = Integer.parseInt(campos[24 + celda]);
                if (tipo < SIN_BONIFICACION || tipo > ESCUDO) return null;
                bonificaciones[celda] = tipo;
            }
            return new EstadoPartida(Long.parseLong(campos[1]), Long.parseLong(campos[2]),
                Integer.parseInt(campos[3]), resultadoRonda, Integer.parseInt(campos[5]),
                Integer.parseInt(campos[6]), Personaje.leer(campos, 7), Personaje.leer(campos, 15),
                segundos, bonificaciones);
        } catch (IllegalArgumentException invalido) {
            return null;
        }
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

        // Un tiempo negativo indica que la animación está inactiva.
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

        private static Personaje leer(String[] campos, int desde) {
            float resistencia = numero(campos[desde + 6]);
            int cargasEscudo = Integer.parseInt(campos[desde + 7]);
            if (resistencia < 0f || resistencia > 100f || cargasEscudo < 0 || cargasEscudo > MAX_CARGAS_ESCUDO) {
                throw new IllegalArgumentException();
            }
            return new Personaje(numero(campos[desde]), numero(campos[desde + 1]), numero(campos[desde + 2]),
                numero(campos[desde + 3]), numero(campos[desde + 4]), Integer.parseInt(campos[desde + 5]),
                resistencia, cargasEscudo);
        }

        private static float numero(String campo) {
            float valor = Float.parseFloat(campo);
            if (!Float.isFinite(valor)) throw new IllegalArgumentException();
            return valor;
        }
    }
}
