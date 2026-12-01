package com.zelaya.gulag.red;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.zelaya.gulag.elementos.Obstaculos;
import com.zelaya.gulag.entidades.Jugador;
import com.zelaya.gulag.utiles.Config;

/** Aplica las reglas y lleva la cuenta de las rondas. */
final class Partida {
    private static final int CANTIDAD_JUGADORES = 2;

    private final Obstaculos obstaculos;
    private final Jugador[] jugadores = new Jugador[CANTIDAD_JUGADORES];
    private final int[] vidas = new int[CANTIDAD_JUGADORES];
    private final int[] cargasEscudo = new int[CANTIDAD_JUGADORES];
    private final int[] bonificaciones = new int[EstadoPartida.CANTIDAD_CELDAS];
    private final Rectangle rectanguloBonificacion = new Rectangle();
    private final int[] victorias = new int[CANTIDAD_JUGADORES];
    private final int[] recogidas = new int[CANTIDAD_JUGADORES];
    private final int[] ataques = new int[CANTIDAD_JUGADORES];
    private final float[] tiempoDesdeAtaque = new float[CANTIDAD_JUGADORES];
    private final boolean[] listos = new boolean[CANTIDAD_JUGADORES];
    private int ronda = 1;
    private int resultadoRonda;
    private double tiempoRestante;
    private int proximaBonificacion;

    Partida(Obstaculos obstaculos) {
        this.obstaculos = obstaculos;
        prepararRonda();
    }

    private void prepararRonda() {
        jugadores[0] = new Jugador(obstaculos,
            Config.POSICION_INICIAL_JUGADOR_1_X, Config.POSICION_INICIAL_JUGADOR_1_Y);
        jugadores[1] = new Jugador(obstaculos,
            Config.POSICION_INICIAL_JUGADOR_2_X, Config.POSICION_INICIAL_JUGADOR_2_Y);
        jugadores[1].orientarHacia(Config.OBJETIVO_INICIAL_JUGADOR_2_X, Config.OBJETIVO_INICIAL_JUGADOR_2_Y);
        resultadoRonda = EstadoPartida.EN_CURSO;
        tiempoRestante = Config.DURACION_RONDA_SEGUNDOS;
        proximaBonificacion = Config.DURACION_RONDA_SEGUNDOS - Config.INTERVALO_BONIFICACIONES_SEGUNDOS;
        for (int celda = 0; celda < bonificaciones.length; celda++) {
            bonificaciones[celda] = EstadoPartida.SIN_BONIFICACION;
        }
        for (int i = 0; i < jugadores.length; i++) {
            vidas[i] = Config.VIDA_MAXIMA;
            cargasEscudo[i] = 0;
            recogidas[i] = 0;
            ataques[i] = 0;
            tiempoDesdeAtaque[i] = Config.INTERVALO_ATAQUES_SEGUNDOS;
            listos[i] = false;
        }
    }

    void actualizar(float delta, EntradaJugador entrada1, EntradaJugador entrada2) {
        EntradaJugador primera = entrada1.ronda == ronda ? entrada1 : EntradaJugador.NEUTRA;
        EntradaJugador segunda = entrada2.ronda == ronda ? entrada2 : EntradaJugador.NEUTRA;
        if (resultadoRonda != EstadoPartida.EN_CURSO) {
            if (victorias[0] >= Config.VICTORIAS_PARA_GANAR
                || victorias[1] >= Config.VICTORIAS_PARA_GANAR) return;
            if (primera.tiene(EntradaJugador.CONTINUAR)) listos[0] = true;
            if (segunda.tiene(EntradaJugador.CONTINUAR)) listos[1] = true;
            if (listos[0] && listos[1]) {
                ronda++;
                prepararRonda();
            }
            return;
        }

        actualizarJugador(0, delta, primera);
        actualizarJugador(1, delta, segunda);
        atacar(0, primera);
        if (resultadoRonda == EstadoPartida.EN_CURSO) atacar(1, segunda);

        tiempoRestante = Math.max(0.0, tiempoRestante - delta);
        if (resultadoRonda != EstadoPartida.EN_CURSO) return;
        if (tiempoRestante == 0.0) {
            if (vidas[0] == vidas[1]) {
                resultadoRonda = EstadoPartida.EMPATE;
            } else {
                finalizarRonda(vidas[0] > vidas[1] ? 0 : 1);
            }
        } else if (tiempoRestante <= proximaBonificacion) {
            aparecerBonificacion();
            proximaBonificacion -= Config.INTERVALO_BONIFICACIONES_SEGUNDOS;
        }
    }

