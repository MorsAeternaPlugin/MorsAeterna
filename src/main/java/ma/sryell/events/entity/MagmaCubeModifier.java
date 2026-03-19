package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.mobs.MobRegistry;
import ma.sryell.utils.MessageUtils;
import ma.sryell.utils.SpawnUtils;
import org.bukkit.entity.MagmaCube;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class MagmaCubeModifier implements Listener {
    private final MorsAeterna plugin;
    public MagmaCubeModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onMagmaCubeSpawn(CreatureSpawnEvent event) {
        if(plugin.getDifficultyPhase()<2) return;
        if (!(event.getEntity() instanceof MagmaCube gigaMagmaCube)) return;
        if (SpawnUtils.isFreeSpace(gigaMagmaCube.getLocation(), gigaMagmaCube.getSize())){
            event.setCancelled(true);
            MessageUtils.toConsoleMessage("Cancelado spawn de MagmaCube en "+ gigaMagmaCube.getLocation());
        }
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (reason == CreatureSpawnEvent.SpawnReason.SLIME_SPLIT) return;
        MobRegistry.MAGMACUBE_MODIFIER.applyRandom(gigaMagmaCube);
    }
}
