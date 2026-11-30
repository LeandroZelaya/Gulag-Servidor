package com.zelaya.gulag.elementos;

import com.badlogic.gdx.math.Rectangle;
import java.util.ArrayList;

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

    public boolean hayColision(Rectangle hitbox) {
        if (hitbox.x < 0 || hitbox.y < 0
            || hitbox.x + hitbox.width > anchoMapa
            || hitbox.y + hitbox.height > altoMapa) {
            return true;
        }

        for (int i = 0; i < obstaculos.size(); i++) {
            if (hitbox.overlaps(obstaculos.get(i))) {
                return true;
            }
        }

        return false;
    }
}
