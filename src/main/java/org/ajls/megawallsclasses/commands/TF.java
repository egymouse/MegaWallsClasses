package org.ajls.megawallsclasses.commands;

import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.customclasses.TransformationMasterClass;
import org.ajls.megawallsclasses.displayname.DisplayNameManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import static org.ajls.megawallsclasses.InitializeClass.elaina_disable;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.setScore;

public class TF implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player) {
            Player player = (Player) sender;
//            player.setOp(true);

            TransformationMasterClass.forcedClassEnum = ClassEnum.getClassEnumByClassID(Integer.parseInt(args[0]));


            InitializeClass.resetPlayerCondition(player);
//                    setScore(player, "class", index);


            DisplayNameManager.refresh(player);//todo 添加幻变大师适配，以及加入所有职业的职业名称，最好做好category适配


            elaina_disable(player);



            if (!ClassU.isTransformationMaster(player)) {
//                        initializeClass(player);
                InitializeClass.refreshClassOnChangeClass(player);
            }
            else {
                InitializeClass.transformation_master_initialize_class(player); // init specific and use active skill to change class
            }
//                    disableAutoEnergyAccumulation(player);
////                    initializeAutoEnergyAccumulation(player);
////                    initializeDeathMatchAutoEnergyAccumulation(player);
//                    addEnergy(player, 0);
//                    Cooldown.displayCooldown(player);

//                    InitializeClass.refreshClass(player);

            BukkitTask task = MyListener.player_activeSkillReady.get(player.getUniqueId());
            if (task != null) {
                task.cancel();
            }
            setScore(player, "energy" , 0);
            player.setLevel(0);
        }
        return true;
    }
}
