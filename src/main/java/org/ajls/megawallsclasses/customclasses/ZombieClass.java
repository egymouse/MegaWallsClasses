package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.EnergyAccumulate;
import org.ajls.megawallsclasses.MyListener;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import static org.ajls.megawallsclasses.ScoreboardsAndTeams.setScore;
import static org.bukkit.Bukkit.getWorld;

public class ZombieClass extends AbstractCustomClass {


    @Override
    public boolean activeSkill(Player player) {
        //                double health = player.getHealth();
        MyListener.addHealth(player, 7);
        getWorld("world").playSound(player, Sound.ENTITY_ZOMBIE_HURT, 1, 1);
        player.sendMessage(ChatColor.RED + "治疗之环 " + ChatColor.RED + "HP " + ChatColor.GREEN + "+7");
        removeEnergyRequired(player);
        return true;
    }
}
