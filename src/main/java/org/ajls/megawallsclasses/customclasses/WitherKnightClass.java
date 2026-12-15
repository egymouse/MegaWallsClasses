package org.ajls.megawallsclasses.customclasses;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.WrappedDataWatcher;
import org.ajls.lib.advanced.HashMapInteger;
import org.ajls.lib.collections.NestedMap;
import org.ajls.lib.collections.TimestampMap;
import org.ajls.lib.scheduler.LibScheduler;
import org.ajls.lib.scheduler.LibTask;
import org.ajls.lib.utils.ItemStackU;
import org.ajls.megawallsclasses.*;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.*;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Objects;
import java.util.UUID;

public class WitherKnightClass extends AbstractCustomClass{

    public static int MAX_WITHER_TOUCH = 7;
    public static HashMapInteger<UUID> wither_touch = new HashMapInteger<>(MAX_WITHER_TOUCH-1, 0, 0);

    public static TimestampMap<UUID> wkt_bloodsuck_cooldown = new TimestampMap<>();

    public static NestedMap<UUID, UUID, WitherTouchInfoNode> witherTouchVictim_wkt_timestampMap = new NestedMap<>();
//    public static HashSetMultimap<UUID, WitherTouchInfo>  witherKnight_witherTouchInfo = new HashSetMultimap<>();
    public static double DEATH = 11.4514;
    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.DIAMOND_SWORD);
        return classSword;
    }

