package pl.pteromod;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;

public final class PteroMod implements ModInitializer {
    public static final String MOD_ID = "pteromod";

    public static final Item KANAPKA = registerKanapka();

    private static Item registerKanapka() {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, "kanapka")
        );

        FoodProperties food = new FoodProperties.Builder()
                .nutrition(6)
                .saturationModifier(0.6F)
                .alwaysEdible()
                .build();

        var consumable = Consumables.defaultFood()
                .consumeSeconds(1.0F)
                .onConsume(new ApplyStatusEffectsConsumeEffect(
                        new MobEffectInstance(MobEffects.STRENGTH, 15 * 20, 0)
                ))
                .onConsume(new ApplyStatusEffectsConsumeEffect(
                        new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 1)
                ))
                .onConsume(new ApplyStatusEffectsConsumeEffect(
                        new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 30 * 20, 0)
                ))
                .build();

        Item item = new Item(new Item.Properties()
                .setId(key)
                .stacksTo(64)
                .food(food, consumable));

        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    @Override
    public void onInitialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS)
                .register(entries -> entries.accept(KANAPKA));
    }
}
