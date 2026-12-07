package cuttherope.util;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.JComponent;
import javax.swing.UIManager;

public final class Textos {
    private static final Map<String, String> ES = new HashMap<String, String>();
    private static final Map<String, String> EN = new HashMap<String, String>();
    private static volatile Idioma actual = Idioma.ESPANOL;

    private static final String[][] TABLA = {
        {"volver", "Volver", "Back"},

        {"dlg.si", "Si", "Yes"},
        {"dlg.no", "No", "No"},
        {"dlg.aceptar", "Aceptar", "OK"},
        {"dlg.cancelar", "Cancelar", "Cancel"},
        {"dlg.mensaje", "Mensaje", "Message"},
        {"dlg.entrada", "Entrada", "Input"},
        {"dlg.opcion", "Seleccione una opcion", "Select an option"},
        {"campo.usuario", "Usuario", "Username"},
        {"campo.clave", "Contrasena", "Password"},
        {"campo.ver", "Mostrar contrasena", "Show password"},

        {"err.faltante", "No se encontro un archivo de datos. Se creo uno nuevo.", "A data file was missing. A new one was created."},
        {"err.danado", "Un archivo de datos estaba danado. Se restauro con valores por defecto.", "A data file was damaged. It was restored with default values."},
        {"err.escritura", "No se pudo guardar en el disco. Revisa los permisos de la carpeta.", "Could not save to disk. Check the folder permissions."},
        {"err.sinperfil", "Se encontro una cuenta sin archivo de perfil: no se puede usar.", "An account without a profile file was found: it cannot be used."},
        {"err.perfildanado", "Un perfil estaba danado: esa cuenta no se puede usar.", "A profile was damaged: that account cannot be used."},
        {"err.partida", "Una partida guardada estaba danada y no se pudo cargar.", "A saved game was damaged and could not be loaded."},

        {"login.titulo", "Inicia sesion para jugar", "Log in to play"},
        {"login.ingresar", "Ingresar", "Log in"},
        {"login.crear", "Crear cuenta", "Create account"},
        {"login.salir", "Salir", "Exit"},
        {"login.vacios", "Hay campos vacios.", "Some fields are empty."},
        {"login.nouser", "Ese usuario no existe.", "That user does not exist."},
        {"login.badpass", "Contrasena incorrecta.", "Wrong password."},

        {"reg.titulo", "Crear cuenta", "Create account"},
        {"reg.usuario", "Usuario (sin espacios)", "Username (no spaces)"},
        {"reg.nombre", "Nombre completo", "Full name"},
        {"reg.confirmar", "Confirmar contrasena", "Confirm password"},
        {"reg.crear", "Registrarme", "Sign up"},
        {"reg.exito", "Cuenta creada. Ya puedes iniciar sesion.", "Account created. You can log in now."},
        {"reg.usuarioinvalido", "El usuario solo puede tener letras, numeros y _ (3 a 20 caracteres).", "Username can only have letters, numbers and _ (3 to 20 characters)."},
        {"reg.usuarioexiste", "Ese usuario ya existe.", "That username is already taken."},
        {"reg.clavedebil", "La contrasena no cumple todos los requisitos.", "The password does not meet all requirements."},
        {"reg.noigual", "Las contrasenas no coinciden.", "Passwords do not match."},
        {"regla.longitud", "Minimo 8 caracteres", "At least 8 characters"},
        {"regla.mayuscula", "Una mayuscula", "One uppercase letter"},
        {"regla.minuscula", "Una minuscula", "One lowercase letter"},
        {"regla.numero", "Un numero", "One number"},
        {"regla.simbolo", "Un simbolo (por ejemplo ! # $ %)", "One symbol (for example ! # $ %)"},

        {"menu.hola", "Hola, %s", "Hello, %s"},
        {"menu.jugar", "Jugar", "Play"},
        {"menu.config", "Configuracion", "Settings"},
        {"menu.stats", "Estadisticas y ranking", "Stats and ranking"},
        {"menu.cerrar", "Cerrar sesion", "Log out"},
        {"menu.salir", "Salir de la aplicacion", "Exit application"},

        {"jugar.titulo", "Partidas guardadas", "Saved games"},
        {"jugar.nueva", "Nueva partida", "New game"},
        {"jugar.continuar", "Continuar partida", "Continue game"},
        {"jugar.eliminar", "Eliminar partida", "Delete game"},
        {"jugar.espacio", "Espacio %s", "Slot %s"},
        {"jugar.libre", "(libre)", "(empty)"},
        {"jugar.fecha", "Guardada: %s", "Saved: %s"},
        {"jugar.nivel", "Nivel alcanzado: %s", "Level reached: %s"},
        {"jugar.puntaje", "Puntaje: %s", "Score: %s"},
        {"jugar.tiempo", "Tiempo jugado: %s", "Time played: %s"},
        {"jugar.abrir", "Continuar", "Continue"},
        {"jugar.borrar", "Eliminar", "Delete"},
        {"jugar.lleno", "Los 3 espacios estan ocupados. Quieres eliminar una partida?", "All 3 slots are used. Do you want to delete a game?"},
        {"jugar.confirmar", "Seguro que quieres eliminar la partida %s? No se puede deshacer.", "Are you sure you want to delete game %s? This cannot be undone."},
        {"jugar.eliminada", "Partida eliminada", "Game deleted"},

        {"cfg.titulo", "Configuracion", "Settings"},
        {"cfg.datos", "Datos personales", "Personal data"},
        {"cfg.imagenes", "Imagenes", "Images"},
        {"cfg.audio", "Audio", "Audio"},
        {"cfg.idioma", "Idioma", "Language"},
        {"cfg.usuario", "Usuario: %s", "Username: %s"},
        {"cfg.registro", "Fecha de registro: %s", "Registration date: %s"},
        {"cfg.ultima", "Sesion anterior: %s", "Previous session: %s"},
        {"cfg.guardar", "Guardar", "Save"},
        {"cfg.guardado", "Cambios guardados", "Changes saved"},
        {"cfg.claveactual", "Contrasena actual", "Current password"},
        {"cfg.clavenueva", "Contrasena nueva", "New password"},
        {"cfg.claveactualmal", "La contrasena actual no es correcta.", "The current password is not correct."},
        {"cfg.cambiarclave", "Cambiar contrasena", "Change password"},
        {"cfg.clavecambiada", "Contrasena cambiada", "Password changed"},
        {"cfg.eliminarcuenta", "Eliminar cuenta", "Delete account"},
        {"cfg.elim1", "Esto borra tu cuenta y TODAS tus partidas. Continuar?", "This deletes your account and ALL your games. Continue?"},
        {"cfg.elim2", "Escribe tu usuario (%s) para confirmar:", "Type your username (%s) to confirm:"},
        {"cfg.confirmar", "Confirmar avatar", "Confirm avatar"},
        {"cfg.avatarok", "Avatar actualizado", "Avatar updated"},
        {"cfg.controles", "Controles", "Controls"},
        {"ctl.modo", "Forma de cortar las cuerdas:", "How to cut the ropes:"},
        {"ctl.clic", "Solo clic", "Click only"},
        {"ctl.arrastre", "Clic o arrastrar el mouse", "Click or drag the mouse"},
        {"ctl.ayuda1", "Clic: corta la cuerda que esta bajo el cursor y revienta burbujas.", "Click: cuts the rope under the cursor and pops bubbles."},
        {"ctl.ayuda2", "Arrastrar: pasa el mouse apretado sobre una cuerda para cortarla (modo arrastre).", "Drag: swipe the mouse over a rope to cut it (drag mode)."},
        {"ctl.ayuda3", "Tecla ESC o boton de pausa: abre el menu de pausa.", "ESC key or pause button: opens the pause menu."},
        {"cfg.cargar", "Cargar imagen propia...", "Load my own image..."},
        {"cfg.imagenpropia", "Imagen propia", "Own image"},
        {"cfg.imagenerror", "No se pudo abrir esa imagen.", "That image could not be opened."},
        {"cfg.elegiridioma", "Idioma de la aplicacion:", "Application language:"},
        
        {"pista.menu_alegre", "Alegre", "Cheerful"},
        {"pista.menu_calma", "Calma", "Calm"},
        {"pista.mapa_aventura", "Aventura", "Adventure"},
        {"pista.mapa_sueno", "Sueno", "Dream"},
        {"pista.menu_jugueton", "Juguetona", "Playful"},
        {"pista.mapa_brisa", "Brisa", "Breeze"},
        {"pista.nivel_1", "Nivel 1", "Level 1"},
        {"pista.nivel_2", "Nivel 2", "Level 2"},
        {"pista.nivel_3", "Nivel 3", "Level 3"},
        {"pista.nivel_4", "Nivel 4", "Level 4"},
        {"pista.nivel_5", "Nivel 5", "Level 5"},
        {"pista.nivel_6", "Nivel 6", "Level 6"},
        {"pista.nivel_7", "Nivel 7", "Level 7"},
        {"audio.pistamenu", "Musica del menu", "Menu music"},
        {"audio.pistamapa", "Musica del mapa", "Map music"},
        {"audio.pistamenu", "Musica del menu", "Menu music"},
        {"audio.pistamapa", "Musica del mapa", "Map music"},
        {"audio.escuchar", "Escuchar", "Preview"},
        {"audio.musica", "Volumen de la musica", "Music volume"},
        {"audio.efectos", "Volumen de efectos", "Effects volume"},
        {"audio.silencio", "Silenciar todo (mute)", "Mute everything"},
        {"audio.musicaactiva", "Musica activada", "Music on"},
        {"audio.probar", "Probar efectos", "Test effects"},

        {"stats.titulo", "Estadisticas y ranking", "Stats and ranking"},
        {"stats.partidas", "Intentos de nivel jugados: %s", "Level attempts played: %s"},
        {"stats.completados", "Niveles completados: %s", "Levels completed: %s"},
        {"stats.promedio", "Tiempo promedio por nivel: %s", "Average time per level: %s"},
        {"stats.total", "Tiempo total jugado: %s", "Total time played: %s"},
        {"stats.puntaje", "Puntaje general: %s", "Overall score: %s"},
        {"stats.pestanahist", "Historial y ranking", "History and ranking"},
        {"stats.pestanacomp", "Comparar con otro jugador", "Compare with another player"},
        {"cmp.dato", "Dato", "Stat"},
        {"cmp.rival", "Jugador a comparar:", "Player to compare:"},
        {"cmp.nadie", "Todavia no hay otros jugadores registrados.", "There are no other registered players yet."},
        {"cmp.error", "No se pudieron leer las estadisticas de ese jugador.", "That player's stats could not be read."},
        {"cmp.partidas", "Intentos de nivel jugados", "Level attempts played"},
        {"cmp.completados", "Niveles completados", "Levels completed"},
        {"cmp.promedio", "Tiempo promedio por nivel", "Average time per level"},
        {"cmp.total", "Tiempo total jugado", "Total time played"},
        {"cmp.puntaje", "Puntaje general", "Overall score"},
        {"stats.historial", "Historial de partidas", "Game history"},
        {"stats.ranking", "Ranking (mejores 10)", "Ranking (top 10)"},
        {"h.fecha", "Fecha", "Date"},
        {"h.nivel", "Nivel", "Level"},
        {"h.resultado", "Resultado", "Result"},
        {"h.estrellas", "Estrellas", "Stars"},
        {"h.puntaje", "Puntaje", "Score"},
        {"h.tiempo", "Tiempo", "Time"},
        {"h.victoria", "Victoria", "Win"},
        {"h.derrota", "Derrota", "Loss"},
        {"r.usuario", "Usuario", "User"},
        {"r.nombre", "Nombre", "Name"},
        {"r.puntaje", "Puntaje", "Score"},
        {"r.niveles", "Niveles", "Levels"},

        {"mapa.titulo", "Mapa de niveles", "Level map"},
        {"mapa.info", "Partida %s  |  Puntaje %s", "Game %s  |  Score %s"},
        {"mapa.bloqueado", "Ese nivel esta bloqueado. Supera el anterior primero.", "That level is locked. Beat the previous one first."},
        {"mapa.guardar", "Guardar y volver", "Save and go back"},
        {"nivel.1", "Primer corte", "First cut"},
        {"nivel.2", "Doble balanceo", "Double swing"},
        {"nivel.3", "Relevo de cuerdas", "Rope relay"},
        {"nivel.4", "Burbuja y relevo", "Bubble and relay"},
        {"nivel.5", "Doble burbuja", "Double bubble"},
        {"nivel.6", "Cuatro cuerdas", "Four ropes"},
        {"nivel.7", "Gran final", "Grand finale"},
        {"dif.muyfacil", "Muy facil", "Very easy"},
        {"dif.facil", "Facil", "Easy"},
        {"dif.media", "Media", "Medium"},
        {"dif.dificil", "Dificil", "Hard"},
        {"dif.muydificil", "Muy dificil", "Very hard"},
        {"estado.bloqueado", "Bloqueado", "Locked"},
        {"estado.disponible", "Disponible", "Available"},
        {"estado.completado", "Completado", "Completed"},

        {"hud.nivel", "Nivel %s", "Level %s"},
        {"hud.fallos", "Fallos %s", "Fails %s"},
        {"hud.puntos", "%s pts", "%s pts"},
        {"pausa.titulo", "Pausa", "Paused"},
        {"pausa.reanudar", "Reanudar", "Resume"},
        {"pausa.reiniciar", "Reiniciar nivel", "Restart level"},
        {"pausa.audio", "Ajustar audio", "Adjust audio"},
        {"pausa.salir", "Guardar y salir al mapa", "Save and exit to map"},
        {"msg.nivel", "Nivel %s", "Level %s"},
        {"msg.estrella", "Estrella!", "Star!"},
        {"msg.burbuja", "Toca la burbuja para reventarla", "Tap the bubble to pop it"},
        {"msg.pico", "Auch! Picos", "Ouch! Spikes"},
        {"msg.caida", "El caramelo se cayo", "The candy fell"},
        {"msg.tiempo", "Se acabo el tiempo", "Time is up"},
        {"msg.sinvidas", "Te quedaste sin vidas", "You ran out of lives"},
        {"msg.ultimocorte", "Tu ultimo corte fue la cuerda %s a los %s s", "Your last cut was rope %s at %s s"},
        {"msg.vida", "Perdiste una vida. Quedan %s", "You lost a life. %s left"},
        {"msg.record", "Nuevo record!", "New record!"},
        {"msg.desbloqueado", "Nivel %s desbloqueado", "Level %s unlocked"},
        {"msg.final", "Completaste el juego!", "You beat the game!"},
        {"corte.linea", "cuerda %s a los %s s", "rope %s at %s s"},
        {"fin.titulo", "Resultado", "Result"},
        {"fin.victoria", "Nivel %s superado!", "Level %s cleared!"},
        {"fin.tiempo", "Tiempo: %s", "Time: %s"},
        {"fin.fallos", "Fallos: %s", "Fails: %s"},
        {"fin.estrellas", "Estrellas: %s", "Stars: %s"},
        {"fin.puntaje", "Puntaje: %s", "Score: %s"},
        {"fin.cortes", "Cortes (del ultimo al primero): %s", "Cuts (last to first): %s"},
        {"fin.derrota", "Nivel perdido: %s", "Level lost: %s"},
        {"fin.reintentar", "Reintentar", "Retry"},
        {"fin.mapa", "Volver al mapa", "Back to map"},
        {"fin.juegocompleto", "Felicidades, superaste el ultimo nivel! Puntaje de la partida: %s", "Congratulations, you beat the last level! Game score: %s"},
    };

