package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.ChatColor;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getScore;

public class SkeletonClass extends AbstractCustomClass {
    @Override
    public ItemStack createClassBow() {
        ItemStack classBow = ClassItemFactory.classBow();
        classBow.addEnchantment(Enchantment.POWER, 3);
        return classBow;
    }

    @Override
    public boolean tryActiveSkillJudge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        //todo 搞一个d服版本骷髅
        player.sendMessage( ChatColor.AQUA + "射箭自动触发");
        return false;

    }
}
