package ma.sryell.utils;

import ma.sryell.MorsAeterna;

public class TimeUtils {
    public TimeUtils(MorsAeterna plugin) {
    }

    public static String formatTime(int totalSeconds) { // Method que transforma segundos en un formato de tiempo de HH:mm:ss
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return String.format("%02d:%02d:%02d", hours, minutes, seconds);
        } else {
            return String.format("%02d:%02d", minutes, seconds);
        }
    }
}
