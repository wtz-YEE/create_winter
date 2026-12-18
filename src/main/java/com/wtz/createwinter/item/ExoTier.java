package com.wtz.createwinter.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public enum ExoTier {
    ANDESITE("andesite", 2, 3, 6, 0.0f, 0.0f, 1),
    BRASS("brass", 4, 7, 8, 2.0f, 0.1f, 4),
    STURDY("sturdy", 8, 12, 11, 4.0f, 0.2f, 8);

    private final String name;
    private final int arms;
    private final int modules;
    private final int armor;
    private final float toughness;
    private final float knockback;
    private final int consumption;
    private final ArmorMaterial material;

    ExoTier(String a, int b, int c, int d, float e, float f, int g) {
        name = a;
        arms = b;
        modules = c;
        armor = d;
        toughness = e;
        knockback = f;
        consumption = g;
        material = new Mat();
    }

    public String getName() {
        return name;
    }

    public int getArms() {
        return arms;
    }

    public int getModules() {
        return modules;
    }

    public int getArmor() {
        return armor;
    }

    public float getToughness() {
        return toughness;
    }

    public float getKnockback() {
        return knockback;
    }

    public int getConsumption() {
        return consumption;
    }

    public ArmorMaterial getMaterial() {
        return material;
    }

    private class Mat implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type a) {
            return switch (ExoTier.this) {
                case ANDESITE -> 400;
                case BRASS -> 600;
                case STURDY -> 900;
            };
        }

        @Override
        public int getDefenseForType(ArmorItem.Type a) {
            return a == ArmorItem.Type.CHESTPLATE ? armor : 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 12;
        }

        @Override
        public net.minecraft.sounds.SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_DIAMOND;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return switch (ExoTier.this) {
                case ANDESITE -> Ingredient.of(Items.ANDESITE);
                case BRASS -> Ingredient.of(Items.GOLD_INGOT);
                case STURDY -> Ingredient.of(Items.NETHERITE_INGOT);
            };
        }

        @Override
        public String getName() {
            return "exoskeleton_" + name;
        }

        @Override
        public float getToughness() {
            return toughness;
        }

        @Override
        public float getKnockbackResistance() {
            return knockback;
        }
    }
}