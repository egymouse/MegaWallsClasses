package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.ClassU;
import org.ajls.megawallsclasses.MyListener;
import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;

import static org.ajls.megawallsclasses.ActiveSkills.transformation_master_active_skill;
import static org.ajls.megawallsclasses.EnergyAccumulate.addEnergy;
import static org.ajls.megawallsclasses.MegaWallsClasses.getPlugin;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getScore;
import static org.bukkit.Bukkit.getServer;
import static org.bukkit.Bukkit.getWorld;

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

    public static Arrow arrow;  //todo 能不能更优雅的解决 比如多一个param的activeSkill，传入context
    @Override
    public void onEntityShootBow(EntityShootBowEvent event) {
        if (event.getProjectile() instanceof Arrow arrow) {
            this.arrow = arrow;
            tryActiveSkill3((Player) event.getEntity());
        }
]
    }

    @Override
    public boolean activeSkill(Player player) {
        //                addHealth(player, 7);
        MyListener.blast_arrows.add(arrow.getUniqueId());
        BukkitScheduler scheduler = getServer().getScheduler();
        BukkitTask task = scheduler.runTaskTimer(getPlugin(), () -> {

            Particle.DustOptions dustOptions = new Particle.DustOptions(Color.RED, 1.0F);
            getWorld("world").spawnParticle(Particle.DUST, arrow.getLocation(), 1, dustOptions);

            // Do something
//                    if (arrow.isOnGround() || arrow.isDead() || arrow.isInBlock()) {;
//                        scheduler.cancelTask(t);
//                    }

        }, 0L, 1L);
        MyListener.tasks.put(arrow.getUniqueId(), task);
//                autoEnergyAccumulation(player, 1, 20);
        player.playSound(player, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 1, 1);

        player.sendMessage(ChatColor.RED + "爆炸箭");
        addEnergy(player, -100);
        if (ClassU.isTransformationMaster(player)) {
            transformation_master_active_skill(player);
        }
        addEnergy(player, 0);
    }
}
