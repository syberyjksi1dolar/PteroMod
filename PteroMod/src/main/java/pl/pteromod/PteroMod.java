package pl.pteromod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class PteroMod implements ModInitializer {
    public static final String MOD_ID = "pteromod";
    private static final long LACIEK_BONUS_COOLDOWN_MS = 60_000L;
    private static final Map<UUID, Long> LACIEK_LAST_BONUS = new HashMap<>();

    public static final Item KANAPKA = registerKanapka();
    public static final Item LACIEK = registerItem("laciek", new Item.Properties().stacksTo(1));
    public static final CreativeModeTab PRZEDMIOTY_TAB = registerPrzedmiotyTab();

    private static Item registerItem(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, name)
        );
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }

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

    private static CreativeModeTab registerPrzedmiotyTab() {
        Identifier id = Identifier.fromNamespaceAndPath(MOD_ID, "przedmioty");
        CreativeModeTab tab = FabricCreativeModeTab.builder()
                .icon(() -> new ItemStack(LACIEK))
                .title(Component.translatable("creativeTab.pteromod.przedmioty"))
                .displayItems((context, output) -> {
                    output.accept(KANAPKA);
                    output.accept(LACIEK);
                })
                .build();

        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
    }

    @Override
    public void onInitialize() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(LACIEK) || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }

            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 5 * 20, 1));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 5 * 20, 0));

            long now = System.currentTimeMillis();
            long previous = LACIEK_LAST_BONUS.getOrDefault(player.getUUID(), 0L);
            if (now - previous >= LACIEK_BONUS_COOLDOWN_MS) {
                LACIEK_LAST_BONUS.put(player.getUUID(), now);
                player.getCooldowns().addCooldown(LACIEK, 20 * 60);
                // Bonus damage effect is applied for five seconds.
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 5 * 20, 0));
                player.displayClientMessage(Component.literal("Efekty dodatkowe Lacieka: ponownie za 60 s"), true);
            } else {
                long remainingSeconds = (LACIEK_BONUS_COOLDOWN_MS - (now - previous) + 999L) / 1000L;
                player.displayClientMessage(Component.literal("Efekty dodatkowe Lacieka za: " + remainingSeconds + " s"), true);
            }
            return InteractionResult.PASS;
        });
    }
}
