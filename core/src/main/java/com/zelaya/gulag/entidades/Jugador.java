package com.zelaya.gulag.entidades;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;

import com.zelaya.gulag.elementos.Obstaculos;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.red.EntradaJugador;

public class Jugador {

    private float x;
    private float y;
    private float angulo;

    private final float velocidad = 150f;
    private float resistencia = 100f;
    private boolean corriendo;
    private boolean carreraBloqueada;
    private static final float DURACION_ATAQUE = 7 * 0.05f;

    private final float ancho = 32f;
    private final float alto = 32f;

    private float tiempoAnimacionPiernas = 0f;
    private float tiempoAnimacionAtaque = 0f;

    private boolean moviendose = false;
    private boolean atacando = false;



    private final Obstaculos obstaculos;

    private final Rectangle hitbox;

    private final float anchoHitbox = 12f;
    private final float altoHitbox = 12f;

    private final float offsetHitboxX = 10f;
    private final float offsetHitboxY = 10f;

    public Jugador(Obstaculos obstaculos, float x, float y) {
        this.obstaculos = obstaculos;
        this.x = x;
        this.y = y;

        hitbox = new Rectangle(0f, 0f, anchoHitbox, altoHitbox);
        actualizarHitbox();
    }

    public void actualizar(
        float delta, EntradaJugador entrada, Rectangle hitboxRival
    ) {
        float movimientoX = entrada.movimientoX();
        float movimientoY = entrada.movimientoY();
        moviendose = movimientoX != 0f || movimientoY != 0f;
        actualizarResistencia(delta, entrada);
        if (moviendose) {
            tiempoAnimacionPiernas += corriendo ? delta * 1.5f : delta;
        } else {
            tiempoAnimacionPiernas = 0f;
        }

        mover(movimientoX, movimientoY, delta, corriendo ? velocidad * 1.5f : velocidad, hitboxRival);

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
        boolean shiftPresionado = entrada.tiene(EntradaJugador.CORRER);
        boolean quiereCorrer = shiftPresionado && moviendose;
        if (corriendo && !quiereCorrer) carreraBloqueada = true;

        corriendo = quiereCorrer && !carreraBloqueada;
        if (corriendo) {
            resistencia = Math.max(0f, resistencia - 25f * delta);
            if (resistencia == 0f) carreraBloqueada = true;
        } else {
            resistencia = Math.min(100f, resistencia + 10f * delta);
            // APUNTAR distingue una entrada del juego de una entrada neutra por pausa.
            if (resistencia == 100f && !shiftPresionado && entrada.tiene(EntradaJugador.APUNTAR)) {
                carreraBloqueada = false;
            }
        }
    }

    private void mover(float direccionX, float direccionY, float delta, float velocidad, Rectangle hitboxRival) {
        if (direccionX == 0f && direccionY == 0f) {
            return;
        }

        float longitud = (float) Math.sqrt(direccionX * direccionX + direccionY * direccionY);
        float desplazamientoX = direccionX / longitud * velocidad * delta;
        float desplazamientoY = direccionY / longitud * velocidad * delta;

        // Dividir los desplazamientos largos evita saltar por encima de la otra hitbox.
        float distanciaMayor = Math.max(Math.abs(desplazamientoX), Math.abs(desplazamientoY));
        float ladoMenorHitbox = Math.min(anchoHitbox, altoHitbox);
        int pasos = Math.max(1, (int) Math.ceil(distanciaMayor / ladoMenorHitbox));
        float pasoX = desplazamientoX / pasos;
        float pasoY = desplazamientoY / pasos;

        for (int paso = 0; paso < pasos; paso++) {
            float xAnterior = x;
            x += pasoX;
            actualizarHitbox();
            if (hayColision(hitboxRival)) {
                x = xAnterior;
                actualizarHitbox();
            }

            float yAnterior = y;
            y += pasoY;
            actualizarHitbox();
            if (hayColision(hitboxRival)) {
                y = yAnterior;
                actualizarHitbox();
            }
        }
    }

    private boolean hayColision(Rectangle hitboxRival) {
        return obstaculos.hayColision(hitbox) || hitbox.overlaps(hitboxRival);
    }

    private void actualizarHitbox() {
        hitbox.setPosition(x + offsetHitboxX, y + offsetHitboxY);
    }

    public void orientarHacia(float objetivoX, float objetivoY) {
        float dx = objetivoX - (x + ancho / 2f);
        float dy = objetivoY - (y + alto / 2f);
        angulo = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
    }

    public EstadoPartida.Personaje obtenerEstado(int vida, int cargasEscudo) {
        return new EstadoPartida.Personaje(x, y, angulo, moviendose ? tiempoAnimacionPiernas : -1f,
            atacando ? tiempoAnimacionAtaque : -1f, vida, resistencia, cargasEscudo);
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public boolean estaAtacando() {
        return atacando;
    }

    public boolean estaMoviendose() {
        return moviendose;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, 32, 32);
    }
}
