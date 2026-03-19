package ma.sryell.commands;

import ma.sryell.MorsAeterna;
import ma.sryell.config.MainConfigManager;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.SpawnCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static ma.sryell.utils.MessageUtils.parse;

public class MainCommand implements CommandExecutor, TabCompleter {

    private final MainConfigManager configManager;
    private final MorsAeterna plugin;

    public MainCommand(MorsAeterna plugin) {
        this.plugin = plugin;
        this.configManager = plugin.mainConfigManager();
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        if (args.length >= 1) {
            if (args[0].equalsIgnoreCase("reload")) { // Verifica si el argumento introducido es "reload"
                subCommandReload(sender); // Llama al method de reload
                return true;
            } else if (args[0].equalsIgnoreCase("help")) { // Verifica si el argumento introducido es "help"
                subCommandHelp(sender); // Llama al method de help
                return true;
            } else if (args[0].equalsIgnoreCase("status")) {
                subCommandStatus(sender); // Llama al method de status
                return true;
            } else if (args[0].equalsIgnoreCase("debug") && args.length == 2) {
                subCommandDebug(sender, args);
                return true;
            } else if (args[0].equalsIgnoreCase("set") && args.length == 3){
                subCommandSet(sender, args);
            }

            } else {
            sender.sendMessage("Argumentos incorrectos. Usa /ma help"); // Si el comando introducido no es válido
        }
        return false;
    }

