package org.ajls.megawallsclasses.skillblock;

import org.bukkit.block.Block;
import org.bukkit.entity.Player;

public interface SkillBlockApplier {
    public void applyPlayer(Player player);

    public void applyBlock(Block block);
}
