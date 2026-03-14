package ma.sryell.commands;

import ma.sryell.MorsAeterna;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static ma.sryell.utils.MessageUtils.parse;
import static ma.sryell.utils.TimeUtils.formatTime;

public class DeathTrain implements CommandExecutor, TabCompleter {
    private final MorsAeterna plugin;

    public DeathTrain(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length >= 1) {
            // Define ticks al DeathTrain
            if (args[0].equalsIgnoreCase("set") && args[1].matches("\\d+")) { // Segundo argumento verifica si el argumento tiene solo ints
                int ticksToSet = Integer.parseInt(args[1]); // Convierte el String a un Int para pasarlo al method
                plugin.deathTrainVariable().setDeathTrainDuration(ticksToSet); // Llamada al method de Definir duración de deathTrainVariable
                plugin.verifyDeathTrain();
                sender.sendMessage(parse("<white>Han sido seteados <yellow>" + ticksToSet + " <white>ticks. Total: <yellow>" + plugin.deathTrainVariable().getDeathTrainDuration()));
                return true;
            }
            // Añadir ticks al DeathTrain
            else if (args[0].equalsIgnoreCase("add") && args[1].matches("\\d+")) { // Segundo argumento verifica si el argumento tiene solo ints
                int ticksToAdd = Integer.parseInt(args[1]); // Convierte el String a un Int para pasarlo al method
                plugin.deathTrainVariable().addDeathTrainDuration(ticksToAdd); // Llamada al method de Sumar duración de deathTrainVariable
                sender.sendMessage(parse("<white>Han sido añadidos <yellow>" + ticksToAdd + " <white>ticks. Total: <yellow>" + plugin.deathTrainVariable().getDeathTrainDuration()));
                plugin.verifyDeathTrain();
                return true;
            }

            // Quitar ticks al DeathTrain
            else if (args[0].equalsIgnoreCase("remove") && args[1].matches("\\d+")) { // Segundo argumento verifica si el argumento tiene solo ints
                int ticksToRemove = Integer.parseInt(args[1]); // Convierte el String a un Int para pasarlo al method
                plugin.deathTrainVariable().removeDeathTrainDuration(ticksToRemove); // Llamada al method de Restar duración de deathTrainVariable
                sender.sendMessage(parse("<white>Han sido removidos <yellow>" + ticksToRemove + " <white>ticks. Total: <yellow>" + plugin.deathTrainVariable().getDeathTrainDuration()));
                return true;
            }

            // Quitar DeathTrain
            else if (args[0].equalsIgnoreCase("clear")) { // Segundo argumento verifica si el argumento tiene solo ints
                plugin.deathTrainVariable().setDeathTrainRunning(false);
                plugin.deathTrainVariable().setDeathTrainDuration(0);
                sender.sendMessage(parse("<white>El deathtrain se ha <red>detenido"));
                return true;
            }

            // Obtener ticks restantes del DeathTrain
            else if (args[0].equalsIgnoreCase("get") && args[1].equalsIgnoreCase("duration")) {
                sender.sendMessage(parse("<aqua>Duracion restante del DeathTrain: "));
                sender.sendMessage(parse("<yellow>Ticks: <white>" + plugin.deathTrainVariable().getDeathTrainDuration()));
                sender.sendMessage(parse("<yellow>Tiempo normal: <white>" + formatTime(plugin.deathTrainVariable().getDeathTrainDuration() / 20)));
                return true;
            } else {
                sender.sendMessage(parse("<red>Argumentos incorrectos"));
            }
        }
        return false;
    }

    // Method para completar el comando con TAB
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        List<String> completions = new ArrayList<>(); // Lista de palabras de autocompletado
        List<String> commands = new ArrayList<>(); // Lista de los comandos
        if (args.length == 1) {
            commands.add("set");
            commands.add("add"); // Añade a la lista los comandos disponibles
            commands.add("remove");
            commands.add("clear");
            commands.add("get");
            for (String c : commands) { // For each que recorre la lista de comandos
                if (args[0].isEmpty() || c.startsWith(args[0].toLowerCase())) {
                    completions.add(c); // Por cada comando se registra una palabra de autocompletado
                }
            }
            return completions; // Devuelve los completados
        } else {
            if (args[0].equalsIgnoreCase("get") && args.length == 2) { // Si el usuario coloca /deathtrain get, en el autocompletado se muestra "duration"
                commands.add("duration");
                completions.addAll(commands);
            }
            return completions; // Devuelve los completados
        }
    }
}
