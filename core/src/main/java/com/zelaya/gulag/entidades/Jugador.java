package com.zelaya.gulag.entidades;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.zelaya.gulag.elementos.Obstaculos;
import com.zelaya.gulag.red.EntradaJugador;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.utiles.Config;

/** Actualiza la posición, la resistencia y la animación del jugador. */
public class Jugador {
    private static final float VELOCIDAD_BASE = 150f;
    private static final float FACTOR_CARRERA = 1.5f;
    private static final float CONSUMO_RESISTENCIA_POR_SEGUNDO = 25f;
    private static final float RECUPERACION_RESISTENCIA_POR_SEGUNDO = 10f;
    private static final float DURACION_ATAQUE = Config.CANTIDAD_FOTOGRAMAS_ATAQUE * Config.DURACION_FOTOGRAMA_ATAQUE;
    private static final float ANCHO_RECTANGULO_FISICO = 12f;
    private static final float ALTO_RECTANGULO_FISICO = 12f;
    private static final float DESPLAZAMIENTO_RECTANGULO_FISICO_X = 10f;
    private static final float DESPLAZAMIENTO_RECTANGULO_FISICO_Y = 10f;

    private final Obstaculos obstaculos;
    private final Rectangle rectanguloFisico;
    private final Rectangle limitesGraficos;
    private float x;
    private float y;
    private float angulo;

    private float resistencia = EstadoPartida.RESISTENCIA_MAXIMA;
    private boolean corriendo;
    private boolean carreraBloqueada;

    private boolean moviendose;
    private boolean atacando;
    private float tiempoAnimacionPiernas;
    private float tiempoAnimacionAtaque;

    public Jugador(Obstaculos obstaculos, float x, float y) {
        this.obstaculos = obstaculos;
        this.x = x;
        this.y = y;
        limitesGraficos = new Rectangle(x, y, Config.ANCHO_GRAFICO_JUGADOR, Config.ALTO_GRAFICO_JUGADOR);

        rectanguloFisico = new Rectangle(0f, 0f, ANCHO_RECTANGULO_FISICO, ALTO_RECTANGULO_FISICO);
        actualizarRectanguloFisico();
    }

    public void actualizar(float delta, EntradaJugador entrada, Rectangle rectanguloFisicoRival) {
        float movimientoX = entrada.movimientoX();
        float movimientoY = entrada.movimientoY();
        moviendose = movimientoX != 0f || movimientoY != 0f;
        actualizarResistencia(delta, entrada);
        if (moviendose) {
            tiempoAnimacionPiernas += corriendo ? delta * FACTOR_CARRERA : delta;
        } else {
            tiempoAnimacionPiernas = 0f;
        }

        float velocidad = corriendo ? VELOCIDAD_BASE * FACTOR_CARRERA : VELOCIDAD_BASE;
        mover(movimientoX, movimientoY, delta, velocidad, rectanguloFisicoRival);

        if (atacando) {
            tiempoAnimacionAtaque += delta;
            if (tiempoAnimacionAtaque >= DURACION_ATAQUE) {
                atacando = false;
                tiempoAnimacionAtaque = 0f;
            }
        }
    }

    public void iniciarAtaque() {
        atacando = true;
        tiempoAnimacionAtaque = 0f;
    }

    private void actualizarResistencia(float delta, EntradaJugador entrada) {
        boolean teclaCarreraPresionada = entrada.tiene(EntradaJugador.CORRER);
        boolean quiereCorrer = teclaCarreraPresionada && moviendose;
        if (corriendo && !quiereCorrer) carreraBloqueada = true;

        corriendo = quiereCorrer && !carreraBloqueada;
        if (corriendo) {
            resistencia = Math.max(0f, resistencia - CONSUMO_RESISTENCIA_POR_SEGUNDO * delta);
            if (resistencia == 0f) carreraBloqueada = true;
        } else {
            resistencia = Math.min(EstadoPartida.RESISTENCIA_MAXIMA, resistencia + RECUPERACION_RESISTENCIA_POR_SEGUNDO * delta);
            // Durante la pausa no se envía APUNTAR, así que la carrera sigue bloqueada.
            if (resistencia == EstadoPartida.RESISTENCIA_MAXIMA && !teclaCarreraPresionada && entrada.tiene(EntradaJugador.APUNTAR)) {
                carreraBloqueada = false;
            }
        }
    }

    private void mover(float direccionX, float direccionY, float delta, float velocidad, Rectangle rectanguloFisicoRival) {
        if (direccionX == 0f && direccionY == 0f) {
            return;
        }

        // Al normalizar la dirección, se mantiene la misma velocidad en diagonal.
        float longitud = (float) Math.sqrt(direccionX * direccionX + direccionY * direccionY);
        float desplazamientoX = direccionX / longitud * velocidad * delta;
        float desplazamientoY = direccionY / longitud * velocidad * delta;

        // Con 60 pasos por segundo, el avance máximo por eje es de 3,75 unidades.
        // Si una pared bloquea un eje, el jugador todavía puede avanzar por el otro.
        float xAnterior = x;
        x += desplazamientoX;
        actualizarRectanguloFisico();
        if (hayColision(rectanguloFisicoRival)) {
            x = xAnterior;
            actualizarRectanguloFisico();
        }

        float yAnterior = y;
        y += desplazamientoY;
        actualizarRectanguloFisico();
        if (hayColision(rectanguloFisicoRival)) {
            y = yAnterior;
            actualizarRectanguloFisico();
        }
        limitesGraficos.setPosition(x, y);
    }

    private boolean hayColision(Rectangle rectanguloFisicoRival) {
        return obstaculos.hayColision(rectanguloFisico) || rectanguloFisico.overlaps(rectanguloFisicoRival);
    }

    private void actualizarRectanguloFisico() {
        rectanguloFisico.setPosition(x + DESPLAZAMIENTO_RECTANGULO_FISICO_X, y + DESPLAZAMIENTO_RECTANGULO_FISICO_Y);
    }

    public void orientarHacia(float objetivoX, float objetivoY) {
        float dx = objetivoX - (x + Config.ANCHO_GRAFICO_JUGADOR / 2f);
        float dy = objetivoY - (y + Config.ALTO_GRAFICO_JUGADOR / 2f);
        angulo = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
    }

    public EstadoPartida.Personaje obtenerEstado(int vida, int cargasEscudo) {
        return new EstadoPartida.Personaje(x, y, angulo, moviendose ? tiempoAnimacionPiernas : -1f,
            atacando ? tiempoAnimacionAtaque : -1f, vida, resistencia, cargasEscudo);
    }

    public Rectangle getRectanguloFisico() {
        return rectanguloFisico;
    }

    public Rectangle getLimitesGraficos() {
        return limitesGraficos;
    }
}
