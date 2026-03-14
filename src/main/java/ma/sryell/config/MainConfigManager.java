package ma.sryell.config;

import ma.sryell.CustomFileManager;
import ma.sryell.MorsAeterna;
import org.bukkit.configuration.file.FileConfiguration;

public class MainConfigManager {
    private final CustomFileManager configFile;
    private int serverDay;
    private int difficultyChangesCycle;
    private double deathTrainCycle;
    private boolean isSpiderPotionEffects;
    private boolean isMonsterDeathTrainEffects;


    public MainConfigManager(MorsAeterna plugin) {
        configFile = new CustomFileManager("config.yml", null, plugin, false);
        configFile.registerConfig();
    }

    public void loadConfig() {
        FileConfiguration config = configFile.getConfig();
        serverDay = Math.max(1, config.getInt("config.server_day"));
        difficultyChangesCycle = Math.max(1, config.getInt("config.difficulty_changes_cycle"));
        deathTrainCycle = Math.max(0.1, config.getDouble("config.death_train_cycle"));
        isSpiderPotionEffects = config.getBoolean("debug.spider_potion_effects");
        isMonsterDeathTrainEffects = config.getBoolean("debug.monster_deathtrain_effects");

        // Validación adicional
        if (serverDay <= 0) serverDay = 1;
        if (difficultyChangesCycle <= 0) difficultyChangesCycle = 10;
        if (deathTrainCycle <= 0) deathTrainCycle = 2.5;

    }

    public void reloadConfig() { // Method para recargar la información en config.yml
        configFile.reloadConfig();
        loadConfig();
    }

    public void saveConfig() {
        configFile.saveConfig();
    }

    public int getServerDay() {
        return serverDay;
    } // Method para obtener la información de serverDay en config.yml

    public void setServerDay(int serverDay) { // Method para definir la variable de serverDay en config.yml
        this.serverDay = serverDay;
        configFile.getConfig().set("config.server_day", serverDay);
        configFile.saveConfig();
    }

    public int getDifficultyChangesCycle() {
        return difficultyChangesCycle;
    }

    public void setDifficultyChangesCycle(int difficultyChangesCycle) { // Method para definir la variable de difficulty_changes_cycle en config.yml
        this.difficultyChangesCycle = difficultyChangesCycle;
        configFile.getConfig().set("config.difficulty_changes_cycle", difficultyChangesCycle);
        configFile.saveConfig();
    }

    public double getDeathTrainCycle() {
        return deathTrainCycle;
    }
    public void setDeathTrainCycle(double deathTrainCycle) {
        this.deathTrainCycle = deathTrainCycle;
        configFile.getConfig().set("config.death_train_cycle", deathTrainCycle);
        configFile.saveConfig();
    }

    public boolean isMonsterDeathTrainEffects() {
        return isMonsterDeathTrainEffects;
    }
    public void setMonsterDeathTrainEffects(boolean monsterDeathTrainEffects){
        isMonsterDeathTrainEffects = monsterDeathTrainEffects;
        configFile.getConfig().set("debug.monster_deathtrain_effects", monsterDeathTrainEffects);
        configFile.saveConfig();
    }
    public boolean isSpiderPotionEffects() {
        return isSpiderPotionEffects;
    }
    public void setSpiderPotionEffects(boolean spiderPotionEffects) {
        isSpiderPotionEffects = spiderPotionEffects;
        configFile.getConfig().set("debug.spider_potion_effects",  spiderPotionEffects);
        configFile.saveConfig();
    }

    public int getCurrentPhase() {
        return serverDay / getDifficultyChangesCycle();
    }

}
