package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.PigZombie;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;

public class PigZombieAngry implements Listener {
    private final MorsAeterna plugin;
    private boolean scheduled = false;

    public PigZombieAngry(MorsAeterna plugin) {
        this.plugin = plugin;
        schedulePeriodicCheck();
    }

    private void schedulePeriodicCheck() {
        if (scheduled) return;
        scheduled = true;

        Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> {
            double phase = plugin.getDifficultyPhase();

            for (World world : Bukkit.getWorlds()) {
                for (PigZombie piglin : world.getEntitiesByClass(PigZombie.class)) {
                    piglin.getScheduler().run(plugin, entityTask -> {

                        if (phase < 2) {
                            if (piglin.getTarget() instanceof Player target) {
                                // Si el jugador está en creativo, lo limpiamos siempre
                                if (target.getGameMode() == GameMode.CREATIVE || target.getGameMode() == GameMode.SPECTATOR) {
                                    piglin.setTarget(null);
                                    piglin.setAnger(0);
                                }
                            }
                            return;
                        }

                        if (piglin.getTarget() instanceof Player currentTarget) {
                            if (currentTarget.getGameMode() == GameMode.CREATIVE || currentTarget.getGameMode() == GameMode.SPECTATOR) {
                                piglin.setTarget(null);
                                piglin.setAnger(0);
                            }
                        }

                        if (piglin.getTarget() == null) {
                            Player nearest = piglin.getLocation().getNearbyPlayers(50).stream()
                                    .filter(p -> p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)
                                    .findFirst().orElse(null);

                            if (nearest != null) {
                                piglin.setTarget(nearest);
                                piglin.setAnger(Integer.MAX_VALUE);
                            }
                        }
                    }, null);
                }
            }
        }, 1L, 40L);
    }

    public void updateAllExistingPiglins() {
        for (World world : Bukkit.getWorlds()) {
            for (PigZombie piglin : world.getEntitiesByClass(PigZombie.class)) {
                updateSinglePiglin(piglin);
            }
        }
    }

    private void updateSinglePiglin(PigZombie piglin) {
        piglin.getScheduler().run(plugin, task -> {
            if (plugin.getDifficultyPhase() < 2) {
                piglin.setTarget(null);
                piglin.setAnger(0);
                return;
            }

            Player nearest = piglin.getLocation().getNearbyPlayers(50).stream()
                    .filter(p -> p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE)
                    .findFirst().orElse(null);

            if (nearest != null) {
                piglin.setTarget(nearest);
                piglin.setAnger(Integer.MAX_VALUE);
            } else {
                piglin.setTarget(null);
                piglin.setAnger(0);
            }
        }, null);
    }
}