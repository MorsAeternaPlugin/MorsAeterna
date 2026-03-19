package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.mobs.MobRegistry;
import org.bukkit.entity.Phantom;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class PhantomModifier implements Listener {
    private final MorsAeterna plugin;
    public PhantomModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onPhantomSpawn(CreatureSpawnEvent event) {
        if(plugin.getDifficultyPhase()<2) return;
        if (!(event.getEntity() instanceof Phantom phantom)) return;
        MobRegistry.PHANTOM_MODIFIER.applyRandom(phantom);
    }
}
