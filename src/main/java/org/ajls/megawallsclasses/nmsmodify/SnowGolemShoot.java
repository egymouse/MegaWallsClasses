package org.ajls.megawallsclasses.nmsmodify;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.bukkit.craftbukkit.entity.CraftLivingEntity;
import org.bukkit.entity.LivingEntity;

public class SnowGolemShoot {

    public static void snowGolemShoot(org.bukkit.entity.LivingEntity livingEntityShooter, LivingEntity livingEntityTarget) {
        CraftLivingEntity craftLivingEntityShooter = (CraftLivingEntity) livingEntityShooter;
        CraftLivingEntity craftLivingEntityTarget = (CraftLivingEntity) livingEntityTarget;
        net.minecraft.world.entity.LivingEntity shooter = craftLivingEntityShooter.getHandle();
        net.minecraft.world.entity.LivingEntity target = craftLivingEntityTarget.getHandle();

        double xd = target.getX() - shooter.getX();
        double yd = target.getEyeY() - 1.1F;
        double zd = target.getZ() - shooter.getZ();
        double yo = Math.sqrt(xd * xd + zd * zd) * 0.2F;
        if (shooter.level() instanceof ServerLevel serverLevel) {
            ItemStack itemStack = new ItemStack(Items.SNOWBALL);
            Projectile.spawnProjectile(
                    new Snowball(serverLevel, shooter, itemStack),
                    serverLevel,
                    itemStack,
                    projectile -> projectile.shoot(xd, yd + yo - projectile.getY(), zd, 1.6F, 12)
            );
        }

        shooter.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 1.0F, 0.4F / (shooter.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    //todo 试试用插件来实现

}
