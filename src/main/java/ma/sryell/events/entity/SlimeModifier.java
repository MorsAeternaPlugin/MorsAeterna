package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.mobs.MobRegistry;
import ma.sryell.utils.SpawnUtils;
import org.bukkit.entity.Slime;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class SlimeModifier implements Listener {
    private final MorsAeterna plugin;
    public SlimeModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onSlimeSpawn(CreatureSpawnEvent event) {
        if(plugin.getDifficultyPhase()<2) return;
        if (!(event.getEntity() instanceof Slime gigaSlime)) return;
        if (SpawnUtils.isFreeSpace(gigaSlime.getLocation(), gigaSlime.getSize())){
            event.setCancelled(true);

        }
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (reason == CreatureSpawnEvent.SpawnReason.SLIME_SPLIT) return;
        MobRegistry.SLIME_MODIFIER.applyRandom(gigaSlime);
    }
}