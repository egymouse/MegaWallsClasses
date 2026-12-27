package org.ajls.megawallsclasses.classsystem;

import org.ajls.megawallsclasses.KillsManager;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.bukkit.configuration.Configuration;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ConfigManager {
    public static String PLAYER_DATA = "player-data.";

    public static Configuration getConfig() {
        return MegaWallsClasses.getPlugin().getConfig();
    }

    public static void saveConfig() {
        //todo marked dirty 然后关服save
        MegaWallsClasses.getPlugin().saveConfig();
    }




    public static void addTotalFinalKills(Player player) {
        UUID uuid = player.getUniqueId();
        int oldFinalKills = MegaWallsClasses.getPlugin().getConfig().getInt("player-data." + uuid + ".total-final-kills", 0);
        int newFinalKills = oldFinalKills + 1;
        MegaWallsClasses.getPlugin().getConfig().set("player-data." + uuid.toString() + ".total-final-kills", newFinalKills);
        saveConfig();
    }

    public static void updateMaxTotalFinalKills(UUID uuid) {
        int newMaxFinalKills = KillsManager.player_finalKills.getOrDefault(uuid, 0);
        int oldMaxFinalKills = MegaWallsClasses.getPlugin().getConfig().getInt("player-data." + uuid + ".max-final-kills", 0);
        if (newMaxFinalKills > oldMaxFinalKills) {
            MegaWallsClasses.getPlugin().getConfig().set("player-data." + uuid + ".max-final-kills", newMaxFinalKills);
            saveConfig();
        }
    }
}