    // Method para completar el comando con TAB
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String @NotNull [] args) {
        List<String> completions = new ArrayList<>(); // Lista de palabras de autocompletado
        List<String> commands = new ArrayList<>(); // Lista de los comandos
        if (args.length == 1) {
            commands.add("reload");commands.add("help");
            commands.add("status");commands.add("debug");// Añade a la lista los comandos disponibles
            commands.add("set");
            for (String c : commands) { // For each que recorre la lista de comandos
                if (args[0].isEmpty() || c.startsWith(args[0].toLowerCase())) {
                    completions.add(c); // Por cada comando se registra una palabra de autocompletado
                }
            }
        } else {
            if (args[0].equalsIgnoreCase("debug") && args.length == 2) { // Si el usuario coloca /deathtrain get, en el autocompletado se muestra "duration"
                commands.add("spiderPotionEffects");
                commands.add("monsterDeathTrainEffects");
                commands.add("isPiglinAngry");
                completions.addAll(commands);
            }else if (args[0].equalsIgnoreCase("set") && args.length == 2) {
                commands.add("difficultyChangesCycle");
                commands.add("deathTrainCycle");
                completions.addAll(commands);
            }
            return completions; // Devuelve los completados
        }
        return completions; // Devuelve los completados
    }

    public void subCommandReload(CommandSender sender) { // Method que devuelve la información al utilizar /morsaeterna reload
        if (!sender.hasPermission("morsaeterna.commands.reload")) { // Verifica si el usuario tiene los permisos para el comando
            sender.sendMessage(parse(MorsAeterna.prefix + "<red>No tienes permisos blablabla."));
            return; // return para que no se siga ejecutando código al no tener permisos
        }
        configManager.reloadConfig(); // Recarga la información de config.yml
        sender.sendMessage(parse(MorsAeterna.prefix + "<green>Config Reloaded"));
    }

    public void subCommandHelp(CommandSender sender) { // Method que devuelve la información al utilizar /morsaeterna help
        if (!sender.hasPermission("morsaeterna.commands.help")) { // Verifica si el usuario tiene los permisos para el comando
            sender.sendMessage(parse(MorsAeterna.prefix + "<red>No tienes permisos blablabla."));
            return; // return para que no se siga ejecutando código al no tener permisos
        }
        // Si el usuario tiene permisos ejecuta el comando:
        sender.sendMessage(parse("<blue><bold>" + MorsAeterna.prefix));
        sender.sendMessage(parse(""));
        sender.sendMessage(parse("<blue>/morsaeterna debug: <dark_gray>Activa o desactiva opciones de depuración para la consola (Tambien configurable en config.yml)"));
        sender.sendMessage(parse("<blue>/morsaeterna help: <dark_gray>Muestra este mensaje"));
        sender.sendMessage(parse("<blue>/morsaeterna reload: <dark_gray>Recarga el plugin"));
        sender.sendMessage(parse("<blue>/morsaeterna set: <dark_gray>Define valores del plugin (Tambien configurable en config.yml)"));
        sender.sendMessage(parse("<blue>/morsaeterna status: <dark_gray>Obtiene información importante sobre el comportambiento del server"));
        sender.sendMessage(parse("<red>/deathtrain set <ticks>: <dark_gray>Define la duración del DeathTrain"));
        sender.sendMessage(parse("<red>/deathtrain add <ticks>: <dark_gray>Añade ticks al DeathTrain ya activo"));
        sender.sendMessage(parse("<red>/deathtrain remove <ticks>: <dark_gray>Quita ticks al DeathTrain ya activo"));
        sender.sendMessage(parse("<red>/deathtrain get duration: <dark_gray>Obtiene la duración en ticks y HH:mm:ss del DeathTrain"));
        sender.sendMessage(parse("<yellow>/serverday set: <dark_gray>Define el día del servidor"));
        sender.sendMessage(parse("<yellow>/serverday add: <dark_gray>Suma días al día del servidor actual"));
        sender.sendMessage(parse("<yellow>/serverday remove: <dark_gray>Quita días al día del servidor actual"));
        sender.sendMessage(parse("<yellow>/serverday next: <dark_gray>Avanza 1 día"));
        sender.sendMessage(parse("<yellow>/serverday back: <dark_gray>Retrocede 1 día"));
        sender.sendMessage(parse("<yellow>/serverday get: <dark_gray>Obtiene la información sobre el día actual del servidor"));
        sender.sendMessage(parse(""));
    }

    public void subCommandStatus(CommandSender sender) {
        if (!sender.hasPermission("morsaeterna.commands.status")) { // Verifica si el usuario tiene los permisos para el comando
            sender.sendMessage(parse(MorsAeterna.prefix + "<red>No tienes permisos blablabla."));
            return; // return para que no se siga ejecutando código al no tener permisos
        }
        World overworld = plugin.overworld();
        int limit = overworld.getSpawnLimit(SpawnCategory.MONSTER);
        int totalCount = 0;
        for (World world : Bukkit.getWorlds()){
            totalCount += (int) world.getEntities().stream().filter(entity -> entity instanceof  org.bukkit.entity.Monster).count();
        }

        // Variables de ciclos y fases
        int serverDay = plugin.serverDay().getServerDay();
        double phase = plugin.getDifficultyPhase();
        int cycle = plugin.mainConfigManager().getDifficultyChangesCycle();
        double deathTrainCycleDays = plugin.mainConfigManager().getDeathTrainCycle();
        int deathTrainLevel = plugin.deathTrainLevel();

        // Días restantes para la siguiente fase de dificultad
        int daysUntilNextPhase = cycle - (serverDay % cycle);

        // Días restantes para el siguiente ciclo del DeathTrain
        int daysUntilNextDeathTrainCycle = (int) (deathTrainCycleDays - (serverDay % deathTrainCycleDays));

        // Duración actual del DeathTrain en horas (72000 ticks = 1 hora)
        int deathTrainTicks = plugin.deathTrainVariable().getDeathTrainDuration();
        double deathTrainHours = deathTrainTicks / 72000.0;

        sender.sendMessage(parse("<gray>---------------------------------"));
        sender.sendMessage(parse(MorsAeterna.prefix + " - <white>Estado del Servidor"));
        sender.sendMessage(parse("<gray>---------------------------------"));

        // Día e info de fase
        sender.sendMessage(parse("<yellow>Día del Servidor: <white>" + serverDay));
        sender.sendMessage(parse("<yellow>Fase de Dificultad: <white>" + phase + " <gray>(cada " + cycle + " días)"));
        sender.sendMessage(parse("<yellow>Días para siguiente fase: <aqua>" + daysUntilNextPhase));

        // MobCapModifier
        sender.sendMessage(parse("<gray>---------------------------------"));
        sender.sendMessage(parse("<yellow>Límite de Monstruos (MobCapModifier): <aqua>" + limit));
        sender.sendMessage(parse("<yellow>Total de Enemigos (Aproximado): <aqua>" + totalCount));

        // DeathTrain
        sender.sendMessage(parse("<gray>---------------------------------"));
        sender.sendMessage(parse("<yellow>DeathTrain Activo: " + (plugin.deathTrainVariable().isDeathTrainRunning() ? "<green>SÍ" : "<red>NO")));
        sender.sendMessage(parse("<yellow>Nivel del DeathTrain: <white>" + deathTrainLevel + " <gray>(ciclo cada " + (deathTrainCycleDays* plugin.mainConfigManager().getDifficultyChangesCycle()) + " días)"));
        sender.sendMessage(parse("<yellow>Días para siguiente ciclo DT: <aqua>" + daysUntilNextDeathTrainCycle));
        sender.sendMessage(parse("<yellow>Duración acumulada: <red>" + String.format("%.1f", deathTrainHours) + " horas"));

        sender.sendMessage(parse("<gray>---------------------------------"));
    }
    public void subCommandDebug(CommandSender sender, @NotNull String @NotNull [] args) {
        if (!sender.hasPermission("morsaeterna.commands.debug")) { // Verifica si el usuario tiene los permisos para el comando
            sender.sendMessage(parse(MorsAeterna.prefix + "<red>No tienes permisos blablabla."));
            return; // return para que no se siga ejecutando código al no tener permisos
        }
        if(args[1].equalsIgnoreCase("spiderPotionEffects")){
            if(configManager.isSpiderPotionEffects()){
                plugin.mainConfigManager().setSpiderPotionEffects(false);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Desactivada la depuración para spiderPotionEffects"));
            }else{
                plugin.mainConfigManager().setSpiderPotionEffects(true);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Activada la depuración para spiderPotionEffects"));
            }
        }else if(args[1].equalsIgnoreCase("monsterDeathTrainEffects")){
            if(configManager.isMonsterDeathTrainEffects()){
                plugin.mainConfigManager().setMonsterDeathTrainEffects(false);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Desactivada la depuración para monsterDeathTrainEffects"));
            }else{
                plugin.mainConfigManager().setMonsterDeathTrainEffects(true);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Activada la depuración para monsterDeathTrainEffects"));
            }
        }else if(args[1].equalsIgnoreCase("isPiglinAngry")) {
            if (configManager.isMonsterDeathTrainEffects()) {
                plugin.mainConfigManager().setPiglinAngry(false);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Desactivada la depuración para isPiglinAngry"));
            } else {
                plugin.mainConfigManager().setPiglinAngry(true);
                sender.sendMessage(parse(MorsAeterna.prefix + "<white>Activada la depuración para isPiglinAngry"));
            }
        }
    }
    public void subCommandSet(CommandSender sender, @NotNull String @NotNull [] args) {
        if (!sender.hasPermission("morsaeterna.commands.set")) { // Verifica si el usuario tiene los permisos para el comando
            sender.sendMessage(parse(MorsAeterna.prefix + "<red>No tienes permisos blablabla."));
            return; // return para que no se siga ejecutando código al no tener permisos
        }
        if(args[1].equalsIgnoreCase("difficultyChangesCycle") && args[2].matches("\\d+")){
            plugin.mainConfigManager().setDifficultyChangesCycle(Integer.parseInt(args[2]));
            sender.sendMessage(parse(MorsAeterna.prefix + "<white>El ciclo de cambios de dificultad ha sido definido para cada <yellow>"+plugin.mainConfigManager().getDifficultyChangesCycle()+ " <white>dias"));
            sender.sendMessage(parse(MorsAeterna.prefix + "<white>Ahora el deathTrain sucederá cada <yellow>"+(plugin.mainConfigManager().getDifficultyChangesCycle()*plugin.mainConfigManager().getDeathTrainCycle())+ " <white>dias"));
        }else if(args[1].equalsIgnoreCase("deathTrainCycle") && args[2].matches("[+-]?\\d*\\.?\\d+([eE][+-]?\\d+)?")){
            plugin.mainConfigManager().setDeathTrainCycle(Double.parseDouble(args[2]));
            sender.sendMessage(parse(MorsAeterna.prefix + "<white>Ahora el deathTrain sucederá cada <yellow>"+(plugin.mainConfigManager().getDifficultyChangesCycle()*plugin.mainConfigManager().getDeathTrainCycle())+ " <white>dias"));
        }
    }
}

