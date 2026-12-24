package org.ajls.megawallsclasses.listeners;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

import static org.bukkit.Bukkit.getLogger;

public class ImpalingListener implements Listener {

    @EventHandler
    public void onEntityDamagedByEntityEvent(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();
        Entity victim = event.getEntity();
        if (damager instanceof Trident trident) {
            if (victim.isInWater() || victim.isInRain()) {

            }
        }
    }
//
//    @EventHandler
//    public void onDatapackRefresh(ServerDatapackRefreshEvent event) {
//        try {
//            // 读取插件 jar 内的 datapack 目录
//            URI datapackUri = getClass().getResource("/datapack").toURI();
//            // 注册数据包，第二个参数为数据包标识，最终显示名为「插件名/标识」
//            event.registrar().discoverPack(datapackUri, "bedrock_impaling");
//        } catch (URISyntaxException | IOException e) {
//            getLogger().severe("内置数据包加载失败: " + e.getMessage());
//        }
//    }
}
