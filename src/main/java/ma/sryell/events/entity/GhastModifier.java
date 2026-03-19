package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.mobs.MobRegistry;
import ma.sryell.utils.MessageUtils;
import org.bukkit.entity.Ghast;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class GhastModifier implements Listener {
    private final MorsAeterna plugin;
    public GhastModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onGhastSpawn(CreatureSpawnEvent event) {
        if(plugin.getDifficultyPhase()<2) return;
        if (!(event.getEntity() instanceof Ghast demonicGhast)) return;
        MobRegistry.GHAST_MODIFIER.applyRandom(demonicGhast);
        MessageUtils.toConsoleMessage("Ghast spawneado con los siguientes valores: ");
        MessageUtils.toConsoleMessage("Vida: "+demonicGhast.getHealth());
        MessageUtils.toConsoleMessage("Daño de explosión: "+demonicGhast.getExplosionPower());
    }
}
