package org.ajls.megawallsclasses.packetlisteners;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.Pair;
import org.ajls.megawallsclasses.ClassEnum;
import org.ajls.megawallsclasses.ClassU;
import org.ajls.megawallsclasses.MegaWallsClasses;
import org.ajls.megawallsclasses.PassiveSkills;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.ajls.megawallsclasses.ColorAndChatColor.translateChatColorToColor;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getPlayerTeamColor;

public class PacketListenerNew {

    public static void registerPacketListener() {
        //Try packetEvents plugin
        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();  //this is useless do n
        protocolManager.addPacketListener(new BarrierVisualizer(MegaWallsClasses.getPlugin()));
        protocolManager.addPacketListener( new PacketAdapter(MegaWallsClasses.getPlugin(), PacketType.Play.Server.ENTITY_EQUIPMENT)
        {
            @Override
            public void onPacketSending(PacketEvent event) {
                PacketContainer packet = event.getPacket();
                StructureModifier<List<Pair<EnumWrappers.ItemSlot, ItemStack>>> test = packet.getSlotStackPairLists();
                List<Pair<EnumWrappers.ItemSlot, ItemStack>> list = test.read(0);
                Player player = null;
                int entityID = packet.getIntegers().read(0);
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (p.getEntityId() == entityID) {
                        player = p;
                        break;
                    }
                }
                if (player == null) return;

                Player receiver = event.getPlayer();
                //如果需要根据receiver来决定是否替换需要 event.setPacket(packet = packet.deepClone());
                //因为可能给两个玩家发的是同一个数据包，你修改后等于是两个玩家都修改了
                boolean tf = ClassU.isTransformationMaster(player);
                ClassEnum classEnum = ClassEnum.getClassEnumByPlayer(player);

                for (int i = 0; i < list.size(); i++) {
                    Pair<EnumWrappers.ItemSlot, ItemStack> pair = list.get(i);
                    ItemStack stackget = pair.getSecond();
                    EnumWrappers.ItemSlot itemSlot = pair.getFirst();
                    if (stackget == null) {
                        Bukkit.broadcastMessage("PacketListener stackget is null");
                        continue;
                    }
//                    Bukkit.broadcastMessage(stackget.getType() + " " + i);
                    if (stackget.equals(new ItemStack(Material.AIR))) continue;
                    ItemStack stack = stackget.clone();
//                    for (Map.Entry<Enchantment, Integer> entry: stack.getEnchants().entrySet()) {
//                        int value = entry.getValue();
//                        if (value > 255) {
//                            entry.setValue(255);
//                        }
//                    }
                    //todo 欺骗客户端让客户端兼容不正常的附魔(256)
                    //                                    ItemStack stack = stackget.clone(); //modify the cloned itemstack without interfere with the original item stack
                    boolean dontModify = false;  //直接用continue不就行了
                    boolean toTeamColor = true;
                    if (!tf) {
                        if (ClassU.getClassEnum(player) == ClassEnum.NULL) {
                            if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                                PassiveSkills.null_passive_skill_disable(player, 2);
                            }
                            else {
                                //todo 超出玩家视野范围再进入触发事件导致null隐身失效bug修复
                            }
//                            continue;  //todo 测试一下不continue可不可以，也就是我的世界只发更改的物品的包
                        }

                        else if (classEnum == ClassEnum.STEALTH_ASSASSIN) {
                            if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                                //todo 搞专项匹配职业物品来显示，要不然全是空气太抽象了，比如武器就是铁剑，特殊道具就是空气，然后其他照常   还有幻变bug替换物品机制，比如特殊道具会不会吞物品以及特殊道具一直累积会怎么样，以及给石头隐藏metadata导致挖掘的无法合并
                                stack = new ItemStack(Material.AIR);
                                toTeamColor = false;  //移除dont modify并且加上isleather直接修好了幻变大师不隐藏手持的bug
                            }
                        }



                        //todo 不要替换手持物品
                        ItemMeta meta = stack.getItemMeta();
                        if (meta != null) {

                        }
                        if (Objects.requireNonNull(stack.getItemMeta()).getEnchants().isEmpty()) {
                            switch (stack.getType().name()) {
                                case "IRON_HELMET":
                                    stack.setType(Material.LEATHER_HELMET);
                                    break;
                                case "IRON_CHESTPLATE":
                                    stack.setType(Material.LEATHER_CHESTPLATE);
                                    break;
                                case "IRON_LEGGINGS":
                                    stack.setType(Material.LEATHER_LEGGINGS);
                                    break;
                                case "IRON_BOOTS":
                                    stack.setType(Material.LEATHER_BOOTS);
                                    break;
                                default:
                                    dontModify = true;
                                    break;

                            }
                            if (dontModify) {
                                continue;  //this is a very old bug. Now it's fixed by modifying the break to continue
                            }
                        } else {
                            dontModify = true;
                        }
                    }
                    else {
                        if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                            //todo 搞专项匹配职业物品来显示，要不然全是空气太抽象了，比如武器就是铁剑，特殊道具就是空气，然后其他照常   还有幻变bug替换物品机制，比如特殊道具会不会吞物品以及特殊道具一直累积会怎么样，以及给石头隐藏metadata导致挖掘的无法合并
                            stack = new ItemStack(Material.AIR);
                            toTeamColor = false;  //移除dont modify并且加上isleather直接修好了幻变大师不隐藏手持的bug
                        } else {
                            String name = stack.getType().name();
                            if (name.contains("HELMET")) {
                                stack = new ItemStack(Material.LEATHER_HELMET);
                            } else if (name.contains("CHESTPLATE")) {
                                stack = new ItemStack(Material.LEATHER_CHESTPLATE);
                            } else if (name.contains("LEGGINGS")) {
                                stack = new ItemStack(Material.LEATHER_LEGGINGS);
                            } else if (name.contains("BOOTS")) {
                                stack = new ItemStack(Material.LEATHER_BOOTS);
                            } else {
                                dontModify = true;
                            }
                        }


                    }


                    // Change the color
                    if (!dontModify) {
                        if (toTeamColor) {
                            LeatherArmorMeta meta = (LeatherArmorMeta) stack.getItemMeta();
                            if (meta.getColor().equals(Bukkit.getServer().getItemFactory().getDefaultLeatherColor())) {  //其实是多余的，因为stack是判断是铁后改成的皮革，必然是默认颜色
                                meta.setColor(translateChatColorToColor(getPlayerTeamColor(player, false)));  //Color.fromBGR(color)
                                stack.setItemMeta(meta);
                            }
                        }
                        pair.setSecond(stack);
                    }
                }

            }
        });
    }
}
