package ma.sryell.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;

public class MessageUtils {
    private static final MiniMessage mm = MiniMessage.miniMessage();

    public static Component parse(String message) {
        return mm.deserialize(message);
    }

    public static void toConsoleMessage(String message) {
        Bukkit.getConsoleSender().sendMessage(parse(message));
    } // Util-Method que simplifica la sintaxis para enviarle un mensaje a la consola

    public static void toAllPlayersChatMessage(String message) {
        Component component = parse(message);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(component);
        }
    }// Util-Method que simplifica la sintaxis para mostrar un mensaje en la action bar a todos los jugadores

    public static void toAllPlayersTitle(String title, String subtitle, int fadeIn, int stay, int fadeOut) {
        Component t = parse(title);
        Component s = parse(subtitle);

        // Creamos los tiempos del título
        Title.Times times = Title.Times.times(
                Duration.ofMillis(fadeIn * 50L),
                Duration.ofMillis(stay * 50L),
                Duration.ofMillis(fadeOut * 50L)
        );

        Title fullTitle = Title.title(t, s, times);

        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(fullTitle);
        }
    }// Util-Method que simplifica la sintaxis para enviar un título a todos los jugadores

    public static void toAllPlayersActionBar(String message) {
        Component component = parse(message);
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendActionBar(component);
        }
    }// Util-Method que simplifica la sintaxis para mostrar un mensaje en la action bar a todos los jugadores
}
