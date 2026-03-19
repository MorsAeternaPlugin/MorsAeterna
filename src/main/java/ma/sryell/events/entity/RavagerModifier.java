package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.utils.MessageUtils;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Ravager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class RavagerModifier implements Listener {
    private final MorsAeterna plugin;

    public RavagerModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    private void onRavagerDeath(EntityDeathEvent event){
        if(!(event.getEntity() instanceof Ravager ravager)) return;
        if(plugin.getDifficultyPhase()<2.0) return;
        if(plugin.getDifficultyPhase()<2.5){
            if(Math.random() < 0.01){
                ravager.getWorld().dropItemNaturally(
                        ravager.getLocation(), new ItemStack(Material.TOTEM_OF_UNDYING)
                );
                MessageUtils.toConsoleMessage("[MorsAeterna] Ravager soltó un tótem de inmortalidad en " + ravager.getLocation()+"Con una probabilidad del 1%");
            }
        }
        else if(plugin.getDifficultyPhase()<4.0){
            if(Math.random() < 0.20){
                ravager.getWorld().dropItemNaturally(
                        ravager.getLocation(), new ItemStack(Material.TOTEM_OF_UNDYING)
                );
                MessageUtils.toConsoleMessage("[MorsAeterna] Ravager soltó un tótem de inmortalidad en " + ravager.getLocation()+"Con una probabilidad del 20%");
            }
        }
        else if(plugin.getDifficultyPhase()<5){
            ravager.getWorld().dropItemNaturally(
                    ravager.getLocation(), new ItemStack(Material
                            .TOTEM_OF_UNDYING)
            );
            MessageUtils.toConsoleMessage("[MorsAeterna] Ravager soltó un tótem de inmortalidad en " + ravager.getLocation()+"Con una probabilidad del 100%");
        }
    }
    @EventHandler
    private void onRavagerSpawn(CreatureSpawnEvent event){
        if(!(event.getEntity() instanceof Ravager ravager)) return;
        if(plugin.getDifficultyPhase()<2.5) return;
        if(plugin.getDifficultyPhase()<4.0){
            ravager.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 100, 1, true, true));
            ravager.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0, true, true));
        }
        else if(plugin.getDifficultyPhase()>=4.0){
            AttributeInstance attr = ravager.getAttribute(Attribute.MAX_HEALTH);
            if (attr != null) {
                attr.setBaseValue(500.0);
            }
            ravager.setHealth(500);
            ravager.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 100, 1, true, true));
            ravager.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 1, true, true));

        }
    }
}
