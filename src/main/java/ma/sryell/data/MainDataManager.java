package ma.sryell.data;

import ma.sryell.CustomFileManager;
import ma.sryell.MorsAeterna;

public class MainDataManager {
    private final CustomFileManager dataFile;

    public MainDataManager(MorsAeterna plugin) {
        dataFile = new CustomFileManager("data.yml", null, plugin, false);
        dataFile.registerConfig();
    }

    public void saveData(int ticks) {
        dataFile.getConfig().set("death_train.duration", ticks);
        dataFile.saveConfig();
    } // Method para guardar la información de la duración del death train desde data.yml

    public int getDeathTrainDuration() {
        return dataFile.getConfig().getInt("death_train.duration", 0);
    } // Method para acceder a la información de la duración del death train desde data.yml

}