//    @Override
//    public ItemStack creatClassChestplate() {
//        ItemStack chestplate = InitializeClass.getClassItem(Material.DIAMOND_CHESTPLATE);
//        return chestplate;
//    }

    @Override
    public ItemStack creatClassHelmet() {
        ItemStack helmet = ClassItemFactory.classItem(Material.DIAMOND_HELMET);
        helmet.addEnchantment(Enchantment.PROTECTION, 1);
        helmet.addEnchantment(Enchantment.PROJECTILE_PROTECTION, 1);
        helmet.addEnchantment(Enchantment.AQUA_AFFINITY, 1);
        return helmet;
    }


    @Override
    public ItemStack getClassSelectionItemStack() {
        ItemStack itemStack = new ItemStack(Material.MUSIC_DISC_11, 1);
        ItemStackU.setDisplayName(itemStack, "凋灵骑士");
        return itemStack;
    }

    @Override
    public boolean activeSkill(Player player) {
        Location location = player.getLocation();
        Vector direction = location.getDirection();
        boolean addSpeed = false;
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (GamemodeUtils.isPlayer2PlayableEnemy(player, other)) {
                Location otherLocation = other.getLocation();
                Vector diffLocationVector = otherLocation.clone().subtract(location).toVector();
                if (diffLocationVector.lengthSquared() > 25) { break;}
                Vector diffLocationNormalizedVector = diffLocationVector.clone().setY(0).normalize();
                double dot = direction.clone().setY(0).dot(diffLocationNormalizedVector);
                if (dot >= 0.5) {
                    addSpeed = true;
                    MyListener.addHealth(other, player, -1);
                    other.damage(MyListener.KNOCKBACK_DAMAGE, player);
                    tryKill(player, other);
                    applyWitherTouch(player, other);

                }
            }
        }
        if (addSpeed) {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 80, 0, true, true));
        }
        slash(player.getLocation(), 0);
        player.playSound(player.getLocation(), Sound.BLOCK_ANVIL_PLACE, 1f, 0.5f);


        WKTRunnable wktRunnable = new WKTRunnable();
        wktRunnable.wkt = player;
        wktRunnable.location = player.getEyeLocation();
        wktRunnable.direction = direction;
        wktRunnable.runTaskTimer(MegaWallsClasses.getPlugin(), 0L, 1L); // 每 tick (1/20秒) 检查一次

        EnergyAccumulate.addEnergy(player, -100);
        return true;
    }

    public static class WKTRunnable extends BukkitRunnable{
        public Player wkt;
        public Vector direction;
        public Location location;
        int count = 0;
        @Override
        public void run() {
            count++;
            if (count >= 20) {
                cancel();
            }
            location.add(direction);

            // 使用 ParticleBuilder (Paper 推荐)
            //FLAME
            Particle.LARGE_SMOKE.builder()
                    .location(location) // 粒子的中心位置
                    .offset(0.5, 0.5, 0.5) // 粒子在 X, Y, Z 轴上的散布范围
                    .count(8)              // 粒子数量
                    .extra(0.1)              // 速度/额外数据，设为0则粒子不移动
                    .receivers(32, true)   // 只发送给32格范围内的玩家（球形）
                    .spawn(); // 生成

//            location.getWorld().spawnParticle(Particle.FLAME, location, 8, 0.5, 0.5, 0.5, 0);

//            world.spawnParticle(
//                    Particle.LARGE_SMOKE, // 或 Particle.SMOKE
//                    smokeLoc,
//                    5,          // count
//                    0.3, 0.1, 0.3, // offsetX, offsetY, offsetZ
//                    0.02        // extra (速度)
//            );
//            // 在火焰方块上方 1 格的位置，生成一团缓慢上升的黑烟
//            Location smokeLoc = fireBlockLocation.clone().add(0.5, 1.0, 0.5);
//
//            Particle.LARGE_SMOKE.builder() // 如果版本较旧，可能需要换成 Particle.SMOKE
//                    .location(smokeLoc)
//                    .offset(0.3, 0.1, 0.3)    // 稍微散布，看起来更自然
//                    .count(5)                 // 一次生成 5 个粒子
//                    .extra(0.02)              // 给一点点上升速度
//                    .receivers(32)
//                    .spawn();

            ActiveSkills.spawnParticles(location);
            for (Player player : Bukkit.getOnlinePlayers()){
                Location other = player.getLocation();
                if (GamemodeUtils.isPlayer2PlayableEnemy(wkt, player)){
                    if (other.subtract(location).lengthSquared() <= 4) {
                        MyListener.addHealth(player, wkt, -4);
                        player.damage(MyListener.KNOCKBACK_DAMAGE, wkt);
                        tryKill(wkt, player);
                        witherTouchIncrement(wkt, player, false);
                        cancel();
                        break;
                    }
                }
            }
        }
    }

    private static final ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();

    /**
     * 让 target 玩家在 viewer 的客户端上显示为发光状态。
     * @param viewer 接收数据包的玩家（即“看到”发光的人）
     * @param target 被设置为发光的玩家
     * @param glowing true 为添加发光，false 为取消发光
     */
    public static void setGlowing(Player viewer, Player target, boolean glowing) {
        // 1. 创建 ENTITY_METADATA 数据包
        PacketContainer packet = protocolManager.createPacket(PacketType.Play.Server.ENTITY_METADATA);
        // 2. 写入目标实体的 ID (在数据包中索引为 0 的整数)
        packet.getIntegers().write(0, target.getEntityId());

        // 3. 创建数据监视器 (DataWatcher) 并设置实体
        WrappedDataWatcher watcher = new WrappedDataWatcher();
        watcher.setEntity(target);

        // 4. 获取 Byte 类型的序列化器
        WrappedDataWatcher.Serializer serializer = WrappedDataWatcher.Registry.get(Byte.class);

        // 5. 读取或计算当前的标志位
        byte currentFlags = 0;
        // 如果监视器中已存在索引 0 的对象，则读取其当前值，以保留其他状态（潜行、着火等）
        if (watcher.hasIndex(0)) {
            Object value = watcher.getObject(0);
            if (value instanceof Byte) {
                currentFlags = (Byte) value;
            }
        }

        // 6. 根据参数添加或移除 0x40 (Glowing) 位
        if (glowing) {
            // 使用按位或 (OR) 操作添加发光位
            currentFlags |= 0x40; // 等同于 (byte) (currentFlags | 0x40)
        } else {
            // 使用按位与 (AND) 配合取反 (~) 操作移除发光位
            currentFlags &= ~0x40; // 等同于 (byte) (currentFlags & ~0x40)
        }

        // 7. 将新的标志位写入监视器索引 0
        watcher.setObject(0, serializer, currentFlags);

        // 8. 将监视器的对象集合写入数据包
        packet.getWatchableCollectionModifier().write(0, watcher.getWatchableObjects());

        // 9. 将伪造的数据包发送给指定的 viewer
        protocolManager.sendServerPacket(viewer, packet);
    }


    public static void slash(Location location, int horizontalCount) {

        int totalSlashHorizontalCount = 10;
        if (horizontalCount >= totalSlashHorizontalCount) return;

        int totalSlashDepthCount = 10;
        double totalAngle = Math.PI*2/3;
        double halfAngle = totalAngle/2;
        double stepAngle = totalAngle/totalSlashHorizontalCount;
        double halfStepAngle = stepAngle/2;
        double startAngle = -halfAngle + halfStepAngle;
        double currentAngle = startAngle + horizontalCount * stepAngle;
        double depthDistance = 5.0 / totalSlashDepthCount;
        Location particleLocation = location.clone();
        Vector directionNormalizedVector = particleLocation.getDirection().setY(0).normalize();
        double lookAngle = Math.atan2(directionNormalizedVector.getZ(), directionNormalizedVector.getX());
        double particleAngle = lookAngle + currentAngle;
        Vector depthStepNormalizedVector = new Vector(Math.cos(particleAngle), 0, Math.sin(particleAngle));
        Vector depthStepVector = depthStepNormalizedVector.multiply(depthDistance);
        Vector halfDepthStepVector = depthStepVector.multiply(0.5);
        particleLocation.add(halfDepthStepVector);
//        double yaw = location.getYaw();
//        double particleYaw = yaw + currentAngle;
//        particleLocation.setYaw((float) particleYaw);
//        particleLocation.setPitch(0);
        for (int i = 0; i < totalSlashDepthCount; i++) {
            particleLocation.add(depthStepVector.clone().multiply(i));
//            ActiveSkills.spawnParticles(particleLocation);
            Particle.WHITE_SMOKE.builder()
                    .location(particleLocation)
                    .count(20)          // 粒子数量
                    .offset(0.5, 0, 0.5) // 散布范围
                    .extra(0.01)        // 粒子初速度
                    .receivers(32, true) // 只发给 32 格范围内的玩家（球形范围）
                    .spawn();
        }

        Bukkit.getScheduler().runTaskLater(MegaWallsClasses.getPlugin(), () -> {
            slash(location, horizontalCount+1);
        },1);
    }

    public static int getWitherTouchTimestamp() {
        return Bukkit.getCurrentTick() + 6*20;
    }
    public static void applyWitherTouch(Player damager, Player victim) {
        UUID damagerUUID = damager.getUniqueId();
        UUID victimUUID = victim.getUniqueId();
        WitherTouchInfoNode witherTouchInfoNode = new WitherTouchInfoNode(victimUUID, damagerUUID, getWitherTouchTimestamp());
        WitherKnightClass.witherTouchVictim_wkt_timestampMap.put(victimUUID, damagerUUID, witherTouchInfoNode);
        LibScheduler.registerTask(witherTouchInfoNode);
    }
    public static void witherTouchIncrement(Player damager, Player victim, boolean applySpeed) {
        UUID damagerUUID = damager.getUniqueId();
        UUID victimUUID = victim.getUniqueId();
        int oldValue = WitherKnightClass.wither_touch.addClamp(damagerUUID, 1);
        if (oldValue >= WitherKnightClass.MAX_WITHER_TOUCH -1) {
            if (applySpeed) {
                damager.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 70, 0, true, true));
            }
            applyWitherTouch(damager, victim);
            WitherKnightClass.wither_touch.put(damagerUUID, 0);


        }
    }

    public static void tryKill(Player damager, Player victim) {
        UUID damagerUUID = damager.getUniqueId();
        UUID victimUUID = victim.getUniqueId();
        if (witherTouchVictim_wkt_timestampMap.containsKey(victimUUID, damagerUUID)) {
            if (victim.getHealth() < victim.getMaxHealth()*0.2) {
                MyListener.addHealth(victim, damager, -114514);
                MyListener.addHealth(damager, 2);
                ArrayList<Player> nearbyPlayers = MyListener.getNearbyPlayers(damager, 5, 114514);
                for (Player nearby : nearbyPlayers) {
                    nearby.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 40, 0));
                }
            }
        }
    }

    public static class WitherTouchInfoNode implements LibTask {
        public UUID wktUUID;
        public UUID victimUUID;
        public int timestamp;

        public WitherTouchInfoNode(UUID victimUUID, UUID wktUUID, int timestamp) {
            this.wktUUID = wktUUID;
            this.victimUUID = victimUUID;
            this.timestamp = timestamp;
        }

        @Override
        public boolean equals(Object info) {
            if (info == null) return false;
            if (!(info instanceof  WitherTouchInfoNode)) return false;
            WitherTouchInfoNode that = (WitherTouchInfoNode) info;
            return wktUUID.equals(that.wktUUID) && victimUUID.equals(that.victimUUID) && timestamp == that.timestamp;
        }

        @Override
        public int hashCode() {
            return Objects.hash(wktUUID, victimUUID, timestamp);
        }

        @Override
        public int getTimestamp() {
            return timestamp;
        }

        @Override
        public void run() {
            witherTouchVictim_wkt_timestampMap.remove(victimUUID, wktUUID);
            if (!witherTouchVictim_wkt_timestampMap.containsKey(victimUUID)) {
                Player victim = Bukkit.getPlayer(victimUUID);
                if (victim != null) {
                    victim.removePotionEffect(PotionEffectType.GLOWING);
                }
            }
        }
    }
}
