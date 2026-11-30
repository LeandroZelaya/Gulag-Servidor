package com.zelaya.gulag.red;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.zelaya.gulag.elementos.Obstaculos;
import com.zelaya.gulag.entidades.Jugador;

final class Partida {
    private final Obstaculos obstaculos;
    private final Jugador[] jugadores = new Jugador[2];
    private final int[] vidas = new int[2];
    private final int[] cargasEscudo = new int[2];
    private final int[] bonificaciones = new int[EstadoPartida.CANTIDAD_CELDAS];
    private final Rectangle hitboxBonificacion = new Rectangle();
    private final int[] victorias = new int[2];
    private final int[] recogidas = new int[2];
    private final int[] ataques = new int[2];
    private final float[] tiempoDesdeAtaque = new float[2];
    private final boolean[] listos = new boolean[2];
    private int ronda = 1;
    private int resultadoRonda;
    private double tiempoRestante;
    private int proximaBonificacion;

    Partida(Obstaculos obstaculos) {
        this.obstaculos = obstaculos;
        prepararRonda();
    }

    private void prepararRonda() {
        jugadores[0] = new Jugador(obstaculos, 16f, 144f);
        jugadores[1] = new Jugador(obstaculos, 592f, 144f);
        jugadores[1].orientarHacia(0f, 160f);
        resultadoRonda = EstadoPartida.EN_CURSO;
        tiempoRestante = 60.0;
        proximaBonificacion = 50;
        for (int celda = 0; celda < bonificaciones.length; celda++) {
            bonificaciones[celda] = EstadoPartida.SIN_BONIFICACION;
        }
        for (int i = 0; i < jugadores.length; i++) {
            vidas[i] = 100;
            cargasEscudo[i] = 0;
            recogidas[i] = 0;
            ataques[i] = 0;
            tiempoDesdeAtaque[i] = 0.4f;
            listos[i] = false;
        }
    }

    void actualizar(float delta, EntradaJugador entrada1, EntradaJugador entrada2) {
        EntradaJugador primera = entrada1.ronda == ronda ? entrada1 : EntradaJugador.NEUTRA;
        EntradaJugador segunda = entrada2.ronda == ronda ? entrada2 : EntradaJugador.NEUTRA;
        if (resultadoRonda != EstadoPartida.EN_CURSO) {
            if (victorias[0] >= 3 || victorias[1] >= 3) return;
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
            proximaBonificacion -= 10;
        }
    }

    private void actualizarJugador(int lugar, float delta, EntradaJugador entrada) {
        Jugador jugador = jugadores[lugar];
        Jugador rival = jugadores[1 - lugar];
        jugador.actualizar(delta, entrada, rival.getHitbox());
        if (entrada.tiene(EntradaJugador.APUNTAR)) jugador.orientarHacia(entrada.objetivoX, entrada.objetivoY);
        if (entrada.recogidas > recogidas[lugar]) {
            recogidas[lugar] = entrada.recogidas;
            recogerBonificacion(lugar);
        }
        tiempoDesdeAtaque[lugar] += delta;
    }

    private void atacar(int lugar, EntradaJugador entrada) {
        if (entrada.ataques <= ataques[lugar]) return;
        ataques[lugar] = entrada.ataques;
        if (tiempoDesdeAtaque[lugar] < 0.4f) return;

        tiempoDesdeAtaque[lugar] = 0f;
        jugadores[lugar].iniciarAtaque();
        int rival = 1 - lugar;
        if (!jugadores[lugar].getBounds().overlaps(jugadores[rival].getBounds())) return;
        if (cargasEscudo[rival] > 0) {
            cargasEscudo[rival]--;
            return;
        }
        vidas[rival] = Math.max(0, vidas[rival] - 20);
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
        int lado = EstadoPartida.LADO_BONIFICACION;
        for (int celda = 0; celda < bonificaciones.length; celda++) {
            int tipo = bonificaciones[celda];
            if (tipo == EstadoPartida.SIN_BONIFICACION) continue;

            hitboxBonificacion.set(EstadoPartida.xCelda(celda), EstadoPartida.yCelda(celda), lado, lado);
            if (!jugador.getHitbox().overlaps(hitboxBonificacion)) continue;

            if (tipo == EstadoPartida.BOTIQUIN) {
                vidas[lugar] = Math.min(100, vidas[lugar] + 25);
            } else {
                cargasEscudo[lugar] = EstadoPartida.MAX_CARGAS_ESCUDO;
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
