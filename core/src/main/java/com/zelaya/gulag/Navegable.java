package com.zelaya.gulag;

import java.net.SocketException;

/** Indica qué cambios de pantalla se pueden pedir. */
public interface Navegable {
    void iniciarServidor() throws SocketException;
    void detenerServidor();
    void mostrarErrorServidor(String error);
}
