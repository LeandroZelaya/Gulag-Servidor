package com.zelaya.gulag.red;

import com.zelaya.gulag.elementos.Obstaculos;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.concurrent.ThreadLocalRandom;

/** Recibe mensajes UDP y actualiza la partida en su propio hilo. */
public class Servidor {
    private static final int ACTUALIZACIONES_POR_SEGUNDO = 60;
    private static final long PASO_NANOS = 1_000_000_000L / ACTUALIZACIONES_POR_SEGUNDO;
    private static final float PASO_SEGUNDOS = 1f / ACTUALIZACIONES_POR_SEGUNDO;
    private static final long RETRASO_MAXIMO_SIMULACION_NANOS = 250_000_000L;

    private final DatagramSocket socket;
    private final SocketAddress[] clientes = new SocketAddress[2];
    private final long[] ultimaActividad = new long[2];
    private final boolean[] idConfirmado = new boolean[2];
    private final boolean[] inicioConfirmado = new boolean[2];
    private final EntradaJugador[] entradas = {EntradaJugador.NEUTRA, EntradaJugador.NEUTRA};
    private final long[] ultimaEntrada = new long[2];
    private final long[] secuenciaEntrada = new long[2];
    private final Thread hilo;
    private final Obstaculos obstaculos;
    // La pantalla lee el estado y los errores que deja el hilo del servidor.
    private volatile String error;
    private volatile EstadoPartida estado;
    private long revisionSala = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE / 2);
    private boolean partidaAnunciada;
    private Partida partida;
    private long siguientePaso;
    private long siguienteEstado;
    private long secuenciaEstado;

    public Servidor(int puerto, Obstaculos obstaculos) throws SocketException {
        this.obstaculos = obstaculos;
        socket = new DatagramSocket(puerto);
        hilo = new Thread(new Runnable() {
            @Override
            public void run() {
                recibirMensajes();
            }
        }, "servidor-gulag");
    }

    public void iniciar() {
        hilo.start();
    }

    private void recibirMensajes() {
        byte[] datos = new byte[ProtocoloRed.TAMANO_PAQUETE];
        DatagramPacket paquete = new DatagramPacket(datos, datos.length);
        long proximaRevision = 0;
        try {
            socket.setSoTimeout(ProtocoloRed.ESPERA_RECEPCION_MS);
            while (!socket.isClosed()) {
                try {
                    String mensaje = ProtocoloRed.recibir(socket, paquete);
                    procesar(mensaje, paquete.getSocketAddress());
                } catch (SocketTimeoutException tiempoAgotado) {
                    // La simulación avanza aunque no lleguen paquetes.
                }
                long ahora = System.currentTimeMillis();
                if (ahora >= proximaRevision) {
                    revisarClientes(ahora);
                    proximaRevision = ahora + ProtocoloRed.INTERVALO_MS;
                }
                actualizarPartida(System.nanoTime(), ahora);
            }
        } catch (IOException fallo) {
            if (!socket.isClosed()) error = "Error: se interrumpió el servidor UDP.";
        } finally {
            cerrar();
        }
    }

    private synchronized void procesar(String mensaje, SocketAddress origen) {
        if (socket.isClosed()) return;
        if (ProtocoloRed.BUSCAR_PARTIDA.equals(mensaje)) {
            enviar(origen, ProtocoloRed.PARTIDA_ENCONTRADA);
            return;
        }
        long ahora = System.currentTimeMillis();
        int lugar = buscarCliente(origen);
        if (ProtocoloRed.CONEXION.equals(mensaje)) {
            if (lugar == -1) lugar = registrar(origen);
            if (lugar != -1) {
                ultimaActividad[lugar] = ahora;
                enviar(origen, ProtocoloRed.IDENTIFICADOR + ";" + (lugar + 1));
            }
        } else if (lugar != -1) {
            if (ProtocoloRed.PONG.equals(mensaje)) {
                if (!idConfirmado[lugar]) {
                    idConfirmado[lugar] = true;
                    revisionSala++;
                }
                ultimaActividad[lugar] = ahora;
            } else if (partidaAnunciada && mensaje.equals(ProtocoloRed.CONFIRMACION_INICIO + ";" + revisionSala)) {
                inicioConfirmado[lugar] = true;
                ultimaActividad[lugar] = ahora;
            } else if (ProtocoloRed.DESCONEXION.equals(mensaje)) {
                quitarCliente(lugar);
            } else if (inicioConfirmado[lugar] && mensaje.startsWith(ProtocoloRed.ENTRADA + ";")) {
                recibirEntrada(lugar, mensaje, ahora);
            }
        }
    }

    private void recibirEntrada(int lugar, String mensaje, long ahora) {
        String[] campos = mensaje.split(";", -1);
        if (campos.length != 9) return;
        try {
            long revision = Long.parseLong(campos[1]);
            long secuencia = Long.parseLong(campos[2]);
            // UDP puede traer mensajes repetidos o atrasados.
            if (revision != revisionSala || secuencia <= secuenciaEntrada[lugar]) return;
            int ronda = Integer.parseInt(campos[3]);
            int acciones = Integer.parseInt(campos[4]);
            int recogidas = Integer.parseInt(campos[5]);
            int ataques = Integer.parseInt(campos[6]);
            float x = Float.parseFloat(campos[7]);
            float y = Float.parseFloat(campos[8]);
            if (ronda < 0 || (acciones & ~EntradaJugador.ACCIONES_VALIDAS) != 0 || recogidas < 0 || ataques < 0
                || !Float.isFinite(x) || !Float.isFinite(y)) return;

            entradas[lugar] = new EntradaJugador(ronda, acciones, recogidas, ataques, x, y);
            secuenciaEntrada[lugar] = secuencia;
            ultimaEntrada[lugar] = ahora;
            ultimaActividad[lugar] = ahora;
        } catch (NumberFormatException invalido) {
            // Un mensaje inválido deja vigente la última entrada válida.
        }
    }

    private synchronized void actualizarPartida(long nanos, long ahora) {
        if (socket.isClosed() || !inicioConfirmado[0] || !inicioConfirmado[1]) return;
        if (partida == null) {
            partida = new Partida(obstaculos);
            siguientePaso = nanos;
            siguienteEstado = ahora;
            secuenciaEstado = 0;
        }
        // Si hay mucho atraso, la simulación retoma desde el momento actual.
        if (nanos - siguientePaso > RETRASO_MAXIMO_SIMULACION_NANOS) siguientePaso = nanos;
        EntradaJugador primera = entradaVigente(0, ahora);
        EntradaJugador segunda = entradaVigente(1, ahora);
        // Si el servidor ejecuta varios pasos juntos, todos usan el mismo tiempo.
        while (nanos >= siguientePaso) {
            partida.actualizar(PASO_SEGUNDOS, primera, segunda);
            siguientePaso += PASO_NANOS;
        }
        if (ahora >= siguienteEstado) {
            estado = partida.estado(revisionSala, ++secuenciaEstado);
            String mensaje = estado.mensaje();
            for (SocketAddress cliente : clientes) enviar(cliente, mensaje);
            siguienteEstado = ahora + ProtocoloRed.INTERVALO_ESTADO_MS;
        }
    }

    private EntradaJugador entradaVigente(int lugar, long ahora) {
        if (ahora - ultimaEntrada[lugar] >= ProtocoloRed.VIGENCIA_ENTRADAS_MS) return EntradaJugador.NEUTRA;
        return entradas[lugar];
    }

    private int buscarCliente(SocketAddress origen) {
        for (int i = 0; i < clientes.length; i++) {
            if (origen.equals(clientes[i])) return i;
        }
        return -1;
    }

    private int registrar(SocketAddress origen) {
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] == null) {
                clientes[i] = origen;
                return i;
            }
        }
        enviar(origen, ProtocoloRed.SERVIDOR_LLENO);
        return -1;
    }

    private synchronized void revisarClientes(long ahora) {
        if (socket.isClosed()) return;
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null && ahora - ultimaActividad[i] >= ProtocoloRed.TIEMPO_LIMITE_MS) {
                quitarCliente(i);
            }
        }
        // Se vuelve a avisar a los jugadores que todavía no confirmaron el inicio.
        int cantidad = getCantidadJugadores();
        if (cantidad == clientes.length) partidaAnunciada = true;
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] == null) continue;
            enviar(clientes[i], ProtocoloRed.PING);
            if (idConfirmado[i]) enviar(clientes[i], ProtocoloRed.JUGADORES + ";" + cantidad + ";" + revisionSala);
            if (partidaAnunciada && !inicioConfirmado[i]) {
                enviar(clientes[i], ProtocoloRed.INICIO + ";" + revisionSala);
            }
        }
    }

    private void quitarCliente(int lugar) {
        clientes[lugar] = null;
        idConfirmado[lugar] = false;
        revisionSala++;
        if (!partidaAnunciada) return;

        String aviso = avisoDesconexion();
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null) enviar(clientes[i], aviso);
            clientes[i] = null;
            idConfirmado[i] = false;
            inicioConfirmado[i] = false;
            entradas[i] = EntradaJugador.NEUTRA;
            secuenciaEntrada[i] = 0;
            ultimaEntrada[i] = 0;
        }
        partidaAnunciada = false;
        partida = null;
        estado = null;
    }

    private String avisoDesconexion() {
        if (estado != null && estado.termino()) return ProtocoloRed.CIERRE + ";" + estado.mensaje();
        return ProtocoloRed.DESCONEXION;
    }

    private void enviar(SocketAddress destino, String mensaje) {
        try {
            ProtocoloRed.enviar(socket, destino, mensaje);
        } catch (IOException fallo) {
            // Si falla un envío, el servidor sigue con el próximo.
        }
    }

    public boolean estaActivo() {
        return !socket.isClosed();
    }

    public synchronized boolean estaJugadorConectado(int jugador) {
        return !socket.isClosed() && idConfirmado[jugador - 1];
    }

    public synchronized int getCantidadJugadores() {
        if (socket.isClosed()) return 0;
        int cantidad = 0;
        for (boolean confirmado : idConfirmado) {
            if (confirmado) cantidad++;
        }
        return cantidad;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    public String getError() {
        return error;
    }

    public synchronized void cerrar() {
        if (socket.isClosed()) return;
        String aviso = avisoDesconexion();
        for (int i = 0; i < clientes.length; i++) {
            if (clientes[i] != null) {
                enviar(clientes[i], aviso);
                clientes[i] = null;
            }
        }
        estado = null;
        socket.close();
    }
}
