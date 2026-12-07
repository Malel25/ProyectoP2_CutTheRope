package cuttherope.datos;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

public final class Seguridad {
    private static final SecureRandom ALEATORIO = new SecureRandom();
    private static final int RONDAS = 2000;

    private Seguridad(){ }

    public static String nuevaSal(){
        byte[] bytes = new byte[16];
        ALEATORIO.nextBytes(bytes);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public static String hash(String clave, String sal){
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(Base64.getDecoder().decode(sal));
            byte[] h = md.digest(clave.getBytes(StandardCharsets.UTF_8));
            for(int i = 0; i < RONDAS; i++) h = md.digest(h);
            return Base64.getEncoder().encodeToString(h);
        }catch(NoSuchAlgorithmException e){
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    public static boolean coincide(String claveIngresada, String sal, String hashGuardado){
        byte[] a = hash(claveIngresada, sal).getBytes(StandardCharsets.UTF_8);
        byte[] b = hashGuardado.getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(a, b);
    }
}
