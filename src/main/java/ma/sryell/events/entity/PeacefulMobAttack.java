package ma.sryell.events.entity;

import com.destroystokyo.paper.entity.ai.Goal;
import com.destroystokyo.paper.entity.ai.GoalKey;
import com.destroystokyo.paper.entity.ai.GoalType;
import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.EnumSet;

public class PeacefulMobAttack implements Listener {

    private final MorsAeterna plugin;
    private final GoalKey<Mob> ATTACK_KEY;

    public PeacefulMobAttack(MorsAeterna plugin) {
        this.plugin = plugin;
        this.ATTACK_KEY = GoalKey.of(Mob.class, new NamespacedKey(plugin, "attack_players"));
    }

    @EventHandler
    private void onPeacefulMobSpawn(CreatureSpawnEvent event) {
        if (event.getEntity() instanceof Mob mob && !(mob instanceof Enemy)) updateGoal(mob);
    }

    @EventHandler
    private void onChunkLoad(ChunkLoadEvent event) {
        if (!event.getWorld().equals(plugin.overworld())) return;
        // En Folia, ejecutamos la actualización en el hilo de la región del chunk
        Bukkit.getRegionScheduler().run(plugin, event.getWorld(), event.getChunk().getX(), event.getChunk().getZ(), task -> {
            for (Entity e : event.getChunk().getEntities())
                if (e instanceof Mob mob && !(mob instanceof Enemy)) updateGoal(mob);
        });
    }

    public void updateAllExistingMobs() {
        for (Chunk chunk : plugin.overworld().getLoadedChunks()) {
            Bukkit.getRegionScheduler().run(plugin, plugin.overworld(), chunk.getX(), chunk.getZ(), task -> {
                for (Entity e : chunk.getEntities()) {
                    if (e instanceof Mob mob && !(e instanceof Enemy)) {
                        updateGoal(mob); // Este method ya decide si poner o quitar según la fase
                    }
                }
            });
        }
    }

    private void updateGoal(Mob mob) {
        boolean hasGoal = Bukkit.getMobGoals().hasGoal(mob, ATTACK_KEY);
        if (plugin.getDifficultyPhase() >= 2) {
            if (!hasGoal) Bukkit.getMobGoals().addGoal(mob, 2, new NearestPlayerAttackGoal(mob));
        } else if (hasGoal) {
            Bukkit.getMobGoals().removeGoal(mob, ATTACK_KEY);
        }
    }

    private class NearestPlayerAttackGoal implements Goal<Mob> {
        private final Mob mob;
        private long lastAttack = 0;

        public NearestPlayerAttackGoal(Mob mob) { this.mob = mob; }

        @Override
        public boolean shouldActivate() {
            // Solo se activa si hay jugadores en un radio de 10 bloques
            return !mob.getWorld().getNearbyPlayers(mob.getLocation(), 16).isEmpty();
        }

        @Override
        public void tick() {
            // Buscamos al jugador más cercano
            Player target = mob.getWorld().getNearbyPlayers(mob.getLocation(), 16).stream().filter(p-> p.getGameMode() == GameMode.SURVIVAL || p.getGameMode() == GameMode.ADVENTURE).findFirst().orElse(null);
            if (target == null) return;

            // Movimiento: Obligamos al mob a ir hacia el jugador
            mob.getPathfinder().moveTo(target, 1.2);

            // Daño: Si está a menos de ~1.5 bloques (distancia al cuadrado < 2.5) y pasó 1 segundo
            if (mob.getLocation().distanceSquared(target.getLocation()) < 1 && System.currentTimeMillis() - lastAttack > 1000) {
                target.damage(2.0, mob);
                lastAttack = System.currentTimeMillis();
            }
        }

        @Override public @NonNull GoalKey<Mob> getKey() { return ATTACK_KEY; }
        @Override public @NonNull EnumSet<GoalType> getTypes() { return EnumSet.of(GoalType.TARGET, GoalType.MOVE); }
    }
}