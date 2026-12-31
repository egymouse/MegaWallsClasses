package org.ajls.megawallsclasses.customclasses;

import org.ajls.lib.collection.HandleStore;
import org.ajls.lib.queue.MergedLibTaskHeap;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.MergedLibTask;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.Cooldown;
import org.ajls.megawallsclasses.EnergyAccumulate;
import org.ajls.megawallsclasses.PassiveSkills;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.UUID;

public class AssassinClass extends AbstractCustomClass{


    public static HashMap<UUID, HandleStore<AssassinMergedLibTask>> master_brewing = new HashMap<>();
    public static HashMap<UUID, MergedLibTaskHeap<MergedLibTask>> player_damageHeap = new HashMap<>();
    public static HashMap<UUID, Double> master_brewing_damage = new HashMap<>();

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.DIAMOND_SWORD);
        classSword.addEnchantment(Enchantment.SHARPNESS, 1);
        return classSword;
    }

    @Override
    public ItemStack creatClassBoots() {
        ItemStack boots = ClassItemFactory.classSameItem(Material.IRON_BOOTS);
        boots.addEnchantment(Enchantment.PROTECTION, 1);
        boots.addEnchantment(Enchantment.FEATHER_FALLING, 2);
        boots.addEnchantment(Enchantment.BLAST_PROTECTION, 2);
        return boots;

    }

    @Override
    public ItemStack createSpeedPotion() {
        if (true) return null;
        return ItemStackU.setDisplayName(new ItemStack(Material.LIGHT_GRAY_STAINED_GLASS_PANE, 1), "滚木");
        //todo 只是占位符，主要是air太多问题了，比如没有pdc，还有注册进哈希表和后面职业物品添加占air位置逻辑混合
//        return ClassItemFactory.speedPotion(
//                getSpeedPotionDurationTicks(),
//                getSpeedPotionAmplifier(),
//                getSpeedPotionAmount()
//        );
    }


    @Override
    public ItemStack createHealthPotion() {
        ItemStack itemStack = new ItemStack(Material.POTION, 5);
        itemStack.getItemMeta().setMaxStackSize(5);
        PotionMeta  meta = (PotionMeta) itemStack.getItemMeta();
        meta.addCustomEffect(new PotionEffect(PotionEffectType.SPEED, 120, 1, false, true), true);
        meta.addCustomEffect(new PotionEffect(PotionEffectType.REGENERATION, 120, 2, false, true), true);
        itemStack.setItemMeta(meta);
        return itemStack;

    }

    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.BLACK_STAINED_GLASS, 1);
        ItemStackU.setDisplayName(itemStack, "刺客");
        return itemStack;
    }

    @Override
    public boolean activeSkill(Player player) {
        EnergyAccumulate.addEnergy(player, -100);
        UUID uuid = player.getUniqueId();
        Cooldown.player_activeSkill1Cooldown.put(uuid, 12*20);
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 12*20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 12*20, 0, false, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 12*20, 0, false, false));
        PassiveSkills.hide_armor(player);

        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_AMBIENT, 1, 1);
        return true;

    }


    public static class AssassinMergedLibTask extends MergedLibTask {
        public UUID assassinUUID;


        public void setDamage(double damage) {
            this.damage = damage;
        }

        public AssassinMergedLibTask(UUID assassinUUID, double damage) {
            this.damage = damage;
            this.assassinUUID = assassinUUID;
            setInt(Bukkit.getCurrentTick() + 20);
            double totalDamage = master_brewing_damage.getOrDefault(assassinUUID, 0d) + damage;
            master_brewing_damage.put(assassinUUID, totalDamage);

            if (totalDamage >= 6) {  //取不取等呢 好难办啊
                Cooldown.player_passiveSkill2Cooldown.put(assassinUUID, 15*20);
                Bukkit.getPlayer(assassinUUID).addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 3*20, 2, true, true));
                //todo 业务逻辑分离 把这个改到MyListener那里直接就有player了

            }
        }
        public double getDamage() {
            return damage;
        }

        public void setDamage(int damage) {
            this.damage = damage;
        }

        public double damage;

        @Override
        public void run() {

            player_damageHeap.get(assassinUUID).remove(this.getIndex());
            if (player_damageHeap.get(assassinUUID).isEmpty()) {
                player_damageHeap.remove(assassinUUID).cancel();
            }

            //todo 这里嵌套heap是想可以直接遍历堆来获取总伤害，但是貌似动态更新master_brewing_damage更好(虽然会丢精度)




            //todo java.lang.NullPointerException: Cannot invoke "java.lang.Double.doubleValue()" because the return value of "java.util.HashMap.get(Object)" is null
            //	at MegaWallsClasses.jar//org.ajls.megawallsclasses.customclasses.AssassinClass$AssassinMergedLibTask.run(AssassinClass.java:142) ~[?:?]
            //	at lib.jar//org.ajls.lib.scheduler.LibScheduler.tick(LibScheduler.java:85) ~[?:?]
            //	at lib.jar//org.ajls.lib.Lib.lambda$onEnable$0(Lib.java:31) ~[?:?]
            double newTotalDamage = master_brewing_damage.get(assassinUUID) - damage;
            if (newTotalDamage < 1e-4) {
                master_brewing_damage.remove(assassinUUID);
            }
            else {
                master_brewing_damage.put(assassinUUID, master_brewing_damage.get(assassinUUID) - damage);
            }
        }


    }





}
