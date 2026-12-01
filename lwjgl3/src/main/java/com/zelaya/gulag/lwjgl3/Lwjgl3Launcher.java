package com.zelaya.gulag.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.utiles.Config;

/** Abre la aplicación en una ventana. */
public class Lwjgl3Launcher {
    private static final int FPS_PRIMER_PLANO = 30;

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracion = new Lwjgl3ApplicationConfiguration();
        configuracion.setTitle("Gulag - Servidor");
        configuracion.setWindowedMode(Config.ANCHO, Config.ALTO);
        configuracion.setResizable(false);
        configuracion.useVsync(true);
        configuracion.setForegroundFPS(FPS_PRIMER_PLANO);
        configuracion.setWindowIcon("libgdx.png");
        new Lwjgl3Application(new Main(), configuracion);
    }
}
