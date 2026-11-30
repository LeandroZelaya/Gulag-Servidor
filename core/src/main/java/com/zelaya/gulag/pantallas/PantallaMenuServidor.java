package com.zelaya.gulag.pantallas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.elementos.Imagen;
import com.zelaya.gulag.elementos.Texto;
import com.zelaya.gulag.utiles.Config;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

import java.net.SocketException;

public class PantallaMenuServidor extends ScreenAdapter {
    private final Main main;
    private final FitViewport viewport = new FitViewport(Config.ANCHO, Config.ALTO, new OrthographicCamera());
    private final Vector3 raton = new Vector3();
    private final Imagen fondo = new Imagen(Recursos.FONDOMENU);
    private final Texto titulo = Texto.centrado(Recursos.FUENTEMENU, "GULAG - SERVIDOR", 76, Color.RED, Config.ANCHO / 2, 625);
    private final Texto iniciar = Texto.centrado(Recursos.FUENTEMENU, "Iniciar servidor", 42, Color.WHITE, Config.ANCHO / 2, 415);
    private final Texto salir = Texto.centrado(Recursos.FUENTEMENU, "Salir", 42, Color.WHITE, Config.ANCHO / 2, 235);
    private final BitmapFont fuente = new BitmapFont();
    private final Texto estado = new Texto(fuente);
    private String error;

    public PantallaMenuServidor(Main main) {
        this.main = main;
        fondo.setSize(Config.ANCHO, Config.ALTO);
        fuente.getData().setScale(2f);
    }

    @Override
    public void render(float delta) {
        viewport.unproject(raton.set(Gdx.input.getX(), Gdx.input.getY(), 0f));
        boolean clic = Gdx.input.isButtonJustPressed(Input.Buttons.LEFT);
        if (seleccionada(salir) && clic) {
            Gdx.app.exit();
            return;
        }
        if (seleccionada(iniciar) && clic) {
            try {
                main.iniciarServidor();
                error = null;
                return;
            } catch (SocketException fallo) {
                error = "No se pudo abrir el puerto UDP.";
            }
        }
        Render.limpiarPantalla(0.15f, 0.15f, 0.2f);
        viewport.apply();
        Render.batch.setProjectionMatrix(viewport.getCamera().combined);
        Render.batch.begin();
        fondo.dibujar();
        titulo.dibujar();
        salir.dibujar();
        iniciar.dibujar();
        if (error != null) {
            estado.setTexto(error);
            estado.setPosition((int) ((Config.ANCHO - estado.getAncho()) / 2), 338);
            estado.dibujar();
        }
        Render.batch.end();
    }

    public void mostrarError(String error) {
        this.error = error;
    }

    private boolean seleccionada(Texto texto) {
        boolean encima = texto.contiene(raton.x, raton.y);
        texto.setColor(encima ? Color.YELLOW : Color.WHITE);
        return encima;
    }

    @Override
    public void resize(int ancho, int alto) {
        viewport.update(ancho, alto, true);
    }

    @Override
    public void dispose() {
        fondo.dispose();
        titulo.dispose();
        iniciar.dispose();
        salir.dispose();
        fuente.dispose();
    }
}
