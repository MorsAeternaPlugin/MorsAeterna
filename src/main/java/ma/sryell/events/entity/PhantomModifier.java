package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Phantom;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;

public class PhantomModifier implements Listener {
    private final MorsAeterna plugin;
    public PhantomModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }
    @EventHandler
    public void onPhantomSpawn(EntitySpawnEvent event) {
        if(plugin.getDifficultyPhase()<2) return;
        if (!(event.getEntity() instanceof Phantom phantom)) return;

        phantom.setSize(10);

        AttributeInstance attr = phantom.getAttribute(Attribute.MAX_HEALTH);
        if (attr != null) {
            attr.setBaseValue(attr.getBaseValue() * 2);
        }
        assert attr != null;
        phantom.setHealth(attr.getBaseValue());
    }
}
