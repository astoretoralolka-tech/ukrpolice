package ua.ukrpolice;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

/** Матеріал форми поліції. */
public class PoliceArmor implements ArmorMaterial {
    public static final PoliceArmor INSTANCE = new PoliceArmor();

    @Override public int getDurabilityForType(ArmorItem.Type type) { return 250; }
    @Override public int getDefenseForType(ArmorItem.Type type) {
        return type == ArmorItem.Type.CHESTPLATE ? 5 : type == ArmorItem.Type.LEGGINGS ? 4 : 2;
    }
    @Override public int getEnchantmentValue() { return 10; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_LEATHER; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.LEATHER); }
    @Override public String getName() { return "ukrpolice:police"; }
    @Override public float getToughness() { return 0; }
    @Override public float getKnockbackResistance() { return 0; }
}
