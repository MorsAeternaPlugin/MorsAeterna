package ma.sryell;

import ma.sryell.commands.MainCommand;
import ma.sryell.config.MainConfigManager;
import ma.sryell.data.MainDataManager;
import ma.sryell.events.entity.EntityOnDeathTrain;
import ma.sryell.events.entity.MobCap;
import ma.sryell.events.entity.SpiderEffects;
import ma.sryell.events.player.PlayerDeath;
import ma.sryell.events.player.PlayerSleep;
import ma.sryell.utils.MessageUtils;
import ma.sryell.variables.DeathTrain;
import ma.sryell.variables.ServerDay;
import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.World;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public class MorsAeterna extends JavaPlugin {

    // Usamos MiniMessage en el prefix
    public static final String prefix = "<gray>[<blue><bold>MorsAeterna<reset><gray>] ";

    // Managers y Variables
    private MainDataManager mainDataManager;
    private MainConfigManager mainConfigManager;
    private World overworld;
    private ServerDay serverDay;
    private DeathTrain deathTrainVariable;
    private ma.sryell.events.global.DeathTrain deathTrainGlobal;
    private MobCap mobCap;

    @Override
    public void onEnable() {
        // 1. Inicializar Managers de Datos (Lo primero siempre)
        this.mainDataManager = new MainDataManager(this);
        this.mainConfigManager = new MainConfigManager(this);
        this.mainConfigManager.loadConfig();

        // 2. Inicializar Variables de Estado
        this.overworld = Bukkit.getWorlds().get(0);
        this.serverDay = new ServerDay(this);
        this.deathTrainVariable = new DeathTrain(this);
        this.deathTrainGlobal = new ma.sryell.events.global.DeathTrain(this);
        this.mobCap = new MobCap(this);

        // 3. Cargar datos del disco a la RAM
        this.deathTrainVariable.loadFromDisk();

        // 4. Registro de Componentes
        registerCommands();
        registerEvents();

        // 5. Tareas de Inicio
        setupWorldDefaults();
        verifyDeathTrain();
        this.mobCap.update();

        MessageUtils.toConsoleMessage(prefix + "<white>Ha sido activado correctamente.");
    }

    @Override
    public void onDisable() {
        // Guardar todo antes de apagar
        this.deathTrainVariable.saveToDisk();
        MessageUtils.toConsoleMessage(prefix + "<red>Ha sido desactivado.");
    }

    private void registerCommands() {
        Objects.requireNonNull(getCommand("morsaeterna")).setExecutor(new MainCommand(this));
        Objects.requireNonNull(getCommand("deathtrain")).setExecutor(new ma.sryell.commands.DeathTrain(this));
        Objects.requireNonNull(getCommand("serverday")).setExecutor(new ma.sryell.commands.ServerDay(this));
    }

    private void registerEvents() {
        var pm = getServer().getPluginManager();

        // Eventos de Jugador
        pm.registerEvents(new PlayerDeath(this), this);
        pm.registerEvents(new PlayerSleep(this), this);

        // Eventos de Entidades
        pm.registerEvents(new EntityOnDeathTrain(this), this);
        pm.registerEvents(new SpiderEffects(this), this);
    }

    private void setupWorldDefaults() {
        // Configuración inicial del mundo para Folia
        Bukkit.getGlobalRegionScheduler().run(this, task ->
                overworld.setGameRule(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101)
        );
    }

    public void verifyDeathTrain() {
        if (deathTrainVariable.getDeathTrainDuration() > 0) {
            deathTrainGlobal.startDeathTrain();
        }
    }

    // Getters (Encapsulamiento)

    public MainDataManager getMainDataManager() {
        return mainDataManager;
    }

    public MainConfigManager getMainConfigManager() {
        return mainConfigManager;
    }


    public World overworld() {
        return overworld;
    }

    public ServerDay serverDay() {
        return serverDay;
    }

    public DeathTrain deathTrainVariable() {
        return deathTrainVariable;
    }

    public ma.sryell.events.global.DeathTrain deathTrainGlobal() {
        return deathTrainGlobal;
    }

    public MobCap mobCap() {
        return mobCap;
    }

    /** Tamaño del ciclo de dificultad (ej: 10 días) */
    public int difficultyChangesCycle() {
        return Math.max(1, getMainConfigManager().getDifficultyChangesCycle());
    }

    /** Tamaño del ciclo del DeathTrain (ej: 25 días si cycle=10 y multiplier=2.5) */
    public int deathTrainCycleDays() {
        double multiplier = getMainConfigManager().getDeathTrainCycle();
        return (int) Math.max(1, Math.round(difficultyChangesCycle() * multiplier));
    }

    /** Fase de dificultad general (0, 1, 2...) basada en el ciclo de 10 días */
    public int difficultyPhase() {
        return serverDay().getServerDay() / difficultyChangesCycle();
    }

    /** Nivel del DeathTrain (0, 1, 2...) basado en el ciclo de 25 días */
    public int deathTrainLevel() {
        return serverDay().getServerDay() / deathTrainCycleDays();
    }

}