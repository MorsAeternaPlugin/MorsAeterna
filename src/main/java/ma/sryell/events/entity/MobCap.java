package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.SpawnCategory;

public class MobCap {
    private static final int DEFAULT_MOB_CAP = 70; // 70 es el número por defecto de minecraft
    private final World overworld;
    private final MorsAeterna plugin;

    public MobCap(MorsAeterna plugin) {
        this.plugin = plugin;
        this.overworld = plugin.overworld();
    }

    public void update() {
        int phase = plugin.difficultyPhase();
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> {
            int serverDay = plugin.serverDay().getServerDay(); // Al llamar al method obtiene el valor del día
            if (phase<1)
                overworld.setSpawnLimit(SpawnCategory.MONSTER, DEFAULT_MOB_CAP); // Si es <1 la mobcap es normal
            else
                overworld.setSpawnLimit(SpawnCategory.MONSTER, DEFAULT_MOB_CAP * 2); // Si el día es >10 Dúplica la mobcap
            // toConsoleMessage("Mobcap seteada a: " + overworld.getSpawnLimit(SpawnCategory.MONSTER)); // LINEA DE DEPURACIÓN, SE ELIMINARÁ DESPUES
        });
    }
}