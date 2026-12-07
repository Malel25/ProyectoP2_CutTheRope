package cuttherope.hilos;

import cuttherope.audio.EfectoSonido;
import cuttherope.audio.Pista;
import cuttherope.modelo.Preferencias;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;

public class HiloAudio extends HiloControlado {
    private static final int TROZO = 1024;
    private static final double PASO_FADE = 0.05;

    private static class EfectoActivo {
        final short[] datos;
        int posicion;
        EfectoActivo(short[] datos){ this.datos = datos; }
    }

    private SourceDataLine linea;
    private final BlockingQueue<EfectoSonido> colaEfectos = new LinkedBlockingQueue<EfectoSonido>();
    private final List<EfectoActivo> activos = new ArrayList<EfectoActivo>();

    private volatile Pista pistaPedida;
    private Pista pistaSonando;
    private short[] musica;
    private double posMusica;
    private double fade;
    private double volumenUsuario;

    private volatile double volMusica = 0.6, volEfectos = 0.8;
    private volatile boolean silencio, musicaActiva = true;
    private volatile double ritmo = 1.0;

    public HiloAudio(){
        super("hilo-audio");
        try{
            AudioFormat formato = new AudioFormat(Pista.HZ, 16, 1, true, false);
            linea = AudioSystem.getSourceDataLine(formato);
            linea.open(formato, TROZO * 8);
            linea.start();
        }catch(Exception e){
            linea = null;
        }
    }

    public void reproducir(EfectoSonido efecto){ colaEfectos.offer(efecto); }

    public void cambiarPista(Pista pista){ pistaPedida = pista; }

    public void setRitmo(double r){ ritmo = Math.max(0.5, Math.min(2.0, r)); }

    public void aplicar(Preferencias p){
        volMusica = p.getVolumenMusica() / 100.0;
        volEfectos = p.getVolumenEfectos() / 100.0;
        silencio = p.isSilencio();
        musicaActiva = p.isMusicaActiva();
    }

    @Override
    protected void ciclo() throws InterruptedException {
        double objetivo = 1;
        if(pistaPedida != pistaSonando){
            objetivo = 0;
            if(fade <= 0.01){
                pistaSonando = pistaPedida;
                musica = pistaSonando == null ? null : pistaSonando.sintetizar();
                posMusica = 0;
            }
        }
        fade += Math.max(-PASO_FADE, Math.min(PASO_FADE, objetivo - fade));

        double meta = (silencio || !musicaActiva) ? 0 : volMusica;
        volumenUsuario += Math.max(-0.05, Math.min(0.05, meta - volumenUsuario));

        EfectoSonido nuevo = colaEfectos.poll();
        if(nuevo != null && !silencio) activos.add(new EfectoActivo(nuevo.sintetizar()));

        byte[] buffer = new byte[TROZO * 2];
        double ganEfectos = silencio ? 0 : volEfectos;
        for(int i = 0; i < TROZO; i++){
            double s = 0;
            if(musica != null){
                s += musica[(int) posMusica] / 32768.0 * fade * volumenUsuario;
                posMusica += ritmo;
                if(posMusica >= musica.length) posMusica -= musica.length;
            }
            for(EfectoActivo e : activos){
                if(e.posicion < e.datos.length) s += e.datos[e.posicion++] / 32768.0 * ganEfectos;
            }
            int v = (int) (Math.max(-1, Math.min(1, s)) * 32767);
            buffer[2 * i] = (byte) (v & 0xFF);
            buffer[2 * i + 1] = (byte) ((v >> 8) & 0xFF);
        }
        for(Iterator<EfectoActivo> it = activos.iterator(); it.hasNext();){
            EfectoActivo e = it.next();
            if(e.posicion >= e.datos.length) it.remove();
        }

        if(linea != null) linea.write(buffer, 0, buffer.length);
        else Thread.sleep(TROZO * 1000L / Pista.HZ);
    }

    @Override
    protected void alTerminar(){
        if(linea != null){
            linea.stop();
            linea.close();
        }
    }
}
