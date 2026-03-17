package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.Set;

public class RemoveMobDrops implements Listener {
    MorsAeterna plugin;
    public RemoveMobDrops(MorsAeterna plugin){
        this.plugin = plugin;
    }

    @EventHandler
    public void onMobDeath(EntityDeathEvent event) {
        if(plugin.getDifficultyPhase()<2.0) return;
        if (blockedDrops.contains(event.getEntityType())) {
            event.getDrops().clear();
            event.setDroppedExp(0);
        }
    }

    private final Set<EntityType> blockedDrops = Set.of(
            EntityType.IRON_GOLEM,
            EntityType.ZOMBIFIED_PIGLIN,
            EntityType.GHAST,
            EntityType.GUARDIAN,
            EntityType.MAGMA_CUBE,
            EntityType.ENDERMAN,
            EntityType.WITCH,
            EntityType.WITHER_SKELETON,
            EntityType.EVOKER,
            EntityType.PHANTOM,
            EntityType.SLIME,
            EntityType.DROWNED,
            EntityType.BLAZE
    );


}
