package net.xxlenderchest.test;

import net.minecraft.world.entity.EntityEquipment;
import net.minecraft.world.entity.player.Inventory;

final class LegacyTestInventory {
    static Inventory create() {
        return new Inventory(null, new EntityEquipment());
    }
}
