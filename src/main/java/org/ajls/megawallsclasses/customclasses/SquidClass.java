package org.ajls.megawallsclasses.customclasses;

import org.ajls.megawallsclasses.inventory.item.ClassItemFactory;
import org.ajls.megawallsclasses.inventory.key.ItemKindE;

public class SquidClass extends AbstractCustomClass {
    @Override
    public void initializeClassItems() {
        addClassItem(ItemKindE.SQUID_POTION, () -> {
            return ClassItemFactory.squidPotion();
        }, 1, true);



    }

}
