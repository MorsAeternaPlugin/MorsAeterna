package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import ma.sryell.mobs.MobRegistry;
import ma.sryell.mobs.MobTemplate;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static ma.sryell.utils.MessageUtils.toConsoleMessage;

public class SpiderModifier implements Listener {
    public static final Random RANDOM = new Random();
    private static final Integer[] INDEX = {0, 1, 2, 3, 4, 5, 6, 7};
    // Lista con todos los posibles efectos (Ver cambios en: https://permadeath.fandom.com/es/wiki/Cambios_de_dificultad#D%C3%ADa_10-19)
    private static final List<PotionEffect> POSSIBLE_EFFECTS = List.of(
            new PotionEffect(PotionEffectType.SPEED, PotionEffect.INFINITE_DURATION, 2),         // Velocidad 3
            new PotionEffect(PotionEffectType.REGENERATION, PotionEffect.INFINITE_DURATION, 3),  // Regeneración 4
            new PotionEffect(PotionEffectType.STRENGTH, PotionEffect.INFINITE_DURATION, 3),      // Fuerza 4
            new PotionEffect(PotionEffectType.JUMP_BOOST, PotionEffect.INFINITE_DURATION, 4),    // Salto 5
            new PotionEffect(PotionEffectType.GLOWING, PotionEffect.INFINITE_DURATION, 0),       // Brillo
            new PotionEffect(PotionEffectType.INVISIBILITY, PotionEffect.INFINITE_DURATION, 0),  // Invisibilidad
            new PotionEffect(PotionEffectType.SLOW_FALLING, PotionEffect.INFINITE_DURATION, 0),  // Caída lenta
            new PotionEffect(PotionEffectType.RESISTANCE, PotionEffect.INFINITE_DURATION, 2)     // Resistencia 3
    );
    private final MorsAeterna plugin;

    public SpiderModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    private static void shuffleIndices() {
        // Fisher-Yates: intercambia posiciones aleatoriamente
        for (int i = INDEX.length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            Integer temp = INDEX[i];
            INDEX[i] = INDEX[j];
            INDEX[j] = temp;
        }
    }

    @EventHandler
    public void onSpiderSpawn(CreatureSpawnEvent event) {
        double phase = plugin.getDifficultyPhase();
        if (phase < 1) return; // Solo después del día 10
        if (event.getEntityType() != EntityType.SPIDER && event.getEntityType() != EntityType.CAVE_SPIDER)
            return; // Verifica si son arañas

        Spider spider = (Spider) event.getEntity(); // El objeto spider se utilizará para manejar la entidad

        int amount;
        if (phase <2 ) amount = RANDOM.nextInt(3) + 1; // Esto se traduce en "De 1 a 3 efectos"
        else if (phase <3) amount = RANDOM.nextInt(3) + 3; // Esto se traduce en "De 3 a 5 efectos"
        else amount = 5;

        shuffleIndices();
        for (int i = 0; i < amount; i++) {
            spider.addPotionEffect(POSSIBLE_EFFECTS.get(INDEX[i]));
        }
        if (plugin.mainConfigManager().isSpiderPotionEffects()) {
            toConsoleMessage(MorsAeterna.prefix + spider.getType().name() + " ha aparecido con los efectos: " + spider.getActivePotionEffects());
        }
    }

    @EventHandler
    public void forSpiderJockeySpawn(CreatureSpawnEvent event) {
        if (plugin.getDifficultyPhase() < 2) return;
        if (!(event.getEntity() instanceof Spider spider)) return;

        // remover pasajeros previos por seguridad
        for (Entity passenger : spider.getPassengers()) passenger.remove();

        // elegir plantilla (tu method pickRandomTemplate o similar)
        Optional<MobTemplate<?>> opt = MobRegistry.SPIDER_JOCKEY.pickRandomTemplate();
        if (opt.isEmpty()) return;
        MobTemplate<?> template = opt.get();

        // obtener la clase para spawn (usa el nuevo method)
        Class<? extends Entity> spawnClass = template.getSpawnClass();

        // spawn directo de la clase elegida
        Entity spawned = spider.getWorld().spawn(spider.getLocation(), spawnClass);

        // aplicar la plantilla (tu apply hace el cast interno)
        template.apply(spawned);

        // montar (comprobar que no estén muertos)
        if (!spider.isDead() && !spawned.isDead()) {
            spider.addPassenger(spawned);
        }
    }
}
