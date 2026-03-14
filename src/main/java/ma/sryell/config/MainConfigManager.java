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

    public void loadConfig() { // Method para cargar la información en config.yml
        FileConfiguration config = configFile.getConfig();
        serverDay = config.getInt("config.server_day");
        difficultyChangesCycle = config.getInt("config.difficulty_changes_cycle");
        deathTrainCycle = config.getDouble("config.death_train_cycle");
        isSpiderPotionEffects = config.getBoolean("debug.spider_potion_effects");
        isMonsterDeathTrainEffects = config.getBoolean("debug.monster_deathtrain_effects");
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

    public boolean isMonsterDeathTrainEffects() {
        return isMonsterDeathTrainEffects;
    }
    public boolean isSpiderPotionEffects() {
        return isSpiderPotionEffects;
    }

    public int getDifficultyChangesCycle() {
        return difficultyChangesCycle;
    }

    public double getDeathTrainCycle() {
        return deathTrainCycle;
    }

    public int getCurrentPhase(int serverDay) {
        return serverDay / getDifficultyChangesCycle();
    }

    // Día en que inicia el DeathTrain según el ciclo configurado
    public int getDeathTrainStartDay() {
        return (int) (getDifficultyChangesCycle() * getDeathTrainCycle());
    }

}
