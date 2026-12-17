package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.EnergyAccumulate;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.PassiveSkills;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Skeleton;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.UUID;

public class PhotographerClass extends AbstractCustomClass{

    public static HashMap<UUID, PhotographInfo> husk_photo = new HashMap<>();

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
        ItemStack chestplate = ClassItemFactory.classItem(Material.LEATHER_CHESTPLATE);
        ItemStackU.setLeatherArmorColor(chestplate, Color.GRAY);
        chestplate.addEnchantment(Enchantment.PROTECTION, 2);
        return chestplate;
    }


    @Override
    public ItemStack creatClassLeggings() {
        ItemStack leggings = ClassItemFactory.classItem(Material.LEATHER_LEGGINGS);
        ItemStackU.setLeatherArmorColor(leggings, Color.GRAY);
        leggings.addEnchantment(Enchantment.PROTECTION, 2);
        return leggings;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.classItem(Material.LEATHER_BOOTS);
        ItemStackU.setLeatherArmorColor(boots, Color.GRAY);
        boots.addEnchantment(Enchantment.PROTECTION, 2);
        return boots;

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
            husk_photo.put(husk.getUniqueId(), new PhotographInfo(enemy.getUniqueId(), player.getUniqueId()));
            EnergyAccumulate.addEnergy(player, -100);
//            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 100, 0, true, true));
//            PassiveSkills.null_hide_armor(player);
//            player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 100, 0, false, false));


            ItemStackU.setLeatherArmorColor(player.getInventory().getChestplate(), Color.BLUE);
            ItemStackU.setLeatherArmorColor(player.getInventory().getLeggings(), Color.BLUE);
            ItemStackU.setLeatherArmorColor(player.getInventory().getBoots(), Color.BLUE);

            Bukkit.getScheduler().runTaskLater(MegaWallsClasses.getPlugin(), () -> {
                double huskHealth = husk.getHealth();
//                Bukkit.broadcastMessage(huskHealth + "");
                if (huskHealth < enemy.getHealth()) {
//                    enemy.setHealth((huskHealth + enemy.getHealth()) /2);
                    enemy.damage(MyListener.KNOCKBACK_DAMAGE, player);
                    MyListener.addHealth(enemy, player, (huskHealth - enemy.getHealth()) /2);
                }
                husk.remove();
                husk_photo.remove(husk.getUniqueId());

                ItemStackU.setLeatherArmorColor(player.getInventory().getChestplate(), Color.GRAY);
                ItemStackU.setLeatherArmorColor(player.getInventory().getLeggings(), Color.GRAY);
                ItemStackU.setLeatherArmorColor(player.getInventory().getBoots(), Color.GRAY);

//                PassiveSkills.refreshEquipmentPacket(player);
            }, 200);  //100

            //todo 续大招的逻辑，还有相中世界的骷髅加上防止友军伤害
            //todo 约瑟夫重复放大招是续航而不是创建两个镜像，同时骷髅显示血量
            //todo 折腾自定义玩家名称
            return true;
        }
        return false;

    }


    public static class PhotographInfo {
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
    }


}
