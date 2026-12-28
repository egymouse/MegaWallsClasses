package org.ajls.megawallsclasses.packetlisteners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.WrappedBlockData;
import org.bukkit.Material;
import org.bukkit.plugin.Plugin;

public class BarrierVisualizer extends PacketAdapter {

    public BarrierVisualizer(Plugin plugin) {
        super(plugin, PacketType.Play.Server.BLOCK_CHANGE);
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        PacketContainer packet = event.getPacket();
        WrappedBlockData blockData = packet.getBlockData().read(0);
        
        // 检测是否是屏障方块
        if (blockData.getType() == Material.BARRIER) {
            // 替换为红色染色玻璃
            WrappedBlockData fakeData = WrappedBlockData.createData(Material.RED_STAINED_GLASS);
            packet.getBlockData().write(0, fakeData);
        }
    }
}