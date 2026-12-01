package com.zelaya.gulag;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.zelaya.gulag.elementos.Mapa;
import com.zelaya.gulag.pantallas.PantallaMenuServidor;
import com.zelaya.gulag.pantallas.PantallaServidor;
import com.zelaya.gulag.red.ProtocoloRed;
import com.zelaya.gulag.red.Servidor;
import com.zelaya.gulag.utiles.Recursos;
import com.zelaya.gulag.utiles.Render;

import java.net.SocketException;

/** Abre las pantallas y administra los recursos que usan. */
public class Main extends Game implements Navegable {
    private Servidor servidor;
    private PantallaMenuServidor menu;
    private PantallaServidor pantallaServidor;

    @Override
    public void create() {
        Render.batch = new SpriteBatch();
        menu = new PantallaMenuServidor(this);
        setScreen(menu);
    }

    @Override
    public void iniciarServidor() throws SocketException {
        servidor = crearServidor();
        pantallaServidor = new PantallaServidor(this, servidor);
        servidor.iniciar();
        setScreen(pantallaServidor);
    }

    // El servidor guarda los obstáculos aunque se cierre el mapa.
    private Servidor crearServidor() throws SocketException {
        Mapa mapa = new Mapa(Recursos.MAPA);
        try {
            return new Servidor(ProtocoloRed.PUERTO_PREDETERMINADO, mapa.getObstaculos());
        } finally {
            mapa.dispose();
        }
    }

    @Override
    public void detenerServidor() {
        cerrarServidor();
        setScreen(menu);
        liberarPantallaServidor();
    }

    @Override
    public void mostrarErrorServidor(String error) {
        menu.mostrarError(error);
        detenerServidor();
    }

    private void cerrarServidor() {
        if (servidor != null) {
            servidor.cerrar();
            servidor = null;
        }
    }

    private void liberarPantallaServidor() {
        if (pantallaServidor != null) {
            pantallaServidor.dispose();
            pantallaServidor = null;
        }
    }

    @Override
    public void dispose() {
        cerrarServidor();
        setScreen(null);
        liberarPantallaServidor();
        menu.dispose();
        Render.batch.dispose();
    }
}
