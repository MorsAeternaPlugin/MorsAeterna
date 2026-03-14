package ma.sryell.events.player;

import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class PlayerDeath implements Listener {
    private final MorsAeterna plugin;

    public PlayerDeath(MorsAeterna plugin) { // Constructor
        this.plugin = plugin;
    }


    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        // Este evento se activa a la muerte de un jugador
        Player player = event.getPlayer(); // Objeto de tipo Player llamado "player" como variable de jugador
        double horasPorMuerte = getHorasPorMuerte(); // Ver method summary; Guarda las horas que se deben asignar por muerte según el día
        plugin.deathTrainVariable().addDeathTrainDuration((int)horasPorMuerte * 72000);
        plugin.deathTrainGlobal().sendDeathTrainTitle(player); // Ver clase DeahTrain en el paquete events; Envía un título a todos los jugadores de la muerte
        setBlockAtDeathLocation(player); // Ver method summary; Coloca los bloques de bedrock, valla y cabeza en la muerte del jugador
        plugin.deathTrainGlobal().verifyDeathTrainAtDeath(); // Ver method Summary; Verifica si el DeathTrain ya está activo a la muerte de un jugador y activa o no el method startDeathTrain según el resultado
    }

    // Method Summary

    public double getHorasPorMuerte() {
        double horasPorMuerte = plugin.serverDay().getServerDay() % plugin.mainConfigManager().getDeathTrainCycle();
        if (horasPorMuerte == 0)
            horasPorMuerte = plugin.mainConfigManager().getDeathTrainCycle(); // la variable horasPorMuerte almacena la cantidad de horas de muerte que se debe asignar por cada jugador, el operador %25 hace que aumente 1 hora por cada día que pasa (con la variable serverDay), cuando serverDay sea un múltiplo de 25, el operador % dará como resultado 0, así que forzamos a que horas de muerte sea 25 que concluye con el último día del ciclo de muertes antes de que el deathTrainVariable se reinicie
        return horasPorMuerte;
    }

    public void setBlockAtDeathLocation(Player player) { // Method que coloca los bloques de muerte en la posición del jugador
        Location deathLocation = player.getLocation(); // Obtiene la posición del jugador que murió

        Bukkit.getRegionScheduler().run(plugin, deathLocation, task -> {
            Block blockBelow = deathLocation.getBlock().getRelative(BlockFace.DOWN); // En el bloque de abajo:
            blockBelow.setType(Material.BEDROCK); //Coloca Bedrock

            Block blockFence = blockBelow.getRelative(BlockFace.UP); // En el bloque de arriba de la bedrock:
            blockFence.setType(Material.NETHER_BRICK_FENCE); // Coloca una valla de nether brick

            Block blockHead = blockFence.getRelative(BlockFace.UP); // En el bloque de arriba de la valla de nether brick:
            blockHead.setType(Material.PLAYER_HEAD); // Coloca la cabeza del jugador

            Skull skull = (Skull) blockHead.getState();
            skull.setOwningPlayer(player);
            skull.update(); // Actualiza el bloque de cabeza por la del skin del jugador que murió (Esto debe ir si o si de último, ya que se llama al objeto "blockHead"
        });
    }

}
