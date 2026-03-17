package ma.sryell.events.player;

import ma.sryell.MorsAeterna;
import net.kyori.adventure.title.Title;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBedEnterEvent;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

import static ma.sryell.utils.MessageUtils.parse;

public class PlayerSleep implements Listener {
    private final World overworld;
    private final MorsAeterna plugin;

    public PlayerSleep(MorsAeterna plugin) {
        this.plugin = plugin;
        this.overworld = plugin.overworld();
    }

    @EventHandler
    public void onPlayerBedEnter(PlayerBedEnterEvent event) {
        Player player = event.getPlayer();
        double phase = plugin.getDifficultyPhase();

        // 1. Bloqueo Día 20+ (Explosión)
        if (phase >= 2) {
            event.setCancelled(true);
            player.setStatistic(Statistic.TIME_SINCE_REST, 0);
            Location bedLocation = event.getBed().getLocation().add(0.5, 0.5, 0.5);
            Bukkit.getRegionScheduler().run(plugin, bedLocation, task -> {
                overworld.spawnParticle(Particle.EXPLOSION, bedLocation, 5, 0.3, 0.3, 0.3, 0);
                overworld.playSound(bedLocation, Sound.ENTITY_GENERIC_EXPLODE, 0.5f, 1.5f);
            });
            return;
        }

        // 2. Determinar cuántos se necesitan
        int playersNeeded = (phase < 1) ? 1 : 4;

        // 3. Contar quiénes están durmiendo REALMENTE
        // Usamos un pequeño delay porque en este instante el jugador aún no está "sleeping"
        Bukkit.getRegionScheduler().runDelayed(plugin, player.getLocation(), task -> {

            List<Player> sleepingPlayers = Bukkit.getOnlinePlayers().stream()
                    .filter(Player::isSleeping)
                    .collect(Collectors.toList());

            int count = sleepingPlayers.size();

            if (count < playersNeeded) {
                // NO HAY SUFICIENTES: Mandamos título y evitamos que pase la noche
                // Importante: No cancelamos el evento arriba para que entre a la cama,
                // pero el GameRule 101 evitará que el tiempo avance solo.
                updateSleepingPercentage(101); // Bloqueo total vanilla

                String titleStr = "<yellow>Esperando jugadores...";
                String subtitleStr = "<white>Faltan <yellow>" + (playersNeeded - count) + " <white>jugador(es) para amanecer.";

                Title titleObj = Title.title(
                        parse(titleStr),
                        parse(subtitleStr),
                        Title.Times.times(Duration.ofMillis(500), Duration.ofMillis(2000), Duration.ofMillis(500))
                );

                for (Player p : sleepingPlayers) {
                    p.showTitle(titleObj);
                }
            } else {
                // SÍ HAY SUFICIENTES: Bajamos el porcentaje para que Minecraft pase la noche
                updateSleepingPercentage(0); // 0% significa que con los que hay basta
            }
        }, 1L);
    }
    private void updateSleepingPercentage(int percentage) {
        Bukkit.getGlobalRegionScheduler().run(plugin, task ->
                overworld.setGameRule(GameRules.PLAYERS_SLEEPING_PERCENTAGE, percentage)
        );
    }
}