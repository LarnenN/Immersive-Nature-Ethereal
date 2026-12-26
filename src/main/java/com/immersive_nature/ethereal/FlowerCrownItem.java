package com.immersive_nature.ethereal;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/** The flower crown: petals fall from it, bees follow it. Renamed on an anvil to a number from 2 to 19 it gets another look. */
public class FlowerCrownItem extends ArmorItem {

    /** The looks by their numbers: the first one is 2, 1 (or any other name) is the ordinary crown. */
    public static final List<String> LOOKS = List.of("bee", "jar", "bob", "ace", "aro", "bi", "enby", "gay", "lesbian",
            "rainbow", "trans", "pan", "intersex", "genderqueer", "fluid", "flax", "nekomaster", "akashii");
    private static final int FIRST = 2;

    public FlowerCrownItem() {
        super(Flowers.CROWN, Type.HELMET, new Item.Properties());
    }

    /** The number in the name of the crown, 0 if it is the ordinary one. */
    public static int numberOf(ItemStack crown) {
        if (!crown.hasCustomHoverName()) return 0;
        String name = crown.getHoverName().getString();
        if (name.isEmpty() || name.length() > 2 || name.charAt(0) == '0' || !name.chars().allMatch(c -> c >= '0' && c <= '9')) return 0;
        int number = Integer.parseInt(name);
        return number >= FIRST && number < FIRST + LOOKS.size() ? number : 0;
    }

    /** The name of the look of this crown, "" for the ordinary one. */
    private static String lookOf(ItemStack crown) {
        int number = numberOf(crown);
        return number == 0 ? "" : LOOKS.get(number - FIRST);
    }

    @Override
    @Nullable
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        String look = lookOf(stack);
        return look.isEmpty() ? null : Ethereal.MOD_ID + ":textures/models/armor/" + look + ".png";
    }

    /** Now and then a petal falls from the head of the one who wears it. */
    @SuppressWarnings("removal") // its successor onInventoryTick is not there in every Forge 47
    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide() || level.random.nextFloat() >= 0.05f) return;
        // behind the head, or in front of it for a swimmer
        Vec3 aside = player.getViewVector(1).scale(player.isSwimming() ? 1.8 : -0.15);
        level.addParticle(Ethereal.PETALS.get(lookOf(stack)).get(), player.getRandomX(0.675) + aside.x,
                player.getEyeY() + 0.15 + aside.y, player.getRandomZ(0.675) + aside.z, 0, 0, 0);
    }

    /** What the crown is made of: it protects from nothing, but it can hold strong enchantments. */
    private enum Flowers implements ArmorMaterial {
        CROWN;

        private static final TagKey<Item> REPAIRS = TagKey.create(Registries.ITEM, Ethereal.res("repairs_flower_crown"));

        @Override
        public int getDurabilityForType(Type type) {
            return 64;
        }

        @Override
        public int getDefenseForType(Type type) {
            return 0;
        }

        @Override
        public int getEnchantmentValue() {
            return 64;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(REPAIRS);
        }

        /** Also the name of the texture: textures/models/armor/flower_layer_1.png. */
        @Override
        public String getName() {
            return Ethereal.MOD_ID + ":flower";
        }

        @Override
        public float getToughness() {
            return 0;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }
}
