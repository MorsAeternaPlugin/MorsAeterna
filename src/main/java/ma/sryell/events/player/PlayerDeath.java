package ma.sryell.events.player;

import ma.sryell.MorsAeterna;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Skull;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

import static ma.sryell.utils.MessageUtils.toAllPlayersTitle;
import static ma.sryell.utils.MessageUtils.toAllPlayersChatMessage;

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
        setBlockAtDeathLocation(player); // Ver method summary; Coloca los bloques de bedrock, valla y cabeza en la muerte del jugador
        plugin.deathTrainGlobal().verifyDeathTrainAtDeath(); // Ver method Summary; Verifica si el DeathTrain ya está activo a la muerte de un jugador y activa o no el method startDeathTrain según el resultado
        player.getScheduler().run(plugin, task -> {
            player.spigot().respawn();
            player.setGameMode(GameMode.SPECTATOR);
        }, null);
        playDeathSounds();
        sendDeathMessages(player); // Ver method sendDeathMessages; Envía un título a todos los jugadores de la muerte
    }

    public void sendDeathMessages(Player player) { // Method que manda el título a todos los jugadores (Ver la clase MessageUtils y TimeUtils para más información)
        toAllPlayersTitle("<blue>¡Mors Aeterna!", "<white>"+ player.getName()+" ha muerto", 30, 80, 10);
        toAllPlayersChatMessage("<blue><bold>Este es el comienzo del sufrimiento eterno de <dark_blue>"+player.getName()+"<blue>. ¡HA SIDO PERMABANEADO!");
        toAllPlayersChatMessage("<gray>"+ PlayersDeathMessages.customDeathMessages(player));
    }

    // Method Summary

    private double getHorasPorMuerte() {
        double horasPorMuerte = plugin.serverDay().getServerDay() % (plugin.mainConfigManager().getDeathTrainCycle()*plugin.mainConfigManager().getDifficultyChangesCycle());
        if (horasPorMuerte == 0)
            horasPorMuerte = plugin.mainConfigManager().getDeathTrainCycle()*plugin.mainConfigManager().getDifficultyChangesCycle(); // la variable horasPorMuerte almacena la cantidad de horas de muerte que se debe asignar por cada jugador, el operador % hace que aumente 1 hora por cada día que pasa (con la variable serverDay), cuando serverDay sea un múltiplo de 25, el operador % dará como resultado 0, así que forzamos a que horas de muerte sea 25 que concluye con el último día del ciclo de muertes antes de que el deathTrainVariable se reinicie
        return horasPorMuerte;
    }

    private void setBlockAtDeathLocation(Player player) { // Method que coloca los bloques de muerte en la posición del jugador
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
    private void playDeathSounds(){
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task ->{
            for (Player player : Bukkit.getOnlinePlayers()) player.playSound(player, Sound.ENTITY_BLAZE_DEATH, SoundCategory.MASTER,1.0F, 0.5F);

        },5L);
        Bukkit.getGlobalRegionScheduler().runDelayed(plugin, task ->{
            for (Player player : Bukkit.getOnlinePlayers()) player.playSound(player, Sound.ENTITY_SKELETON_HORSE_DEATH, SoundCategory.MASTER,1.0F, 1.0F);

        },105L);
    }


}
