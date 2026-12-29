package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.EnergyAccumulate;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import static org.ajls.megawallsclasses.MyListener.skeleton_lord_player;

public class SkeletonLordClass extends AbstractCustomClass{
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.STICK, false);  //you can't add unbreaking on a stick
        classSword.addUnsafeEnchantment(Enchantment.SHARPNESS, 9);
        return classSword;
    }

    @Override
    public boolean tryActiveSkillJudge(Player player, MyListener.ActiveSkillTypeEnum activeSkillType) {
        return true;
        //以下的都在interactEntity那里实现了
//        if (EnergyAccumulate.canActivateSkill(player)) return false;  //能召唤小兵就不标记
//        if (MyListener.getNearbyPlayers(player, 20 ,1).get(0) != null) {
//            Player player1 = MyListener.getNearbyPlayers(player, 20 ,1).get(0);
//            if (skeleton_lord_player.containsKey(player.getUniqueId())) {
//                skeleton_lord_player.remove(player.getUniqueId());
//            }
//            skeleton_lord_player.put(player.getUniqueId(), player1.getUniqueId());
//            player.sendMessage("你标记了" + player1.getName());
//            player1.sendMessage("你被" + player.getName() + "标记了");
//        }
//        else {
//            player.sendMessage("周围没人");
//        }
//        return false;
    }
}
