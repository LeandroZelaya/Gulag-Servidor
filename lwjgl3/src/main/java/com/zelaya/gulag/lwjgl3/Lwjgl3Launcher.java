package com.zelaya.gulag.lwjgl3;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.zelaya.gulag.Main;
import com.zelaya.gulag.utiles.Config;

public class Lwjgl3Launcher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration configuracion = new Lwjgl3ApplicationConfiguration();
        configuracion.setTitle("Gulag - Servidor");
        configuracion.setWindowedMode(Config.ANCHO, Config.ALTO);
        configuracion.setResizable(false);
        configuracion.useVsync(true);
        configuracion.setForegroundFPS(30);
        configuracion.setWindowIcon("libgdx.png");
        new Lwjgl3Application(new Main(), configuracion);
    }
}
