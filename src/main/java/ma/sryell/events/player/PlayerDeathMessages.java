package ma.sryell.events.player;

import org.bukkit.entity.Player;

public class PlayerDeathMessages {

    public static String customDeathMessages(Player player){
        switch (player.getName()){
            case "SrYell":
                return "Eso no fue muy fem de tu boy...";
            case "aadriizzz":
                return "Aúpa Rayo, el que te mató crack";
                // PENDIENTE: Agregar más case según el nick de los jugadores
            default:
                return "Ahora por fin descansa en paz...";
        }

    }
}
