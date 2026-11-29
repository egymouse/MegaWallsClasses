package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;

public class MoleClass extends AbstractCustomClass {

    @Override
    public ItemStack createClassSword() {
        ItemStack classSword = ClassItemFactory.classSword(Material.DIAMOND_SHOVEL);
        classSword.addEnchantment(Enchantment.EFFICIENCY, 2);
        classSword.addUnsafeEnchantment(Enchantment.SHARPNESS, 2);
        return classSword;
    }

    @Override
    public void initializeClassItems() {
        addClassItem(ItemKindE.MOLE_PIE, ClassItemFactory::molePie);
        addClassItem(ItemKindE.MOLE_BEEF, ClassItemFactory::moleBeef);



    }

}
