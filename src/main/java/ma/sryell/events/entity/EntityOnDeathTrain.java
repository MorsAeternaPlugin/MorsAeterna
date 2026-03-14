package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import static ma.sryell.utils.MessageUtils.toConsoleMessage;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class EntityOnDeathTrain implements Listener {
    private static final PotionEffectType[] EFFECTS = {
            PotionEffectType.RESISTANCE,
            PotionEffectType.SPEED,
            PotionEffectType.STRENGTH
    };
    private final MorsAeterna plugin;
    private final int serverDay;

    public EntityOnDeathTrain(MorsAeterna plugin) {
        this.plugin = plugin;
        this.serverDay = plugin.serverDay().getServerDay();
    }

    @EventHandler
    public void triggerMobEffects(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof Enemy enemy) || !plugin.deathTrainVariable().isDeathTrainRunning())
            return; // Verifica si: La entidad NO es instancia de un Enemigo, O si el deathTrainVariable NO está activo, de cumplirse alguna de las dos condiciones, el código NO se ejecutará
        int amplifier;
        if (plugin.deathTrainLevel() == 0) return; // Si el PRIMER ciclo del deathTrain está activo, el resto del código NO se ejecutará
        else if (plugin.deathTrainLevel() == 1) amplifier = 0; // Aplica todos los efectos a nivel 1
        else if (plugin.deathTrainLevel() == 2) amplifier = 1; // Aplica todos los efectos a nivel 2
        else if (plugin.deathTrainLevel() == 3) amplifier = 2; // Aplica todos los efectos a nivel 3
        else amplifier = 3; // Aplica todos los efectos a nivel 4

        // Bucle For Each que añade los efectos correspondientes
        for (PotionEffectType type : EFFECTS) {
            enemy.addPotionEffect(new PotionEffect(type, PotionEffect.INFINITE_DURATION, amplifier, true, true));
        }
        if(plugin.getMainConfigManager().isMonsterDeathTrainEffects()){
            toConsoleMessage(MorsAeterna.prefix + enemy.getType().name() + " Ha aparecido con los siguientes efectos: " + enemy.getActivePotionEffects()); // Envía un mensaje de confirmación para saber si el efecto se aplicó correctamente
        }
    }
}