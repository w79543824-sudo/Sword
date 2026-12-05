package com.awoodenstick;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

public class WoodenStickItem extends SwordItem {

    /** Damage bonus comes from the item modifier below, so the tier adds nothing. */
    private static final Tier TIER = new Tier() {
        @Override public int getUses() { return 2031; }
        @Override public float getSpeed() { return 8.0F; }
        @Override public float getAttackDamageBonus() { return 0.0F; }
        @Override public int getLevel() { return 4; }
        @Override public int getEnchantmentValue() { return 0; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };

    // Player base damage is 1, +998 = 999 shown in tooltip.
    // Player base attack speed is 4.0, +2.0 = 6.0 shown in tooltip.
    public WoodenStickItem(Properties props) {
        super(TIER, 998, 2.0F, props);
    }

    private static Map<Enchantment, Integer> wanted() {
        Map<Enchantment, Integer> m = new LinkedHashMap<>();
        m.put(Enchantments.VANISHING_CURSE, 1);
        m.put(Enchantments.SHARPNESS, 5);
        m.put(Enchantments.SMITE, 5);
        m.put(Enchantments.BANE_OF_ARTHROPODS, 5);
        m.put(Enchantments.FIRE_ASPECT, 2);
        m.put(Enchantments.KNOCKBACK, 5);
        m.put(Enchantments.SWEEPING_EDGE, 3);
        m.put(Enchantments.MENDING, 1);
        return m;
    }

    /** Forces the exact enchant set, unbreakable flag and full durability. */
    public static void enforce(ItemStack stack) {
        if (!EnchantmentHelper.getEnchantments(stack).equals(wanted())) {
            EnchantmentHelper.setEnchantments(wanted(), stack);
        }
        if (!stack.getOrCreateTag().getBoolean("Unbreakable")) {
            stack.getOrCreateTag().putBoolean("Unbreakable", true);
        }
        if (stack.getDamageValue() != 0) {
            stack.setDamageValue(0);
        }
    }

    @Override
    public ItemStack getDefaultInstance() {
        ItemStack stack = super.getDefaultInstance();
        enforce(stack);
        return stack;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        enforce(stack);
    }

    /**
     * Any mod, grindstone, anvil trick or command that changes the enchantments
     * gets reverted here, so the sword always keeps exactly this set.
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (!level.isClientSide) {
            enforce(stack);
        }
    }

    // ---- No further enchanting ----
    @Override public boolean isEnchantable(ItemStack stack) { return false; }
    @Override public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment ench) { return false; }
    @Override public boolean isBookEnchantable(ItemStack stack, ItemStack book) { return false; }
    @Override public boolean isDamageable(ItemStack stack) { return false; }
    /** No enchantment glint; the sword shimmers through its texture instead. */
    @Override public boolean isFoil(ItemStack stack) { return false; }
}
