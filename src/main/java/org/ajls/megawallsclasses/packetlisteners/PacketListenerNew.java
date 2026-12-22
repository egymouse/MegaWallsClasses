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
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.LeatherArmorMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.ajls.megawallsclasses.ColorAndChatColor.translateChatColorToColor;
import static org.ajls.megawallsclasses.ScoreboardsAndTeams.getPlayerTeamColor;

public class PacketListenerNew {

    public static void registerPacketListener() {
        //Try packetEvents plugin
        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();  //this is useless do n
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
                boolean tf = ClassU.isTransformationMaster(player);
                ClassEnum classEnum = ClassEnum.getClassEnumByPlayer(player);




//                StructureModifier<ItemStack> itemModifier = packet.getItemModifier();
//                for (int i = 0; i < itemModifier.size(); i++) {
//                    ItemStack stack = itemModifier.read(i);
//                    stack.setType(Material.AIR);
//                }
//
//
//                if (true) return;


                ItemStack stackget = null;
                for (int i = 0; i < list.size(); i++) {
                    Pair pair = list.get(i);
                    stackget = (ItemStack) pair.getSecond();
                    EnumWrappers.ItemSlot itemSlot = (EnumWrappers.ItemSlot) pair.getFirst();
                    if (stackget == null) {
                        Bukkit.broadcastMessage("PacketListener stackget is null");
                        continue;
                    }
                    if (stackget.equals(new ItemStack(Material.AIR))) continue;
                    ItemStack stack = stackget.clone();
                    //                                    ItemStack stack = stackget.clone(); //modify the cloned itemstack without interfere with the original item stack
                    boolean dontModify = false;  //直接用continue不就行了
                    boolean isLeather = true;
                    if (!tf) {
                        if (stackget.getItemMeta() == null) continue;
                        if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                            if (ClassU.getClassEnum(player) == ClassEnum.NULL) {
                                PassiveSkills.null_passive_skill_disable(player, 2);

                            }
                            continue;
                        }


                        // Only modify leather armor
                        if (stack != null && Objects.requireNonNull(stack.getItemMeta()).getEnchants().isEmpty()) { //&& stack.getType().name().contains("IRON")
                            // The problem turned out to be that certain Minecraft functions update
                            // every player with the same packet for an equipment, whereas other
                            // methods update the equipment with a different packet per player.
                            // To fix this, we'll simply clone the packet before we modify it
                            //                                event.setPacket(packet = packet.deepClone());
                            //                                stack = packet.getItemModifier().read(0);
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
                    else if (classEnum == ClassEnum.STEALTH_ASSASSIN) {
                        if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                            //todo 搞专项匹配职业物品来显示，要不然全是空气太抽象了，比如武器就是铁剑，特殊道具就是空气，然后其他照常   还有幻变bug替换物品机制，比如特殊道具会不会吞物品以及特殊道具一直累积会怎么样，以及给石头隐藏metadata导致挖掘的无法合并
                            stack = new ItemStack(Material.AIR);
                            isLeather = false;  //移除dont modify并且加上isleather直接修好了幻变大师不隐藏手持的bug
                        }
                    }
                    else {
                        if (itemSlot == EnumWrappers.ItemSlot.MAINHAND || itemSlot == EnumWrappers.ItemSlot.OFFHAND) {
                            //todo 搞专项匹配职业物品来显示，要不然全是空气太抽象了，比如武器就是铁剑，特殊道具就是空气，然后其他照常   还有幻变bug替换物品机制，比如特殊道具会不会吞物品以及特殊道具一直累积会怎么样，以及给石头隐藏metadata导致挖掘的无法合并
                            stack = new ItemStack(Material.AIR);
                            isLeather = false;  //移除dont modify并且加上isleather直接修好了幻变大师不隐藏手持的bug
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


//                                                            Player player = event.getPlayer();
                    //                            Entity entity = world.getEnti
                    // Color that depends on the player's name
                    //                                String recieverName = event.getPlayer().getName();
                    //                            int color = recieverName.hashCode() & 0xFFFFFF;

                    // Change the color
                    if (player != null && !dontModify) {
                        if (isLeather) {
                            LeatherArmorMeta meta = (LeatherArmorMeta) stack.getItemMeta();
                            if (meta.getColor().equals(Bukkit.getServer().getItemFactory().getDefaultLeatherColor())) {  //其实是多余的，因为stack是判断是铁后改成的皮革，必然是默认颜色
                                meta.setColor(translateChatColorToColor(getPlayerTeamColor(player, false)));  //Color.fromBGR(color)
                                stack.setItemMeta(meta);
                            }
                        }
                        pair.setSecond(stack);
                        list.set(i, pair);

                    }

                }
                packet.getSlotStackPairLists().write(0, list);
                //                        }
                //                        else {
                //                            nullPassiveSkillDisable.remove(player.getUniqueId());
                //                        }

            }
        });
    }
}
