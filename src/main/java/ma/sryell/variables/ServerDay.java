package ma.sryell.variables;

import ma.sryell.MorsAeterna;

public class ServerDay {
    private final MorsAeterna plugin;

    public ServerDay(MorsAeterna plugin) { // Constructor
        this.plugin = plugin;
    }

    public void addServerDay(int daysToAdd) { // Method que añade los días a serverDay
        int newDay = getServerDay() + daysToAdd;
        setServerDay(newDay);
    }

    public void removeServerDay(int daysToRemove) { // Method que resta los días a serverDay
        int newDay = getServerDay() - daysToRemove;
        if (newDay < 1) newDay = 1; // Seguridad: no existen días negativos
        setServerDay(newDay);
    }

    public void nextServerDay() { // Method que avanza un día de serverDay
        setServerDay(getServerDay() + 1);
    }

    public void backServerDay() { // Method que retrocede un día de serverDay
        setServerDay(getServerDay() - 1);
    }

    public int getServerDay() { // Getter de serverDay
        return plugin.mainConfigManager().getServerDay();
    }

    public void setServerDay(int serverDay) { // Setter de serverDay
        if (serverDay < 1) serverDay = 1; // Evita números negativos
        plugin.mainConfigManager().setServerDay(serverDay);
        plugin.mainConfigManager().saveConfig(); // Guarda la configuración
        plugin.mobCap().update(); // Llama al method de actualizar la mobcap por si el día es >10
        plugin.peacefulMobAttack().updateAllExistingMobs();
        plugin.pigZombieAngry().updateAllExistingPiglins();
    }
}