package pl.pteromod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.LinkedHashMap;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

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

    private static final List<ActiveCage> ACTIVE_CAGES = new ArrayList<>();
    public static final Item BUG_NET = registerItem("bug_net", new Item.Properties().stacksTo(1));
    public static final Item KANAPKA = registerKanapka();
    public static final Item LACIEK = registerItem("laciek", new Item.Properties().stacksTo(1));
    public static final Item MEDAL = registerItem("medal", new Item.Properties().stacksTo(1));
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
                    output.accept(BUG_NET);
                    output.accept(MEDAL);
                })
                .build();

        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, tab);
    }

    private static final class ActiveCage {
        final ServerLevel level;
        final Map<BlockPos, BlockState> original = new LinkedHashMap<>();
        final long expiresAt;

        ActiveCage(ServerLevel level, long expiresAt) {
            this.level = level;
            this.expiresAt = expiresAt;
        }
    }

    private static void placeCage(ServerLevel level, LivingEntity target) {
        BlockPos center = target.blockPosition();
        int minX = center.getX() - 5;
        int minZ = center.getZ() - 5;
        int floorY = center.getY() - 1;
        ActiveCage cage = new ActiveCage(level, level.getGameTime() + 200L);

        // A 10x10 tuff floor, 15-block-high glass walls, and a glass roof.
        for (int x = minX; x < minX + 10; x++) {
            for (int z = minZ; z < minZ + 10; z++) {
                for (int y = floorY; y <= floorY + 16; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    cage.original.put(pos, level.getBlockState(pos));
                    boolean floor = y == floorY;
                    boolean roof = y == floorY + 16;
                    boolean wall = x == minX || x == minX + 9 || z == minZ || z == minZ + 9;
                    if (floor) {
                        level.setBlock(pos, Blocks.TUFF.defaultBlockState(), 3);
                    } else if (roof || wall) {
                        boolean green = ((x + z) & 1) == 0;
                        level.setBlock(pos, (green ? Blocks.GREEN_STAINED_GLASS : Blocks.GRAY_STAINED_GLASS).defaultBlockState(), 3);
                    } else {
                        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            }
        }
        ACTIVE_CAGES.add(cage);
    }

    private static void restoreCage(ActiveCage cage) {
        for (Map.Entry<BlockPos, BlockState> entry : cage.original.entrySet()) {
            cage.level.setBlock(entry.getKey(), entry.getValue(), 3);
        }
    }

    private static void tickCages(MinecraftServer server) {
        Iterator<ActiveCage> iterator = ACTIVE_CAGES.iterator();
        while (iterator.hasNext()) {
            ActiveCage cage = iterator.next();
            if (server.getLevel(cage.level.dimension()) == null) {
                iterator.remove();
                continue;
            }

            // Creative players trapped inside an active cage are freed automatically.
            // This server-side check avoids relying on the normal block-breaking event.
            boolean creativeInside = server.getPlayerList().getPlayers().stream().anyMatch(player ->
                    player.level() == cage.level
                            && player.getAbilities().instabuild
                            && cage.original.containsKey(player.blockPosition()));

            if (creativeInside || cage.level.getGameTime() >= cage.expiresAt) {
                restoreCage(cage);
                iterator.remove();
            }
        }
    }

    @Override
    public void onInitialize() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(BUG_NET) || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }
            if (player.getCooldowns().isOnCooldown(player.getMainHandItem())) {
                player.sendSystemMessage(Component.literal("Bug Net: poczekaj na koniec cooldownu."));
                return InteractionResult.FAIL;
            }
            if (world instanceof ServerLevel serverLevel) {
                placeCage(serverLevel, target);
                player.getCooldowns().addCooldown(Identifier.fromNamespaceAndPath(MOD_ID, "bug_net"), 20 * 120);
                player.sendSystemMessage(Component.literal("Bug Net: klatka aktywna przez 10 sekund!"));
            }
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(PteroMod::tickCages);

        // A creative player can remove an active cage by breaking any one of its blocks.
        // The whole temporary structure is restored immediately and the trapped target is freed.
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerLevel serverLevel) || !player.getAbilities().instabuild) {
                return true;
            }

            Iterator<ActiveCage> cages = ACTIVE_CAGES.iterator();
            while (cages.hasNext()) {
                ActiveCage cage = cages.next();
                if (cage.level == serverLevel && cage.original.containsKey(pos)) {
                    restoreCage(cage);
                    cages.remove();
                    player.sendSystemMessage(Component.literal("Bug Net: klatka została zniszczona w trybie kreatywnym."));
                    return false;
                }
            }
            return true;
        });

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
                player.getCooldowns().addCooldown(Identifier.fromNamespaceAndPath(MOD_ID, "laciek"), 20 * 60);
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 5 * 20, 0));
                player.sendSystemMessage(Component.literal("Efekty dodatkowe Lacieka: ponownie za 60 s"));
            } else {
                long remainingSeconds = (LACIEK_BONUS_COOLDOWN_MS - (now - previous) + 999L) / 1000L;
                player.sendSystemMessage(Component.literal("Efekty dodatkowe Lacieka za: " + remainingSeconds + " s"));
            }
            return InteractionResult.PASS;
        });
    }
}
