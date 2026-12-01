package com.zelaya.gulag.elementos;

import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;

/** Lee del mapa las zonas que bloquean el paso. */
public class Mapa {
    private final TiledMap mapa;
    private final Obstaculos obstaculos;

    public Mapa(String ruta) {
        mapa = new TmxMapLoader().load(ruta);

        MapProperties propiedades = mapa.getProperties();
        int anchoMapa = propiedades.get("width", Integer.class)
            * propiedades.get("tilewidth", Integer.class);
        int altoMapa = propiedades.get("height", Integer.class)
            * propiedades.get("tileheight", Integer.class);
        obstaculos = new Obstaculos(anchoMapa, altoMapa);
        cargarObstaculos(ruta);
    }

    private void cargarObstaculos(String ruta) {
        MapLayer colisiones = mapa.getLayers().get("colisiones");
        if (colisiones == null) {
            mapa.dispose();
            throw new IllegalStateException("Falta la capa 'colisiones' en el mapa: " + ruta);
        }

        for (MapObject objeto : colisiones.getObjects()) {
            if (objeto instanceof RectangleMapObject) {
                RectangleMapObject rectangulo = (RectangleMapObject) objeto;
                // LibGDX ya adapta la coordenada Y del mapa de Tiled.
                obstaculos.agregar(rectangulo.getRectangle());
            }
        }
    }

    public Obstaculos getObstaculos() {
        return obstaculos;
    }

    public void dispose() {
        mapa.dispose();
    }
}
