package org.ajls.megawallsclasses.commands;

import org.ajls.megawallsclasses.playerdata.PlayerData;
import org.ajls.megawallsclasses.playerdata.PlayerDataManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;

public class BackpackCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            int index = Integer.parseInt(args[0]);
            Player player = (Player) sender;
            PlayerData playerData = PlayerDataManager.getPlayerData(player);
            Inventory inventory = playerData.getBackpacks().get(index);
            player.openInventory(inventory);
        }
        return true;
    }
}
