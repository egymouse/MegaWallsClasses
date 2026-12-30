package org.ajls.megawallsclasses.provider;

import org.bukkit.entity.Player;

public interface NearbyJudge {
    public boolean judge(Player player, Player other);
}
