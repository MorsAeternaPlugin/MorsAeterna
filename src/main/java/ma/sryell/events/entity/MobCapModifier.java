package ma.sryell.events.entity;

import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.SpawnCategory;

public class MobCapModifier {
    private static final int DEFAULT_MOB_CAP = 70; // 70 es el número por defecto de minecraft
    private final MorsAeterna plugin;

    public MobCapModifier(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    public void update() {
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> {
            for(World world : Bukkit.getWorlds()){
                if(plugin.getDifficultyPhase()<1)world.setSpawnLimit(SpawnCategory.MONSTER,DEFAULT_MOB_CAP);
                else world.setSpawnLimit(SpawnCategory.MONSTER,DEFAULT_MOB_CAP*2);
            }
        });
    }
}