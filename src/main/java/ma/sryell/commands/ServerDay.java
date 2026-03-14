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

public class ServerDay implements CommandExecutor, TabCompleter {
    private final MorsAeterna plugin;

    public ServerDay(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length >= 1) {
            // Define la variable serverDay
            if (args[0].equalsIgnoreCase("set") && args[1].matches("\\d+")) {
                int dayToSet = Integer.parseInt(args[1]);
                plugin.serverDay().setServerDay(dayToSet);
                sender.sendMessage(parse("<white>El Dia actual ahora es: <yellow>" + plugin.serverDay().getServerDay()));
                return true;

            }
            // Añada días a la variable serverDay
            else if (args[0].equalsIgnoreCase("add") && args[1].matches("\\d+")) {
                int dayToAdd = Integer.parseInt(args[1]);
                plugin.serverDay().addServerDay(dayToAdd);
                sender.sendMessage(parse("<white>Se ha(n) añadido <yellow>" + dayToAdd + " dia(s) <white>al servidor. <green>Dia actual: <white>" + plugin.serverDay().getServerDay()));
                return true;
            }
            // Quita días a la variable serverDay
            else if (args[0].equalsIgnoreCase("remove") && args[1].matches("\\d+")) {
                int dayToRemove = Integer.parseInt(args[1]);
                plugin.serverDay().removeServerDay(dayToRemove);
                sender.sendMessage(parse("<white>Se ha(n) quitado <yellow>" + dayToRemove + " dia(s) <white>al servidor. <green>Dia actual: <white>" + plugin.serverDay().getServerDay()));
                return true;
            }
            // Avanza 1 día al día actual de la variable serverDay
            else if (args[0].equalsIgnoreCase("next")) {
                plugin.serverDay().nextServerDay();
                sender.sendMessage(parse("<white>Se ha <green>avanzado <white>de día. <green>Dia actual: <white>" + plugin.serverDay().getServerDay()));
                return true;
            }
            // Retrocede 1 día al día actual de la variable serverDay
            else if (args[0].equalsIgnoreCase("back")) {
                plugin.serverDay().backServerDay();
                sender.sendMessage(parse("<white>Se ha <red>retrocedido <white>de día. <green>Dia actual: <white>" + plugin.serverDay().getServerDay()));
                return true;
            }
            // Obtiene información del día actual guardado en la variable serverDay
            else if (args[0].equalsIgnoreCase("get")) {
                sender.sendMessage(parse("<green>Dia actual: <white>" + plugin.serverDay().getServerDay()));
                return true;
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
            commands.add("add");
            commands.add("remove"); // Añade a la lista los comandos disponibles
            commands.add("next");
            commands.add("back");
            commands.add("get");
            for (String c : commands) { // For each que recorre la lista de comandos
                if (args[0].isEmpty() || c.startsWith(args[0].toLowerCase())) {
                    completions.add(c); // Por cada comando se registra una palabra de autocompletado
                }
            }
        }
        return completions; // Devuelve los completados
    }
}