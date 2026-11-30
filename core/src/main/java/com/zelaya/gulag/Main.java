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

public class Main extends Game {
    private Servidor servidor;
    private PantallaMenuServidor menu;
    private PantallaServidor pantallaServidor;

    @Override
    public void create() {
        Render.batch = new SpriteBatch();
        menu = new PantallaMenuServidor(this);
        pantallaServidor = new PantallaServidor(this);
        setScreen(menu);
    }

    public void iniciarServidor() throws SocketException {
        servidor = crearServidor();
        servidor.iniciar();
        setScreen(pantallaServidor);
    }

    private Servidor crearServidor() throws SocketException {
        Mapa mapa = new Mapa(Recursos.MAPA);
        try {
            return new Servidor(ProtocoloRed.PUERTO_PREDETERMINADO, mapa.getObstaculos());
        } finally {
            mapa.dispose();
        }
    }

    public Servidor getServidor() {
        return servidor;
    }

    public void detenerServidor() {
        cerrarServidor();
        setScreen(menu);
    }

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

    @Override
    public void dispose() {
        cerrarServidor();
        super.dispose();
        menu.dispose();
        pantallaServidor.dispose();
        Render.batch.dispose();
    }
}
