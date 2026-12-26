package dev.sonicexe;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.ArmorMaterial;
import net.minecraft.item.FoodComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.item.ToolMaterial;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;

/** Собственные предметы мода (раньше награды были переименованными алмазами, золотом и т.д.). */
public final class ModItems {
    private ModItems() {}

    private static final List<Item> ALL = new ArrayList<>();

    private static Item reg(String id, Item item) {
        ALL.add(item);
        return Registry.register(Registries.ITEM, new Identifier(SonicExeMod.MOD_ID, id), item);
    }

    private static Item.Settings s() { return new Item.Settings(); }

    public static final Item RING = reg("ring", new Item(s()));
    public static final Item RING_MG = reg("ring_mg", new Item(s().maxCount(1)));
    public static final Item RING_RAIN = reg("ring_rain", new Item(s().maxCount(1)));
    public static final Item[] EMERALDS = new Item[7];
    static { for (int i = 0; i < 7; i++) EMERALDS[i] = reg("emerald_" + i, new Item(s().maxCount(1))); }
    public static final Item EMERALD_MG = reg("emerald_mg", new Item(s().maxCount(1)));
    public static final Item SNEAKERS = reg("sneakers", new ArmorItem(SonicArmor.SNEAKERS, ArmorItem.Type.BOOTS, s()));
    public static final Item GOGGLES = reg("goggles", new ArmorItem(SonicArmor.GOGGLES, ArmorItem.Type.HELMET, s()));
    public static final Item BLADE = reg("blade", new SwordItem(BladeMaterial.INSTANCE, 3, -2.4f, s()));
    public static final Item WINGS = reg("wings", new Item(s().maxCount(1)));
    public static final Item TOTEM = reg("totem", new Item(s().maxCount(1)));
    public static final Item APPLE = reg("apple", new Item(s().food(new FoodComponent.Builder().hunger(4).saturationModifier(1.2f).alwaysEdible()
            .statusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 100, 1), 1f)
            .statusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 2400, 0), 1f).build())));
    public static final Item CHILIDOG = reg("chilidog", new Item(s()));
    public static final Item SPDBOOST = reg("spdboost", new Item(s()));
    public static final Item SPRING = reg("spring", new Item(s()));
    public static final Item BUBBLE = reg("bubble", new Item(s()));
    public static final Item RADAR = reg("radar", new Item(s()));
    public static final Item SMOKE = reg("smoke", new Item(s()));
    public static final Item XP = reg("xp", new Item(s()));

    public static final ItemGroup GROUP = Registry.register(Registries.ITEM_GROUP, new Identifier(SonicExeMod.MOD_ID, "main"),
            FabricItemGroup.builder().icon(() -> new ItemStack(RING)).displayName(Text.translatable("itemGroup.sonicexe"))
                    .entries((ctx, entries) -> { for (ItemStack st : Loot.creativeTab()) entries.add(st); }).build());

    public static void register() { /* загрузка класса регистрирует предметы */ }

    /** Свойство предмета по самому предмету: чтобы работали и стеки без NBT-метки (например, взятые из креатива). */
    public static String defaultTag(Item it) {
        if (it == RING) return "ring";
        if (it == RING_MG) return "ring_mg";
        if (it == RING_RAIN) return "ring_rain";
        for (int i = 0; i < EMERALDS.length; i++) if (it == EMERALDS[i]) return "emerald:" + i;
        if (it == EMERALD_MG) return "emerald_mg";
        if (it == SNEAKERS) return "sneakers";
        if (it == GOGGLES) return "goggles";
        if (it == BLADE) return "blade";
        if (it == WINGS) return "wings";
        if (it == TOTEM) return "totem";
        if (it == APPLE) return "apple";
        if (it == CHILIDOG) return "chilidog";
        if (it == SPDBOOST) return "spdboost";
        if (it == SPRING) return "spring";
        if (it == BUBBLE) return "bubble";
        if (it == RADAR) return "radar";
        if (it == SMOKE) return "smoke";
        if (it == XP) return "xp";
        return "";
    }

    /** Материал брони (кроссовки и очки): как алмазная, но со своей текстурой надетой брони. */
    private enum SonicArmor implements ArmorMaterial {
        SNEAKERS("sonicexe:sneakers"), GOGGLES("sonicexe:goggles");
        private final String name;
        SonicArmor(String name) { this.name = name; }
        @Override public int getDurability(ArmorItem.Type type) { return type.getEquipmentSlot() == EquipmentSlot.FEET ? 429 : 363; }
        @Override public int getProtection(ArmorItem.Type type) { return 3; }
        @Override public int getEnchantability() { return 15; }
        @Override public SoundEvent getEquipSound() { return SoundEvents.ITEM_ARMOR_EQUIP_DIAMOND; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(Items.DIAMOND); }
        @Override public String getName() { return name; }
        @Override public float getToughness() { return 2f; }
        @Override public float getKnockbackResistance() { return 0f; }
    }

    private enum BladeMaterial implements ToolMaterial {
        INSTANCE;
        @Override public int getDurability() { return 1200; }
        @Override public float getMiningSpeedMultiplier() { return 8f; }
        @Override public float getAttackDamage() { return 3f; }
        @Override public int getMiningLevel() { return 3; }
        @Override public int getEnchantability() { return 15; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.ofItems(Items.DIAMOND); }
    }
}