    private void actualizarJugador(int lugar, float delta, EntradaJugador entrada) {
        Jugador jugador = jugadores[lugar];
        Jugador rival = jugadores[1 - lugar];
        jugador.actualizar(delta, entrada, rival.getRectanguloFisico());
        if (entrada.tiene(EntradaJugador.APUNTAR)) jugador.orientarHacia(entrada.objetivoX, entrada.objetivoY);
        if (entrada.recogidas > recogidas[lugar]) {
            recogidas[lugar] = entrada.recogidas;
            recogerBonificacion(lugar);
        }
        tiempoDesdeAtaque[lugar] += delta;
    }

    private void atacar(int lugar, EntradaJugador entrada) {
        // El contador evita aplicar dos veces el mismo ataque.
        if (entrada.ataques <= ataques[lugar]) return;
        ataques[lugar] = entrada.ataques;
        if (tiempoDesdeAtaque[lugar] < Config.INTERVALO_ATAQUES_SEGUNDOS) return;

        tiempoDesdeAtaque[lugar] = 0f;
        jugadores[lugar].iniciarAtaque();
        int rival = 1 - lugar;
        // Para el ataque se usa el rectángulo del dibujo, que es más grande que el de movimiento.
        if (!jugadores[lugar].getLimitesGraficos().overlaps(jugadores[rival].getLimitesGraficos())) return;
        if (cargasEscudo[rival] > 0) {
            cargasEscudo[rival]--;
            return;
        }
        vidas[rival] = Math.max(0, vidas[rival] - Config.DANO_ATAQUE);
        if (vidas[rival] == 0) finalizarRonda(lugar);
    }

    private void aparecerBonificacion() {
        int[] libres = new int[bonificaciones.length];
        int cantidad = 0;
        for (int celda = 0; celda < bonificaciones.length; celda++) {
            if (bonificaciones[celda] == EstadoPartida.SIN_BONIFICACION) {
                libres[cantidad++] = celda;
            }
        }
        if (cantidad > 0) {
            int celda = libres[MathUtils.random(cantidad - 1)];
            bonificaciones[celda] = MathUtils.random(EstadoPartida.BOTIQUIN, EstadoPartida.ESCUDO);
        }
    }

    private void recogerBonificacion(int lugar) {
        Jugador jugador = jugadores[lugar];
        int lado = Config.LADO_BONIFICACION;
        for (int celda = 0; celda < bonificaciones.length; celda++) {
            int tipo = bonificaciones[celda];
            if (tipo == EstadoPartida.SIN_BONIFICACION) continue;

            rectanguloBonificacion.set(EstadoPartida.xCelda(celda), EstadoPartida.yCelda(celda), lado, lado);
            if (!jugador.getRectanguloFisico().overlaps(rectanguloBonificacion)) continue;

            if (tipo == EstadoPartida.BOTIQUIN) {
                vidas[lugar] = Math.min(Config.VIDA_MAXIMA, vidas[lugar] + Config.CURACION_BOTIQUIN);
            } else {
                cargasEscudo[lugar] = Config.CARGAS_MAXIMAS_ESCUDO;
            }
            bonificaciones[celda] = EstadoPartida.SIN_BONIFICACION;
            return;
        }
    }

    private void finalizarRonda(int lugar) {
        victorias[lugar]++;
        resultadoRonda = lugar + 1;
    }

    EstadoPartida estado(long revision, long secuencia) {
        return new EstadoPartida(revision, secuencia, ronda, resultadoRonda, victorias[0], victorias[1],
            jugadores[0].obtenerEstado(vidas[0], cargasEscudo[0]),
            jugadores[1].obtenerEstado(vidas[1], cargasEscudo[1]),
            (int) Math.ceil(tiempoRestante), bonificaciones);
    }
}
