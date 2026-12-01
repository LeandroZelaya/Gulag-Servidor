package com.zelaya.gulag.elementos;

import com.badlogic.gdx.math.Rectangle;

import java.util.ArrayList;

/** Comprueba las colisiones con los obstáculos y los límites del mapa. */
public class Obstaculos {
    private final ArrayList<Rectangle> obstaculos = new ArrayList<>();
    private final float anchoMapa;
    private final float altoMapa;

    public Obstaculos(float anchoMapa, float altoMapa) {
        this.anchoMapa = anchoMapa;
        this.altoMapa = altoMapa;
    }

    public void agregar(Rectangle obstaculo) {
        obstaculos.add(obstaculo);
    }

    public boolean hayColision(Rectangle rectanguloFisico) {
        if (rectanguloFisico.x < 0 || rectanguloFisico.y < 0
            || rectanguloFisico.x + rectanguloFisico.width > anchoMapa
            || rectanguloFisico.y + rectanguloFisico.height > altoMapa) {
            return true;
        }

        for (int i = 0; i < obstaculos.size(); i++) {
            if (rectanguloFisico.overlaps(obstaculos.get(i))) {
                return true;
            }
        }

        return false;
    }
}
