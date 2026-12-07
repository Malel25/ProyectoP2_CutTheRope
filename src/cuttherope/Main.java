package cuttherope;

import cuttherope.audio.Pista;
import cuttherope.datos.DatosException;
import cuttherope.ui.Navegador;
import cuttherope.ui.PantallaLogin;
import cuttherope.util.Textos;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(() -> {
            try{
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            }catch(Exception e){
            }
            Contexto ctx = new Contexto();
            try{
                ctx.getArchivos().verificarEstructura();
            }catch(DatosException e){
                JOptionPane.showMessageDialog(null, Textos.t("err.escritura"));
                return;
            }
            ctx.getRepositorio().verificarArchivos();
            ctx.iniciarAudio();
            ctx.getAudio().cambiarPista(Pista.MENU_ALEGRE);

            JFrame ventana = new JFrame("Cut the Rope");
            ventana.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            ventana.addWindowListener(new WindowAdapter(){
                @Override public void windowClosing(WindowEvent e){ ctx.salir(); }
            });
            ventana.setSize(980, 700);
            ventana.setLocationRelativeTo(null);
            Navegador navegador = new Navegador(ventana);
            ctx.setNavegador(navegador);
            navegador.reemplazarTodo(new PantallaLogin(ctx));
            ventana.setVisible(true);
        });
    }
}
