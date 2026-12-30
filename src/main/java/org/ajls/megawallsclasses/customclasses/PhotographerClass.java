package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.collection.HashManyToOneMap;
import org.ajls.lib.scheduler.MergedLibTask;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class PhotographerClass extends AbstractCustomClass{

    public static HashMap<UUID, UUID> joseph_husk = new HashMap<>();
    public static HashMap<UUID, PhotographInfo> husk_photo = new HashMap<>();
    public static HashManyToOneMap<UUID, UUID> husk_enemy = new HashManyToOneMap<>();

//    @Override
//    public ItemStack creatClassHelmet() {
//        ItemStack helmet = ClassItemFactory.classItem(Material.GOLDEN_HELMET);
//        helmet.addEnchantment(Enchantment.PROTECTION, 2);
//        return helmet;
//    }

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.IRON_SWORD);
        classSword.addEnchantment(Enchantment.SHARPNESS, 5); //1
        return classSword;
    }


    @Override
    public ItemStack creatClassChestplate() {
        ItemStack chestplate = ClassItemFactory.classSameItem(Material.LEATHER_CHESTPLATE);
        ItemStackU.setLeatherArmorColor(chestplate, Color.GRAY);
        chestplate.addEnchantment(Enchantment.PROTECTION, 3);  //2
        return chestplate;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.classSameItem(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.GRAY);
        leggings.addEnchantment(Enchantment.PROTECTION, 3);  //2
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.classSameItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.GRAY);
        boots.addEnchantment(Enchantment.PROTECTION, 3); //2
        return boots;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.SPYGLASS, 1);
        ItemStackU.setDisplayName(itemStack, "摄影师");
        return itemStack;
    }

    @Override
    public boolean activeSkill(Player player) {
        ArrayList<Player> enemies = MyListener.getNearbyPlayers(player, 5, 1);
        if (enemies.size() != 0) {
            Player enemy = enemies.get(0);
            Skeleton husk = (Skeleton) enemy.getWorld().spawn(enemy.getLocation(), Skeleton.class);
            husk.setAggressive(false);
            husk.setAI(false);
            husk.setMaxHealth(enemy.getMaxHealth());
            husk.setHealth(enemy.getHealth());
//            Bukkit.broadcastMessage(husk.getHealth() + "");
            husk.setGravity(false);
            husk.setCustomName(enemy.getDisplayName());
            husk.setCustomNameVisible(true);
            husk.getEquipment().setHelmet(enemy.getEquipment().getHelmet());
            husk.getEquipment().setChestplate(enemy.getEquipment().getChestplate());
            husk.getEquipment().setLeggings(enemy.getEquipment().getLeggings());
            husk.getEquipment().setBoots(enemy.getEquipment().getBoots());
            husk.getEquipment().setItemInMainHand(enemy.getEquipment().getItemInMainHand());
            husk.getEquipment().setItemInOffHand(enemy.getEquipment().getItemInOffHand());

            EnergyAccumulate.addEnergy(player, -100);
//            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0, true, true));
//            PassiveSkills.null_hide_armor(player);
//            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 100, 0, false, false));


            ItemStackU.setLeatherArmorColor(player.getInventory().getChestplate(), Color.BLUE);
            ItemStackU.setLeatherArmorColor(player.getInventory().getLeggings(), Color.BLUE);
            ItemStackU.setLeatherArmorColor(player.getInventory().getBoots(), Color.BLUE);

            husk_photo.put(husk.getUniqueId(), new PhotographInfo(enemy.getUniqueId(), player.getUniqueId()));
            joseph_husk.put(player.getUniqueId(), husk.getUniqueId());
            husk_enemy.put(husk.getUniqueId(), enemy.getUniqueId());

            if (!Cooldown.player_activeSkill1Cooldown.containsKey(player.getUniqueId())) {
                Cooldown.player_activeSkill1Cooldown.put(player.getUniqueId(), 200);
            }
            else {
                Cooldown.player_activeSkill1Cooldown.put(player.getUniqueId(), Cooldown.player_activeSkill1Cooldown.get(player.getUniqueId()) + 200);
            }


            //todo 续大招的逻辑，还有相中世界的骷髅加上防止友军伤害
            //todo 约瑟夫重复放大招是续航而不是创建两个镜像，同时骷髅显示血量
            //todo 折腾自定义玩家名称
            return true;
        }
        return false;

    }


    public static class PhotographInfo extends MergedLibTask {
        public UUID getVictimUUID() {
            return victimUUID;
        }

        public void setVictimUUID(UUID victimUUID) {
            this.victimUUID = victimUUID;
        }

        public UUID getJosephUUID() {
            return josephUUID;
        }

        public void setJosephUUID(UUID josephUUID) {
            this.josephUUID = josephUUID;
        }

        UUID josephUUID;
        UUID victimUUID;
        PhotographInfo(UUID victim, UUID joseph) {
            this.josephUUID = joseph;
            this.victimUUID = victim;
        }

        @Override
        public void run() {

        }
    }


}
