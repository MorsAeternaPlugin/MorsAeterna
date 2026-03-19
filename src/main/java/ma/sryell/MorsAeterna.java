package ma.sryell;

import ma.sryell.commands.MainCommand;
import ma.sryell.config.MainConfigManager;
import ma.sryell.data.MainDataManager;
import ma.sryell.events.entity.*;
import ma.sryell.events.player.PlayerDeath;
import ma.sryell.events.player.PlayerSleep;
import ma.sryell.events.player.TotemPercentage;
import ma.sryell.mobs.MobRegistry;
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
    private MobCapModifier mobCapModifier;
    private PeacefulMobAttack peacefulMobAttack;
    private PigZombieAngry pigZombieAngry;
    private RavagerModifier ravagerModifier;
    private PhantomModifier phantomModifier;
    private SlimeModifier slimeModifier;
    private MagmaCubeModifier magmaCubeModifier;
    private GhastModifier ghastModifier;
    private RemoveMobDrops removeMobDrops;
    private TotemPercentage totemPercentage;


    @Override
    public void onEnable() {
        // 1. Inicializar Managers de Datos (Lo primero siempre)
        this.mainDataManager = new MainDataManager(this);
        this.mainConfigManager = new MainConfigManager(this);
        this.mainConfigManager.loadConfig();

        // 2. Inicializar Variables de Estado
        this.overworld = Bukkit.getWorlds().getFirst();
        this.serverDay = new ServerDay(this);
        this.deathTrainVariable = new DeathTrain(this);
        this.deathTrainGlobal = new ma.sryell.events.global.DeathTrain(this);
        this.mobCapModifier = new MobCapModifier(this);
        this.peacefulMobAttack = new PeacefulMobAttack(this);
        this.pigZombieAngry = new PigZombieAngry(this);
        this.ravagerModifier = new RavagerModifier(this);
        this.phantomModifier = new PhantomModifier(this);
        this.slimeModifier = new SlimeModifier(this);
        this.magmaCubeModifier = new MagmaCubeModifier(this);
        this.ghastModifier = new GhastModifier(this);
        this.removeMobDrops = new RemoveMobDrops(this);
        this.totemPercentage = new TotemPercentage(this);

        // 3. Cargar datos del disco a la RAM
        this.deathTrainVariable.loadFromDisk();

        // 4. Registro de Componentes
        registerCommands();
        registerEvents();

        // 5. Tareas de Inicio
        setupWorldDefaults();
        verifyDeathTrain();
        this.mobCapModifier.update();

        MessageUtils.toConsoleMessage(prefix + "<white>Ha sido activado correctamente.");
    }

    @Override
    public void onDisable() {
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
        MobRegistry.init();
        pm.registerEvents(new DeathTrainEntityEffects(this), this);
        pm.registerEvents(new SpiderModifier(this), this);
        pm.registerEvents(peacefulMobAttack, this);
        pm.registerEvents(pigZombieAngry, this);
        pm.registerEvents(ravagerModifier, this);
        pm.registerEvents(removeMobDrops, this);
        pm.registerEvents(phantomModifier, this);
        pm.registerEvents(slimeModifier, this);
        pm.registerEvents(magmaCubeModifier, this);
        pm.registerEvents(ghastModifier, this);
        pm.registerEvents(totemPercentage, this);
    }

    private void setupWorldDefaults() {
        // Configuración inicial del mundo para Folia
        Bukkit.getGlobalRegionScheduler().run(this, task ->
                overworld.setGameRule(GameRules.PLAYERS_SLEEPING_PERCENTAGE, 101)
        );
    }

    public void verifyDeathTrain() {
        if (deathTrainVariable.getDeathTrainDuration() > 0) {
            MessageUtils.toConsoleMessage("El DeathTrain está activo, reanudando...");
            deathTrainGlobal.startDeathTrain();
            MessageUtils.toConsoleMessage("El DeathTrain ha sido activado exitosamente");
        }else{
            MessageUtils.toConsoleMessage("El DeathTrain NO está activo");
        }
    }

    // Getters (Encapsulamiento)

    public MainDataManager mainDataManager() {
        return mainDataManager;
    }

    public MainConfigManager mainConfigManager() {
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

    public MobCapModifier mobCap() {
        return mobCapModifier;
    }


    public double getDifficultyPhase() {
        return mainConfigManager.getCurrentPhase();
    }

    public int deathTrainLevel() {
        double multiplier = mainConfigManager().getDeathTrainCycle();
        int deathTrainCycleDays = (int) Math.max(1, Math.round(mainConfigManager.getDifficultyChangesCycle() * multiplier));
        return serverDay().getServerDay() / deathTrainCycleDays;
    }

    public PeacefulMobAttack peacefulMobAttack(){return peacefulMobAttack;}
    public PigZombieAngry pigZombieAngry(){return pigZombieAngry;}
    public RavagerModifier ravagerDropsAndSpawn(){return ravagerModifier;}
    public PhantomModifier phantomSpawn(){return phantomModifier;}
    public RemoveMobDrops removeMobDrops(){return removeMobDrops;}
    public TotemPercentage totemPercentage(){return totemPercentage;}

}