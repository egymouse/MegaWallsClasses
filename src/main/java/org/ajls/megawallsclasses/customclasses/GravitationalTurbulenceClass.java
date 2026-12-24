package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.NameSpacedKeys;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.player.PlayerPickupArrowEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.awt.*;
import java.util.HashSet;
import java.util.UUID;

public class GravitationalTurbulenceClass extends AbstractCustomClass {
    public static HashSet<UUID> holeTridents = new HashSet<>();


    @Override
    public ItemStack createClassSword() {
        ItemStack trident = this.superpowerClassSwordDeathRemoveClassEnchantment(Material.TRIDENT);
        ItemStackU.setDisplayName(trident, "扣除生命为代价的三叉戟");
        trident.addEnchantment(Enchantment.LOYALTY, 2);
        return trident;
    }


    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.superpowerClassDefaultItem(Material.ZOMBIE_HEAD);
        return helmet;
    }

    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.superpowerClassDefaultItem(Material.DIAMOND_CHESTPLATE);
        return chestplate;
    }

    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.superpowerClassDefaultItem(Material.IRON_LEGGINGS);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.superpowerClassDefaultItem(Material.GOLDEN_BOOTS);
        return boots;

    }

    @Override
    public ItemStack createClassFood() {
        return new ItemStack(Material.PUMPKIN_PIE, 64);
    }


    @Override
    public void initializeClassItems() {
        addClassItem(() -> {
            ItemStack snow_block_1 = new ItemStack(Material.MILK_BUCKET, 1);
            ItemStackU.setStringPersistentData(snow_block_1, NameSpacedKeys.ITEM_CATEGORY, AbstractCustomClass.CLASS_DIFF);
            return snow_block_1;
        }, 3);



    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.COAL_BLOCK, 1);
        ItemStackU.setDisplayName(itemStack, "引力乱流");
        return itemStack;
    }

    @Override
    public void onProjectileLaunch(ProjectileLaunchEvent event) {
        Trident trident = (Trident) event.getEntity();
        UUID tridentUUID = trident.getUniqueId();
        Player player = (Player) trident.getShooter();
        UUID playerUUID = player.getUniqueId();
        ItemStack tridentItemStack = trident.getItemStack();

        tridentItemStack.setType(Material.BRICK);


        // 原代码：替换主手/副手三叉戟
        if (player.getInventory().getItemInMainHand().getType() == Material.TRIDENT) {
            player.getEquipment().setItemInMainHand(tridentItemStack);
        } else if (player.getInventory().getItemInOffHand().getType() == Material.TRIDENT) {
            player.getEquipment().setItemInOffHand(tridentItemStack);
        }

//        MyListener.addHealth(player, -4);

        DamageSource source = DamageSource.builder(DamageType.SPEAR) // 或 PLAYER_ATTACK
                .build();
        player.damage(4, source);  //模拟基岩版默认的damage 伤害能被盔甲挡 无击退
        holeTridents.add(tridentUUID);
    }



    @Override
    public void onPlayerPickupArrow(PlayerPickupArrowEvent event) {
        @NotNull AbstractArrow abstractArrow = event.getArrow();
        Player player = event.getPlayer();
        Item item = event.getItem();
        ItemStack itemStack = event.getItem().getItemStack();
        Material material = itemStack.getType();
        UUID playerUUID = player.getUniqueId();


        event.setCancelled(true);
////                item.remove();  //这里改item没有半毛钱用的，存在一个已知问题：在 PlayerPickupArrowEvent 中，通过 getItem() 修改物品（如 event.getItem().setItemStack(...)）不会生效，玩家捡起的依然会是原来的物品。如果需要修改，应该使用 getArrow() 来修改箭头实体本身。
        abstractArrow.remove();

        DrownkingOldClass.tridentReturn(player, itemStack);

    }


}
