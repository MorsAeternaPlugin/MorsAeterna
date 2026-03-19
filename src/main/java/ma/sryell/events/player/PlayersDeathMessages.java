package ma.sryell.events.player;

import org.bukkit.entity.Player;

public class PlayersDeathMessages {

    public static String customDeathMessages(Player player){
        return switch (player.getName()) {
            case "SrYell" -> "Eso no fue muy fem de tu boy...";
            case "aadriizzz" -> "Aúpa Rayo, el que te mató crack";
            // PENDIENTE: Agregar más case según el nick de los jugadores
            default -> "Ahora por fin descansa en paz...";
        };

    }
}
