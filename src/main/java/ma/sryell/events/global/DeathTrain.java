package ma.sryell.events.global;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import ma.sryell.MorsAeterna;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

import static ma.sryell.utils.MessageUtils.toAllPlayersActionBar;
import static ma.sryell.utils.MessageUtils.toAllPlayersTitle;
import static ma.sryell.utils.TimeUtils.formatTime;

public class DeathTrain {

    private final MorsAeterna plugin;
    private final World overworld;
    private ScheduledTask currentTask = null;

    public DeathTrain(MorsAeterna plugin) {
        this.plugin = plugin;
        this.overworld = plugin.overworld();
    }

    public void startDeathTrain() {// Method que inicia el DeathTrain
        if (currentTask != null) currentTask.cancel();
        plugin.deathTrainVariable().setDeathTrainRunning(true); // Al llamarse, se coloca en true para que el evento no se vuelva a activar si un jugador muere y ya hay deathtrain

        // Establece la tormenta para el overworld
        Bukkit.getGlobalRegionScheduler().run(plugin, task -> {
            overworld.setStorm(true);
            overworld.setThundering(true);
            overworld.setWeatherDuration(plugin.deathTrainVariable().getDeathTrainDuration());
            overworld.setThunderDuration(plugin.deathTrainVariable().getDeathTrainDuration());
        });

        currentTask = Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, task -> { // Crea un scheduler con el method GlobalRegionScheduler para soporte de folia (ver el final de este scheduler para más información)

            // Method run necesario para que el scheduler avance
            if (plugin.deathTrainVariable().getDeathTrainDuration() > 0) { // Si los ticks del deathtrain > 0 (O lo que es lo mismo, sí el deathTrainVariable está activo)
                overworld.setWeatherDuration(plugin.deathTrainVariable().getDeathTrainDuration()); // Constantemente se coloca la duración de la tormenta para forzar que esté siempre activa y que no se apague antes de tiempo
                toAllPlayersActionBar("<red>Tiempo restante: <white>" + formatTime(plugin.deathTrainVariable().getDeathTrainDuration() / 20)); // Action bar constante que le dice a los jugadores el tiempo de tormenta que falta
                plugin.deathTrainVariable().removeDeathTrainDuration(20); // Reduce 20 ticks (1 segundo) a la duración del deathtrain
            } else {
                stopDeathTrain();
                task.cancel(); // Termina el Scheduler
                currentTask = null;
            }
        }, 1L, 20L); // Inicia con un delay de 1 ticks (Por folia), y se ejecuta cada 20 ticks (1 segundo)
    }

    public void sendDeathTrainTitle(Player player) { // Method que manda el título a todos los jugadores (Ver la clase MessageUtils y TimeUtils para más información)
        if (plugin.deathTrainVariable().isDeathTrainRunning())
            toAllPlayersTitle("<dark_red> " + player.getName() + " ha muerto...", "<white>Ahora el <red>Deathtrain <white>es de <red>" + formatTime(plugin.deathTrainVariable().getDeathTrainDuration() / 20), 30, 80, 10);
        else
            toAllPlayersTitle("<dark_red> " + player.getName() + " ha muerto...", "<white>Comienza el <red>Deathtrain <white>es de <red>" + formatTime(plugin.deathTrainVariable().getDeathTrainDuration() / 20), 30, 80, 10);
    }

    public void verifyDeathTrainAtDeath() { // Method que verifica si el deathTrainVariable ya está activo al momento de la muerte
        if (!plugin.deathTrainVariable().isDeathTrainRunning()) { // Si y solo si NO lo está:
            plugin.deathTrainGlobal().startDeathTrain(); // Activa el deathTrainVariable
        }
    }

    public void stopDeathTrain() {
        if (currentTask != null) {
            currentTask.cancel();
            currentTask = null;
        }
        plugin.deathTrainVariable().setDeathTrainRunning(false); // Desactiva el estado de deathTrainVariable para que el sistema inicie de 0
        plugin.deathTrainVariable().saveToDisk();

        toAllPlayersActionBar("<aqua>¡La tormenta ha terminado! <yellow>El sol asoma de nuevo... "); // ActionBar que se ejecuta una sola vez para indicar que el deathTrainVariable ha finalizado

        // Establece el tiempo normal para el overworld
        overworld.setStorm(false);
        overworld.setThundering(false);
        overworld.setThunderDuration(0);
        overworld.setWeatherDuration(0);
    }
}
