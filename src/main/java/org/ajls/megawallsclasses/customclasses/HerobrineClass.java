package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.InventoryManager;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static org.ajls.megawallsclasses.ActiveSkills.herobrine_active_skill;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.setScore;
import static org.bukkit.Bukkit.getWorld;

public class HerobrineClass extends AbstractCustomClass {
    @Override
    public ItemStack createClassSword() {
        return ClassItemFactory.classSword(Material.DIAMOND_SWORD);
    }

    @Override
    public boolean activeSkill(Player player) {
        return herobrine_active_skill(player);
    }
}