    static {
        for(String[] fila : TABLA){
            ES.put(fila[0], fila[1]);
            EN.put(fila[0], fila[2]);
        }
        aplicarDialogos();
    }

    private Textos(){ }

    public static void setIdioma(Idioma idioma){
        actual = idioma;
        aplicarDialogos();
    }

    private static void aplicarDialogos(){
        UIManager.put("OptionPane.yesButtonText", t("dlg.si"));
        UIManager.put("OptionPane.noButtonText", t("dlg.no"));
        UIManager.put("OptionPane.okButtonText", t("dlg.aceptar"));
        UIManager.put("OptionPane.cancelButtonText", t("dlg.cancelar"));
        UIManager.put("OptionPane.messageDialogTitle", t("dlg.mensaje"));
        UIManager.put("OptionPane.inputDialogTitle", t("dlg.entrada"));
        UIManager.put("OptionPane.titleText", t("dlg.opcion"));
        JComponent.setDefaultLocale(new Locale(actual.getCodigo()));
    }
    public static Idioma getIdioma(){ return actual; }

    public static String t(String clave, Object... args){
        Map<String, String> tabla = actual == Idioma.INGLES ? EN : ES;
        String plantilla = tabla.get(clave);
        if(plantilla == null) return clave;
        return args.length == 0 ? plantilla : String.format(plantilla, args);
    }
}
