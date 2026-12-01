package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Navegable;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.red.EstadoPartida;
import com.zelaya.gulag.red.Servidor;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

/** Muestra quién está conectado, la ronda y el marcador. */
public class PantallaServidor extends ScreenAdapter {
    private final Navegable navegacion;
    private final Servidor servidor;
    private final FitViewport viewport = new FitViewport(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA, new OrthographicCamera());
    private final Vector3 raton = new Vector3();
    private final Imagen fondo = new Imagen(Recursos.FONDO_MENU);
    private final Texto titulo = Texto.centrado(Recursos.FUENTE_MENU, "Servidor activo", 72, Color.RED, Config.ANCHO_PANTALLA / 2, 625);
    private final Texto detener = Texto.centrado(Recursos.FUENTE_MENU, "Detener servidor", 42, Color.WHITE, Config.ANCHO_PANTALLA / 2, 115);
    private final BitmapFont fuente = new BitmapFont();
    private final Texto jugador1 = new Texto(fuente);
    private final Texto jugador2 = new Texto(fuente);
    private final Texto cantidad = new Texto(fuente);
    private final Texto estadoPartida = new Texto(fuente);
    private final Texto ronda = new Texto(fuente);
    private final Texto marcador = new Texto(fuente);

    public PantallaServidor(Navegable navegacion, Servidor servidor) {
        this.navegacion = navegacion;
        this.servidor = servidor;
        fondo.setSize(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        fondo.setTransparencia(0.35f);
        fuente.getData().setScale(2f);
    }

    @Override
    public void render(float delta) {
        if (!servidor.estaActivo()) {
            String error = servidor.getError();
            navegacion.mostrarErrorServidor(error == null ? "El servidor UDP se cerró." : error);
            return;
        }

        // Ubica el mouse en el menú aunque haya bandas alrededor de la imagen.
        viewport.unproject(raton.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
        boolean sobreDetener = detener.contiene(raton.x, raton.y);
        detener.setColor(sobreDetener ? Color.YELLOW : Color.WHITE);
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)
            || (sobreDetener && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT))) {
            navegacion.detenerServidor();
            return;
        }

        actualizarInformacion();
        dibujar();
    }

    private void actualizarInformacion() {
        boolean conectado1;
        boolean conectado2;
        int total;
        EstadoPartida estado;
        // Se leen los datos juntos para que todos correspondan al mismo momento.
        synchronized (servidor) {
            conectado1 = servidor.estaJugadorConectado(1);
            conectado2 = servidor.estaJugadorConectado(2);
            total = servidor.getCantidadJugadores();
            estado = servidor.getEstado();
        }

        centrar(jugador1, "Jugador 1: " + estadoConexion(conectado1), 488);
        centrar(jugador2, "Jugador 2: " + estadoConexion(conectado2), 446);
        centrar(cantidad, "Jugadores conectados: " + total + " / 2", 404);
        centrar(estadoPartida, "Estado de la partida: " + describirPartida(estado), 320);
        centrar(ronda, "Ronda actual: " + (estado == null ? "-" : estado.ronda), 278);
        centrar(marcador, "Marcador (J1 - J2): " + (estado == null ? "0 - 0" : estado.victorias1 + " - " + estado.victorias2), 236);
    }

    private String estadoConexion(boolean conectado) {
        return conectado ? "conectado" : "esperando";
    }

    private String describirPartida(EstadoPartida estado) {
        if (estado == null) return "esperando jugadores";
        if (estado.termino()) return "partida finalizada";
        if (estado.resultadoRonda == EstadoPartida.EMPATE) return "empate, esperando jugadores";
        if (estado.rondaFinalizada()) return "entre rondas";
        return "partida en curso";
    }

    private void centrar(Texto texto, String contenido, int y) {
        if (contenido.equals(texto.getTexto())) return;
        texto.setTexto(contenido);
        texto.setPosition((int) ((Config.ANCHO_PANTALLA - texto.getAncho()) / 2f), y);
    }

    private void dibujar() {
        Render.limpiarPantalla(0.10f, 0.10f, 0.12f);
        viewport.apply();
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        titulo.dibujar();
        jugador1.dibujar();
        jugador2.dibujar();
        cantidad.dibujar();
        estadoPartida.dibujar();
        ronda.dibujar();
        marcador.dibujar();
        detener.dibujar();
        Render.batch.end();
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        fondo.dispose();
        titulo.dispose();
        detener.dispose();
        fuente.dispose();
    }
}
