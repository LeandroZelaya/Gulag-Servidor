package com.zelaya.gulag.elementos;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.zelaya.gulag.utiles.Render;

public class Texto {
    private final BitmapFont fuente;
    private final boolean fuentePropia;
    private final Color color = new Color(Color.WHITE);
    private final GlyphLayout medidas = new GlyphLayout();
    private int x = 0;
    private int y = 0;
    private String texto = "";

    private Texto(String rutaFuente, int dimension, Color color) {
        fuente = crearFuente(rutaFuente, dimension, color);
        fuentePropia = true;
    }

    // La pantalla libera la fuente compartida al cerrarse.
    public Texto(BitmapFont fuente) {
        this.fuente = fuente;
        fuentePropia = false;
    }

    public static Texto centrado(String ruta, String contenido, int tamano, Color color, int centroX, int y) {
        return centrar(new Texto(ruta, tamano, color), contenido, centroX, y);
    }

    private static Texto centrar(Texto texto, String contenido, int centroX, int y) {
        texto.setTexto(contenido);
        texto.setPosition((int) (centroX - texto.getAncho() / 2), y);
        return texto;
    }

    private static BitmapFont crearFuente(String rutaFuente, int dimension, Color color) {
        FreeTypeFontGenerator generador =
            new FreeTypeFontGenerator(Gdx.files.internal(rutaFuente));

        FreeTypeFontGenerator.FreeTypeFontParameter parametros =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parametros.size = dimension;
        parametros.color = color;

        parametros.shadowColor = Color.BLACK;
        parametros.shadowOffsetX = 3;
        parametros.shadowOffsetY = 1;

        try {
            return generador.generateFont(parametros);
        } finally {
            generador.dispose();
        }
    }

    public void dibujar() {
        fuente.setColor(color);
        fuente.draw(Render.batch, texto, x, y);
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
        medidas.setText(fuente, texto);
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public float getAncho() {
        return medidas.width;
    }

    public boolean contiene(float mouseX, float mouseY) {
        return mouseX >= x - 8 && mouseX <= x + medidas.width + 8
            && mouseY >= y - medidas.height - 8 && mouseY <= y + 8;
    }

    public void dispose() {
        if (fuentePropia) fuente.dispose();
    }

    public void setColor(Color color) {
        this.color.set(color);
    }
}
