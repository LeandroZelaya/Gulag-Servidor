package com.zelaya.gulag.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.utiles.Config;

/** Abre la aplicación en una ventana. */
public class Lwjgl3Launcher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracion = new Lwjgl3ApplicationConfiguration();
        configuracion.setTitle("Gulag - Servidor");
        configuracion.setWindowedMode(Config.ANCHO_PANTALLA, Config.ALTO_PANTALLA);
        configuracion.setResizable(false);
        configuracion.useVsync(true);
        configuracion.setForegroundFPS(Config.FPS_PRIMER_PLANO);
        configuracion.setWindowIcon("libgdx.png");
        new Lwjgl3Application(new Main(), configuracion);
    }
}
