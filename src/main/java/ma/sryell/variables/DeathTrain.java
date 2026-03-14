package ma.sryell.variables;

import ma.sryell.MorsAeterna;

public class DeathTrain {
    private final MorsAeterna plugin;
    private boolean isRunning = false;
    private int durationInMemory; // Este valor se usa para operaciones en la RAM y así estresar menos el disco

    public DeathTrain(MorsAeterna plugin) {
        this.plugin = plugin;
    }

    public void addDeathTrainDuration(int ticksToAdd) { // Method que añade ticks a DeathTrain
        durationInMemory = Math.max(0, durationInMemory + ticksToAdd);
    }

    public boolean isDeathTrainRunning() {
        return isRunning;
    }

    public void setDeathTrainRunning(boolean isRunning) {
        this.isRunning = isRunning;
    }

    public void removeDeathTrainDuration(int ticksToRemove) { // Method que quita ticks a DeathTrain
        durationInMemory = Math.max(0, durationInMemory - ticksToRemove);
    }

    public void loadFromDisk() { // Llamar solo en onEnable
        durationInMemory = plugin.getMainDataManager().getDeathTrainDuration();
    }

    public void saveToDisk() { // Llamar solo en onDisable o al terminar el DeathTrain
        plugin.getMainDataManager().saveData(durationInMemory);
    }

    public int getDeathTrainDuration() { // Getter de DeathTrain
        return durationInMemory;
    }

    public void setDeathTrainDuration(int ticksToSet) { // Setter de DeathTrain
        durationInMemory = Math.max(0, ticksToSet);
        saveToDisk();
    }
}