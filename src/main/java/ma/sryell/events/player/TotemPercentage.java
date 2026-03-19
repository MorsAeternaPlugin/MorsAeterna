package ma.sryell.events.player;

import ma.sryell.MorsAeterna;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.ItemStack;

import static ma.sryell.utils.MessageUtils.toAllPlayersChatMessage;

public class TotemPercentage implements Listener {

    private final MorsAeterna plugin; // cambia esto por tu clase principal

    public TotemPercentage(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onTotemUse(EntityResurrectEvent event) {

        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getHand() == null) return;

        double phase = plugin.getDifficultyPhase();

        double failChance = 0;
        int totemsToConsume = 1;

        // 🔹 FASES
        if ((int) phase < 4) {          // 30-39
            failChance = 0.01;
        } else if ((int) phase < 5) {   // 40-49
            failChance = 0.03;
            totemsToConsume = 2;
        } else if ((int) phase < 6) {   // 50-59
            failChance = 0.05;
            totemsToConsume = 2;
        } else if ((int) phase >= 6) {   // 60+
            failChance = 0.07;
            totemsToConsume = 3;
        }

        // 🔹 CREAR MENSAJE GLOBAL
        String message;

        if (totemsToConsume == 1) {
            message = "§e" + player.getName() + " ha consumido un tótem";
        } else {
            message = "§e" + player.getName() + " ha consumido " + totemsToConsume + " tótems";
        }

        // añadir probabilidad si aplica
        if (failChance > 0) {
            message += " §7(§c" + (failChance * 100) + "% fallo§7)";
        }

        toAllPlayersChatMessage(message);

        // 🔹 CONTAR TÓTEMS
        int totalTotems = countTotems(player);

        if (totalTotems < totemsToConsume) {
            player.sendMessage("§4¡No tienes suficientes tótems!");
            return;
        }

        // 🔹 TIRADA
        if (Math.random() < failChance) {
            event.setCancelled(true);
            player.sendMessage("§4¡El tótem ha fallado!");
            return;
        }

        // 🔹 CONSUMO EXTRA
        if (totemsToConsume > 1) {
            consumeExtraTotems(player, totemsToConsume - 1);
        }
    }

    private int countTotems(Player player) {
        int count = 0;

        for (ItemStack item : player.getInventory().getContents()) {
            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {
                count += item.getAmount();
            }
        }

        return count;
    }

    private void consumeExtraTotems(Player player, int amount) {

        for (int i = 0; i < player.getInventory().getSize(); i++) {

            ItemStack item = player.getInventory().getItem(i);

            if (item != null && item.getType() == Material.TOTEM_OF_UNDYING) {

                int stack = item.getAmount();

                if (stack > amount) {
                    item.setAmount(stack - amount);
                    return;
                } else {
                    amount -= stack;
                    player.getInventory().setItem(i, null);

                    if (amount <= 0) return;
                }
            }
        }
    }
}