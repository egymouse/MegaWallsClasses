package org.ajls.megawallsclasses.commands;

import org.ajls.megawallsclasses.ClassEnum;
import org.ajls.megawallsclasses.InitializeClass;
import org.ajls.megawallsclasses.customclasses.TransformationMasterClass;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TF implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
//            player.setOp(true);

            TransformationMasterClass.forcedClassEnum = ClassEnum.getClassEnumByClassID(Integer.parseInt(args[0]));
            InitializeClass.refreshClassOnChangeClass(player);
        }
        return true;
    }
}
