package pl.pteromod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.particles.ParticleTypes;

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
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SnowballItem;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class PteroMod implements ModInitializer {
    public static final String MOD_ID = "pteromod";
    private static final long LACIEK_BONUS_COOLDOWN_MS = 60_000L;
    private static final Map<UUID, Long> LACIEK_LAST_BONUS = new HashMap<>();
    private static final Map<UUID, Long> PAD_PS5_SCALE_EXPIRY = new HashMap<>();
    private static final Identifier PAD_PS5_SCALE_MODIFIER = Identifier.fromNamespaceAndPath(MOD_ID, "pad_ps5_scale");
    private static final Map<UUID, Long> MIKROSKOP_SCALE_EXPIRY = new HashMap<>();
    private static final Identifier MIKROSKOP_SCALE_MODIFIER = Identifier.fromNamespaceAndPath(MOD_ID, "mikroskop_scale");
    private static final List<EarthCage> EARTH_CAGES = new ArrayList<>();
    private static final Map<UUID, Integer> ULTRA_ELYTRA_CHARGE = new HashMap<>();
    private static final Map<UUID, Long> ULTRA_ELYTRA_BOOST_EXPIRY = new HashMap<>();
    private static final Identifier ULTRA_ELYTRA_HEALTH = Identifier.fromNamespaceAndPath(MOD_ID, "ultra_elytra_health");
    private static final List<UltraElytraCage> ULTRA_ELYTRA_CAGES = new ArrayList<>();
    private static final class UltraElytraCage {
        final ServerLevel level; final Map<BlockPos, BlockState> original = new LinkedHashMap<>(); final long expiresAt;
        UltraElytraCage(ServerLevel level, long expiresAt) { this.level = level; this.expiresAt = expiresAt; }
    }

    private static final List<ActiveCage> ACTIVE_CAGES = new ArrayList<>();
    private static final List<PiorunStorm> ACTIVE_PIORUNS = new ArrayList<>();
    private static final List<WaterNoodleEffect> ACTIVE_WATER_NOODLES = new ArrayList<>();
    private static final Map<UUID, Long> LAPTOP_FREEZE_EXPIRY = new HashMap<>();
    private static final Map<UUID, TemporaryInventory> ROD_INVENTORIES = new HashMap<>();
    private static final Map<UUID, Integer> ICE_SWORD_KILLS = new HashMap<>();
    private static final Map<UUID, Long> ICE_SWORD_FREEZE_COOLDOWN = new HashMap<>();
    private static final Map<UUID, PawnState> PAWN_TARGETS = new HashMap<>();
    private static final Map<UUID, Long> PAWN_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Long> BANANA_ATTACK_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, Map<String, Long>> CUSTOM_COOLDOWNS = new HashMap<>();
    private static final Map<UUID, BananaGrowthState> BANANA_GROWTHS = new HashMap<>();
    private static final Identifier BANANA_SCALE_MODIFIER = Identifier.fromNamespaceAndPath(MOD_ID, "banana_growth");
    private static final class BananaGrowthState {
        final LivingEntity target;
        final ServerLevel level;
        final long expiresAt;
        BananaGrowthState(LivingEntity target, ServerLevel level, long expiresAt) {
            this.target = target; this.level = level; this.expiresAt = expiresAt;
        }
    }
    private static final class PawnState {
        final long expiresAt;
        final boolean wasNoAi;
        PawnState(long expiresAt, boolean wasNoAi) { this.expiresAt = expiresAt; this.wasNoAi = wasNoAi; }
    }
    private static final class TemporaryInventory {
        final Map<Integer, ItemStack> originals = new HashMap<>();
        final long expiresAt;
        TemporaryInventory(long expiresAt) { this.expiresAt = expiresAt; }
    }
    public static final Item BUG_NET = registerItem("bug_net", new Item.Properties().stacksTo(1));
    public static final Item KANAPKA = registerKanapka();
    public static final Item LACIEK = registerItem("laciek", new Item.Properties().stacksTo(1));
    public static final Item MEDAL = registerItem("medal", new Item.Properties().stacksTo(1));
    public static final Item TURBO_NEMOS = registerItem("turbo_nemos", new Item.Properties().stacksTo(1));
    public static final Item PIORUN_WLADCY = registerItem("piorun_wladcy", new Item.Properties().stacksTo(1));
    public static final Item SKARBONKA = registerSkarbonka();
    public static final Item MAKARON_WODNY = registerItem("makaron_wodny", new Item.Properties().stacksTo(1));
    public static final Item LAPTOP = registerItem("laptop", new Item.Properties().stacksTo(1));
    public static final Item PAD_PS5 = registerItem("pad_ps5", new Item.Properties().stacksTo(1));
    public static final Item MIKROSKOP = registerItem("mikroskop", new Item.Properties().stacksTo(1));
    public static final Item SIEKIERA_PTERODAKTYLA = registerItem("siekiera_pterodaktyla", new Item.Properties().stacksTo(1));
    public static final Item BALONIK = registerItem("balonik", new Item.Properties().stacksTo(16));
    public static final Item NIEBIESKA_BUTELKA = registerItem("niebieska_butelka", new Item.Properties().stacksTo(64));
    public static final Item CZASZKA_SZCZESCIA = registerItem("czaszka_szczescia", new Item.Properties().stacksTo(16));
    public static final Item BOMBA_MIKOLAJA = registerItem("bomba_mikolaja", new Item.Properties().stacksTo(64));
    public static final Item SWIATECZNY_BARSZCZ = registerFoodItem("swiateczny_barszcz", 4, 0.3F,
            new MobEffectInstance(MobEffects.SPEED, 5 * 20, 4),
            new MobEffectInstance(MobEffects.STRENGTH, 5 * 20, 1));
    public static final Item SWIATECZNY_PIERNIK = registerFoodItem("swiateczny_piernik", 5, 0.5F,
            new MobEffectInstance(MobEffects.HASTE, 10 * 20, 19),
            new MobEffectInstance(MobEffects.REGENERATION, 10 * 20, 4));
    public static final Item SWIATECZNA_ROZGA = registerItem("swiateczna_rozga", new Item.Properties().stacksTo(1));
    public static final Item LODOWY_MIECZ = registerItem("lodowy_miecz", new Item.Properties().stacksTo(1));
    public static final Item NAPOJ_WODY = registerItem("napoj_wody", new Item.Properties().stacksTo(16));
    public static final Item ROZOWA_MIKSTURA = registerItem("rozowa_mikstura", new Item.Properties().stacksTo(16));
    public static final Item PIONEK_SZACHOWY = registerItem("pionek_szachowy", new Item.Properties().stacksTo(16));
    public static final Item BANAN = registerItem("banan", new Item.Properties().stacksTo(16));
    public static final Item MANDARYNKA = registerFoodItem("mandarynka", 4, 0.3F, 64,
            new MobEffectInstance(MobEffects.SPEED, 5 * 20, 1));
    public static final Item PREZENT_SWiateczny = registerItem("prezent_swiateczny", new Item.Properties().stacksTo(1));
    public static final Item BUGI_BOMBA = registerItem("bugi_bomba", new Item.Properties().stacksTo(64));
    public static final Item KAPSULA_CZASU = registerItem("kapsula_czasu", new Item.Properties().stacksTo(1));
    public static final Item USUWACZ_PAJEczyn = registerItem("usuwacz_pajeczyn", new Item.Properties().stacksTo(64));
    public static final Item DODAWACZ_PAJEczyn = registerItem("dodawacz_pajeczyn", new Item.Properties().stacksTo(64));
    public static final Item SZCZESLIWA_LATARNIA = registerItem("szczesliwa_latarnia", new Item.Properties().stacksTo(1));
    private static Item registerUltraElytra() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "ultra_elytra"));
        Item.Properties properties = new Item.Properties().setId(key).durability(432)
                .delayedComponent(net.minecraft.core.component.DataComponents.GLIDER,
                        registries -> Items.ELYTRA.components().get(net.minecraft.core.component.DataComponents.GLIDER))
                .delayedComponent(net.minecraft.core.component.DataComponents.EQUIPPABLE,
                        registries -> Items.ELYTRA.components().get(net.minecraft.core.component.DataComponents.EQUIPPABLE));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties));
    }
    public static final Item ULTRA_ELYTRA = registerUltraElytra();
    public static final Block ZIEMIA_BLOCK = registerEarthBlock();
    public static final Item ZIEMIA = registerEarthBlockItem();
    public static final CreativeModeTab PRZEDMIOTY_TAB = registerPrzedmiotyTab();


    private static Block registerEarthBlock() {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(MOD_ID, "ziemia"));
        return Registry.register(BuiltInRegistries.BLOCK, key, new EarthBlock(BlockBehaviour.Properties.of().strength(50.0F, 1200.0F).setId(key)));
    }

    private static Item registerEarthBlockItem() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, "ziemia"));
        return Registry.register(BuiltInRegistries.ITEM, key, new BlockItem(ZIEMIA_BLOCK, new Item.Properties().setId(key)));
    }

    private static final class EarthBlock extends Block {
        EarthBlock(BlockBehaviour.Properties properties) { super(properties); }
        @Override
        public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
            super.setPlacedBy(level, pos, state, placer, stack);
            if (level instanceof ServerLevel serverLevel && placer instanceof Player player) createEarthCage(serverLevel, pos, player);
        }
    }

    private static final class EarthCage {
        final ServerLevel level;
        final BlockPos trigger;
        final UUID owner;
        final int minX, maxX, minZ, maxZ, minY, maxY;
        final Map<BlockPos, BlockState> original = new LinkedHashMap<>();
        final List<BlockPos> protectedBlocks = new ArrayList<>();
        EarthCage(ServerLevel level, BlockPos trigger, Player owner) {
            this.level = level; this.trigger = trigger.immutable(); this.owner = owner.getUUID();
            minX = trigger.getX() - 5; maxX = minX + 9; minZ = trigger.getZ() - 5; maxZ = minZ + 9;
            minY = trigger.getY(); maxY = minY + 5;
        }
    }

    private static void createEarthCage(ServerLevel level, BlockPos trigger, Player owner) {
        EarthCage cage = new EarthCage(level, trigger, owner);
        for (int x = cage.minX; x <= cage.maxX; x++) for (int z = cage.minZ; z <= cage.maxZ; z++) {
            for (int y = cage.minY; y <= cage.maxY; y++) {
                BlockPos p = new BlockPos(x, y, z);
                if (p.equals(trigger)) continue;
                boolean floor = y == cage.minY, roof = y == cage.maxY;
                boolean wall = x == cage.minX || x == cage.maxX || z == cage.minZ || z == cage.maxZ;
                BlockState replacement = floor ? Blocks.BLACK_TERRACOTTA.defaultBlockState()
                        : roof ? Blocks.BARRIER.defaultBlockState()
                        : wall ? Blocks.BLACK_STAINED_GLASS.defaultBlockState()
                        : Blocks.AIR.defaultBlockState();
                cage.original.put(p, level.getBlockState(p));
                level.setBlock(p, replacement, 3);
                if (floor || roof || wall) cage.protectedBlocks.add(p);
            }
        }
        owner.addEffect(new MobEffectInstance(MobEffects.SPEED, -1, 2, false, false, true));
        owner.addEffect(new MobEffectInstance(MobEffects.STRENGTH, -1, 0, false, false, true));
        owner.addEffect(new MobEffectInstance(MobEffects.HASTE, -1, 2, false, false, true));
        owner.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, -1, 4, false, false, true));
        EARTH_CAGES.add(cage);
        owner.sendSystemMessage(Component.literal("Ziemia: klatka aktywna!"));
    }

    private static void removeEarthCage(EarthCage cage, MinecraftServer server) {
        for (Map.Entry<BlockPos, BlockState> e : cage.original.entrySet()) cage.level.setBlock(e.getKey(), e.getValue(), 3);
        Player owner = server.getPlayerList().getPlayer(cage.owner);
        if (owner != null) {
            owner.removeEffect(MobEffects.SPEED); owner.removeEffect(MobEffects.STRENGTH);
            owner.removeEffect(MobEffects.HASTE); owner.removeEffect(MobEffects.FIRE_RESISTANCE);
            owner.sendSystemMessage(Component.literal("Ziemia: klatka została zniszczona, efekty usunięte."));
        }
        EARTH_CAGES.remove(cage);
    }

    private static void tickEarthCages(MinecraftServer server) {
        for (EarthCage cage : new ArrayList<>(EARTH_CAGES)) {
            if (server.getLevel(cage.level.dimension()) == null || !cage.level.getBlockState(cage.trigger).is(ZIEMIA_BLOCK)) {
                removeEarthCage(cage, server); continue;
            }
            for (Player p : cage.level.players()) {
                double x = p.getX(), y = p.getY(), z = p.getZ();
                if (x < cage.minX + 1.05 || x > cage.maxX - 0.05 || z < cage.minZ + 1.05 || z > cage.maxZ - 0.05
                        || y < cage.minY + 0.1 || y > cage.maxY - 0.2) {
                    p.teleportTo(cage.trigger.getX() + 0.5, cage.minY + 1.0, cage.trigger.getZ() + 0.5);
                }
            }
        }
    }


    private static void tickUltraElytra(MinecraftServer server) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Player player : level.players()) {
                UUID id = player.getUUID();
                boolean wearing = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).is(ULTRA_ELYTRA);
                if (wearing && player.isFallFlying()) {
                    int charge = ULTRA_ELYTRA_CHARGE.getOrDefault(id, 0);
                    if ((level.getGameTime() & 1L) == 0L) charge = Math.min(100, charge + 1);
                    ULTRA_ELYTRA_CHARGE.put(id, charge);
                    if (charge >= 100 && player.getDeltaMovement().lengthSqr() > 0.01) {
                        LivingEntity target = level.getEntitiesOfClass(LivingEntity.class,
                                player.getBoundingBox().inflate(5.0),
                                e -> e != player && e.isAlive() && e.distanceTo(player) <= 5.0)
                                .stream().min(java.util.Comparator.comparingDouble(player::distanceTo)).orElse(null);
                        if (target != null) {
                            ULTRA_ELYTRA_CHARGE.put(id, 0);
                            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 255, false, false, true));
                            target.hurt(level.damageSources().playerAttack(player), 4.0F);
                            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1, false, false, true));
                            var maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
                            if (maxHealth != null) {
                                maxHealth.removeModifier(ULTRA_ELYTRA_HEALTH);
                                maxHealth.addTransientModifier(new AttributeModifier(ULTRA_ELYTRA_HEALTH, 6.0, AttributeModifier.Operation.ADD_VALUE));
                                player.setHealth(Math.min(player.getHealth() + 6.0F, (float) maxHealth.getValue()));
                                ULTRA_ELYTRA_BOOST_EXPIRY.put(id, level.getGameTime() + 200L);
                            }
                            UltraElytraCage cage = new UltraElytraCage(level, level.getGameTime() + 200L);
                            BlockPos center = player.blockPosition();
                            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y <= 3; y++) {
                                boolean shell = y == 0 || y == 3 || x == -2 || x == 2 || z == -2 || z == 2;
                                if (!shell) continue;
                                BlockPos pos = center.offset(x, y, z);
                                cage.original.put(pos, level.getBlockState(pos));
                                level.setBlock(pos, Blocks.WHITE_WOOL.defaultBlockState(), 3);
                            }
                            ULTRA_ELYTRA_CAGES.add(cage);
                            player.sendSystemMessage(Component.literal("Ultra Elytra: moc aktywowana!"));
                        }
                    }
                } else if (!wearing) {
                    ULTRA_ELYTRA_CHARGE.remove(id);
                }
            }
        }
        Iterator<UltraElytraCage> cages = ULTRA_ELYTRA_CAGES.iterator();
        while (cages.hasNext()) {
            UltraElytraCage cage = cages.next();
            if (server.getLevel(cage.level.dimension()) == null || cage.level.getGameTime() >= cage.expiresAt) {
                for (Map.Entry<BlockPos, BlockState> entry : cage.original.entrySet())
                    cage.level.setBlock(entry.getKey(), entry.getValue(), 3);
                cages.remove();
            }
        }
        Iterator<Map.Entry<UUID, Long>> boosts = ULTRA_ELYTRA_BOOST_EXPIRY.entrySet().iterator();
        while (boosts.hasNext()) {
            Map.Entry<UUID, Long> entry = boosts.next();
            Player player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null || player.level().getGameTime() >= entry.getValue()) {
                if (player != null) {
                    var attribute = player.getAttribute(Attributes.MAX_HEALTH);
                    if (attribute != null) attribute.removeModifier(ULTRA_ELYTRA_HEALTH);
                    if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
                }
                boosts.remove();
            }
        }
    }

    private static boolean isCustomCooldownActive(Player player, String itemId, long now) {
        return now < CUSTOM_COOLDOWNS.getOrDefault(player.getUUID(), Map.of()).getOrDefault(itemId, 0L);
    }

    private static void startCustomCooldown(Player player, String itemId, long now, int ticks) {
        CUSTOM_COOLDOWNS.computeIfAbsent(player.getUUID(), ignored -> new HashMap<>()).put(itemId, now + ticks);
    }

    private static void convertNegativeEffect(LivingEntity entity, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> negative, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> positive) {
        MobEffectInstance old = entity.getEffect(negative);
        if (old != null) { entity.removeEffect(negative); entity.addEffect(new MobEffectInstance(positive, old.getDuration(), old.getAmplifier())); }
    }

    private static Item registerItem(String name, Item.Properties properties) {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, name)
        );
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
    }

    private static Item registerFoodItem(String name, int nutrition, float saturation,
            MobEffectInstance first, MobEffectInstance second) {
        return registerFoodItem(name, nutrition, saturation, 16, first, second);
    }

    private static Item registerFoodItem(String name, int nutrition, float saturation, int stackSize,
            MobEffectInstance... effects) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(MOD_ID, name));
        FoodProperties food = new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation)
                .alwaysEdible().build();
        var consumableBuilder = Consumables.defaultFood();
        for (MobEffectInstance effect : effects) {
            consumableBuilder.onConsume(new ApplyStatusEffectsConsumeEffect(effect));
        }
        return Registry.register(BuiltInRegistries.ITEM, key,
                new Item(new Item.Properties().setId(key).stacksTo(stackSize).food(food, consumableBuilder.build())));
    }

    private static Item registerSkarbonka() {
        ResourceKey<Item> key = ResourceKey.create(
                Registries.ITEM,
                Identifier.fromNamespaceAndPath(MOD_ID, "skarbonka")
        );
        return Registry.register(
                BuiltInRegistries.ITEM,
                key,
                new SnowballItem(new Item.Properties().setId(key).stacksTo(16))
        );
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
                    output.accept(TURBO_NEMOS);
                    output.accept(PIORUN_WLADCY);
                    output.accept(SKARBONKA);
                    output.accept(MAKARON_WODNY);
                    output.accept(LAPTOP);
                    output.accept(PAD_PS5);
                    output.accept(MIKROSKOP);
                    output.accept(ZIEMIA);
                    output.accept(SIEKIERA_PTERODAKTYLA);
                    output.accept(BALONIK);
                    output.accept(NIEBIESKA_BUTELKA);
                    output.accept(CZASZKA_SZCZESCIA);
                    output.accept(BOMBA_MIKOLAJA);
                    output.accept(SWIATECZNY_BARSZCZ);
                    output.accept(SWIATECZNY_PIERNIK);
                    output.accept(SWIATECZNA_ROZGA);
                    output.accept(LODOWY_MIECZ);
                    output.accept(NAPOJ_WODY);
                    output.accept(ROZOWA_MIKSTURA);
                    output.accept(PIONEK_SZACHOWY);
                    output.accept(BANAN);
                    output.accept(MANDARYNKA);
                    output.accept(PREZENT_SWiateczny);
                    output.accept(BUGI_BOMBA);
                    output.accept(KAPSULA_CZASU);
                    output.accept(USUWACZ_PAJEczyn);
                    output.accept(DODAWACZ_PAJEczyn);
                    output.accept(SZCZESLIWA_LATARNIA);
                    output.accept(ULTRA_ELYTRA);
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

    private static final class WaterNoodleEffect {
        final ServerLevel level;
        final LivingEntity target;
        long expiresAt;
        long nextDamage;

        WaterNoodleEffect(ServerLevel level, LivingEntity target) {
            this.level = level;
            this.target = target;
            this.expiresAt = level.getGameTime() + 200L;
            this.nextDamage = level.getGameTime() + 20L;
        }
    }

    private static void tickWaterNoodles(MinecraftServer server) {
        Iterator<WaterNoodleEffect> iterator = ACTIVE_WATER_NOODLES.iterator();
        while (iterator.hasNext()) {
            WaterNoodleEffect effect = iterator.next();
            long now = effect.level.getGameTime();
            if (server.getLevel(effect.level.dimension()) == null || !effect.target.isAlive()
                    || now >= effect.expiresAt) {
                iterator.remove();
                continue;
            }
            if (effect.target.isInWater() && now >= effect.nextDamage) {
                effect.target.hurt(effect.level.damageSources().magic(), 4.0F);
                effect.nextDamage = now + 20L;
            }
        }
    }

    private static void tickBananaGrowths(MinecraftServer server) {
        Iterator<Map.Entry<UUID, BananaGrowthState>> iterator = BANANA_GROWTHS.entrySet().iterator();
        while (iterator.hasNext()) {
            BananaGrowthState state = iterator.next().getValue();
            if (!state.target.isAlive() || server.getLevel(state.level.dimension()) == null
                    || state.level.getGameTime() >= state.expiresAt) {
                var scale = state.target.getAttribute(Attributes.SCALE);
                if (scale != null) scale.removeModifier(BANANA_SCALE_MODIFIER);
                iterator.remove();
            }
        }
    }

    private static final class PiorunStorm {
        final ServerLevel level;
        final LivingEntity target;
        final Map<BlockPos, BlockState> originalFire = new LinkedHashMap<>();
        int strikes = 0;
        long nextStrike;
        long fireExpires = -1L;

        PiorunStorm(ServerLevel level, LivingEntity target) {
            this.level = level;
            this.target = target;
            this.nextStrike = level.getGameTime();
        }
    }

    private static void strikePiorun(PiorunStorm storm) {
        if (storm.target.isAlive()) {
            storm.target.hurt(storm.level.damageSources().lightningBolt(), 4.0F);
            storm.level.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    storm.target.getX(), storm.target.getY() + 1.0, storm.target.getZ(),
                    28, 0.45, 0.8, 0.45, 0.08);
        }
        storm.strikes++;
        storm.nextStrike = storm.level.getGameTime() + 20L;
    }

    private static void tickPioruns(MinecraftServer server) {
        Iterator<PiorunStorm> iterator = ACTIVE_PIORUNS.iterator();
        while (iterator.hasNext()) {
            PiorunStorm storm = iterator.next();
            long now = storm.level.getGameTime();
            if (server.getLevel(storm.level.dimension()) == null) {
                iterator.remove();
                continue;
            }

            if (storm.strikes < 5 && now >= storm.nextStrike) {
                strikePiorun(storm);
                if (storm.strikes == 5) {
                    BlockPos center = storm.target.blockPosition();
                    // Nine fire blocks form the 3x3 hazard; two extra flame bursts
                    // make the requested eleven visible fire points.
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dz = -1; dz <= 1; dz++) {
                            BlockPos pos = center.offset(dx, 0, dz);
                            BlockState old = storm.level.getBlockState(pos);
                            if (old.isAir()) {
                                storm.originalFire.put(pos, old);
                                storm.level.setBlock(pos, Blocks.FIRE.defaultBlockState(), 3);
                            }
                        }
                    }
                    for (int i = 0; i < 11; i++) {
                        double angle = (Math.PI * 2.0 * i) / 11.0;
                        storm.level.sendParticles(ParticleTypes.FLAME,
                                center.getX() + 0.5 + Math.cos(angle),
                                center.getY() + 0.25,
                                center.getZ() + 0.5 + Math.sin(angle),
                                8, 0.12, 0.18, 0.12, 0.01);
                    }
                    storm.target.setRemainingFireTicks(60);
                    storm.fireExpires = now + 60L;
                }
            }

            if (storm.fireExpires >= 0L && now >= storm.fireExpires) {
                for (Map.Entry<BlockPos, BlockState> entry : storm.originalFire.entrySet()) {
                    storm.level.setBlock(entry.getKey(), entry.getValue(), 3);
                }
                iterator.remove();
            }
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

    private static void placeTurboNemos(ServerLevel level, LivingEntity target) {
        BlockPos center = target.blockPosition();
        int minX = center.getX() - 3;
        int minZ = center.getZ() - 3;
        int baseY = center.getY() - 1;
        Map<BlockPos, BlockState> original = new LinkedHashMap<>();

        // 6x6 footprint, 7 blocks tall. The two adjacent front openings
        // are each 2 blocks wide: one is 2 blocks high, the other 3.
        for (int x = minX; x < minX + 6; x++) {
            for (int z = minZ; z < minZ + 6; z++) {
                for (int y = baseY; y < baseY + 7; y++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    boolean boundary = x == minX || x == minX + 5 || z == minZ || z == minZ + 5
                            || y == baseY || y == baseY + 6;
                    if (!boundary) continue;

                    // Front side is z == minZ. Two neighbouring 2-wide entrances.
                    boolean firstOpening = z == minZ && x >= minX + 1 && x <= minX + 2
                            && y >= baseY + 1 && y <= baseY + 2;
                    boolean secondOpening = z == minZ && x >= minX + 3 && x <= minX + 4
                            && y >= baseY + 1 && y <= baseY + 3;
                    if (firstOpening || secondOpening) continue;

                    original.put(pos, level.getBlockState(pos));
                    level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
                }
            }
        }

        // Cobwebs above and below the taller opening; levers flank the shorter opening
        // at its lower and upper edges, and the taller opening has a centre lever.
        BlockPos webBottom = new BlockPos(minX + 3, baseY + 1, minZ);
        BlockPos webTop = new BlockPos(minX + 3, baseY + 5, minZ);
        original.put(webBottom, level.getBlockState(webBottom));
        original.put(webTop, level.getBlockState(webTop));
        level.setBlock(webBottom, Blocks.COBWEB.defaultBlockState(), 3);
        level.setBlock(webTop, Blocks.COBWEB.defaultBlockState(), 3);

        BlockPos leverLow = new BlockPos(minX + 1, baseY + 1, minZ);
        BlockPos leverHigh = new BlockPos(minX + 1, baseY + 2, minZ);
        BlockPos leverTall = new BlockPos(minX + 4, baseY + 2, minZ);
        for (BlockPos pos : List.of(leverLow, leverHigh, leverTall)) {
            original.put(pos, level.getBlockState(pos));
            level.setBlock(pos, Blocks.LEVER.defaultBlockState(), 3);
        }

        ActiveCage cage = new ActiveCage(level, level.getGameTime() + 20L * 30L);
        cage.original.putAll(original);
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
            if (cage.level.getGameTime() >= cage.expiresAt) {
                restoreCage(cage);
                iterator.remove();
            }
        }
    }

    @Override
    public void onInitialize() {

        UseItemCallback.EVENT.register((player, world, hand) -> {
            ItemStack held = player.getItemInHand(hand);
            if (!held.is(NAPOJ_WODY) && !held.is(ROZOWA_MIKSTURA)) return InteractionResult.PASS;
            if (world.isClientSide()) return InteractionResult.SUCCESS;
            if (held.is(ROZOWA_MIKSTURA) && isCustomCooldownActive(player, "rozowa_mikstura", world.getGameTime())) return InteractionResult.FAIL;
            if (held.is(NAPOJ_WODY)) {
                MobEffectInstance[] choices = { new MobEffectInstance(MobEffects.SPEED,200,0), new MobEffectInstance(MobEffects.HASTE,200,0), new MobEffectInstance(MobEffects.STRENGTH,200,0), new MobEffectInstance(MobEffects.RESISTANCE,200,0), new MobEffectInstance(MobEffects.JUMP_BOOST,200,0), new MobEffectInstance(MobEffects.REGENERATION,200,0), new MobEffectInstance(MobEffects.FIRE_RESISTANCE,200,0), new MobEffectInstance(MobEffects.LUCK,200,0), new MobEffectInstance(MobEffects.NIGHT_VISION,200,0) };
                MobEffectInstance selected = choices[ThreadLocalRandom.current().nextInt(choices.length)];
                player.addEffect(new MobEffectInstance(selected.getEffect(), 200, ThreadLocalRandom.current().nextInt(3)));
                player.sendSystemMessage(Component.literal("Napój Wody: wylosowano pozytywny efekt!"));
            } else {
                convertNegativeEffect(player, MobEffects.SLOWNESS, MobEffects.SPEED);
                convertNegativeEffect(player, MobEffects.WEAKNESS, MobEffects.STRENGTH);
                convertNegativeEffect(player, MobEffects.POISON, MobEffects.REGENERATION);
                convertNegativeEffect(player, MobEffects.WITHER, MobEffects.REGENERATION);
                convertNegativeEffect(player, MobEffects.MINING_FATIGUE, MobEffects.HASTE);
                convertNegativeEffect(player, MobEffects.BLINDNESS, MobEffects.NIGHT_VISION);
                convertNegativeEffect(player, MobEffects.HUNGER, MobEffects.SATURATION);
                player.sendSystemMessage(Component.literal("Różowa Mikstura: negatywne efekty zostały oczyszczone!"));
                startCustomCooldown(player, "rozowa_mikstura", world.getGameTime(), 20 * 30);
            }
            if (!player.getAbilities().instabuild) held.shrink(1);
            return InteractionResult.SUCCESS;
        });
        // Microscope: shrink the user to approximately one block tall for two minutes.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getItemInHand(hand).is(MIKROSKOP)) return InteractionResult.PASS;
            if (world.isClientSide()) return InteractionResult.SUCCESS;
            if (isCustomCooldownActive(player, "mikroskop", world.getGameTime())) {
                player.sendSystemMessage(Component.literal("Mikroskop: umiejętność odnawia się przez 5 minut."));
                return InteractionResult.FAIL;
            }
            var scaleAttribute = player.getAttribute(Attributes.SCALE);
            if (scaleAttribute != null) {
                scaleAttribute.removeModifier(MIKROSKOP_SCALE_MODIFIER);
                // 1.8-block player * 0.55 scale is approximately one block tall.
                scaleAttribute.addTransientModifier(new AttributeModifier(
                        MIKROSKOP_SCALE_MODIFIER, -0.45, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                MIKROSKOP_SCALE_EXPIRY.put(player.getUUID(), world.getGameTime() + 20L * 120L);
            }
            startCustomCooldown(player, "mikroskop", world.getGameTime(), 20 * 300);
            player.sendSystemMessage(Component.literal("Mikroskop: zmniejszono cię na 2 minuty!"));
            return InteractionResult.SUCCESS;
        });

        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (damageSource.getEntity() instanceof Player killer && killer.getMainHandItem().is(LODOWY_MIECZ)) {
                int kills = ICE_SWORD_KILLS.merge(killer.getUUID(), 1, Integer::sum);
                killer.sendSystemMessage(Component.literal("Lodowy Miecz: " + Math.min(kills, 100) + "/100"));
                if (kills == 100) killer.sendSystemMessage(Component.literal("Lodowy Miecz osiągnął Ostrość IX!"));
            }
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND || !player.getMainHandItem().is(LODOWY_MIECZ) || !(entity instanceof LivingEntity target)) return InteractionResult.PASS;
            int kills = ICE_SWORD_KILLS.getOrDefault(player.getUUID(), 0);
            if (kills >= 100) target.hurt(world.damageSources().playerAttack(player), 7.0F);
            long now = world.getGameTime();
            if (now >= ICE_SWORD_FREEZE_COOLDOWN.getOrDefault(player.getUUID(), 0L)) {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 255));
                target.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 60, 250));
                target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 60, 255));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 255));
                ICE_SWORD_FREEZE_COOLDOWN.put(player.getUUID(), now + 400L);
            }
            return InteractionResult.PASS;
        });
        // Laptop right-click: freeze nearby living entities for two seconds.
        UseItemCallback.EVENT.register((player, world, hand) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(LAPTOP)) return InteractionResult.PASS;
            if (isCustomCooldownActive(player, "laptop_freeze", world.getGameTime())) {
                return InteractionResult.FAIL;
            }
            if (world instanceof ServerLevel serverLevel) {
                for (LivingEntity target : serverLevel.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(10.0), e -> e != player && e.isAlive())) {
                    target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 255, false, false, true));
                    target.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 40, 250, false, false, true));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 255, false, false, true));
                }
                startCustomCooldown(player, "laptop_freeze", world.getGameTime(), 20 * 180);
                player.sendSystemMessage(Component.literal("Laptop: zamrożono pobliskie byty na 2 sekundy."));
            }
            return InteractionResult.SUCCESS;
        });

        // Skarbonka swaps the user with the entity that was right-clicked.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(SKARBONKA) || !(entity instanceof LivingEntity target)
                    || target == player || !target.isAlive()) return InteractionResult.PASS;
            if (world instanceof ServerLevel) {
                double px = player.getX(), py = player.getY(), pz = player.getZ();
                float playerYaw = player.getYRot(), playerPitch = player.getXRot();
                double tx = target.getX(), ty = target.getY(), tz = target.getZ();
                float targetYaw = target.getYRot(), targetPitch = target.getXRot();
                player.teleportTo(tx, ty, tz);
                target.teleportTo(px, py, pz);
                player.setYRot(targetYaw); player.setXRot(targetPitch);
                target.setYRot(playerYaw); target.setXRot(playerPitch);
                player.addEffect(new MobEffectInstance(MobEffects.LUCK, 5 * 60 * 20, 2));
                player.sendSystemMessage(Component.literal("Skarbonka: zamiana miejsc zakończona!"));
            }
            return InteractionResult.SUCCESS;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(MEDAL) || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }
            if (world instanceof ServerLevel serverLevel) {
                target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 3 * 20, 255));
                if (target instanceof Player caughtPlayer) {
                    caughtPlayer.getCooldowns().addCooldown(Identifier.fromNamespaceAndPath("minecraft", "ender_pearl"), 10 * 20);
                    caughtPlayer.getCooldowns().addCooldown(Identifier.fromNamespaceAndPath("minecraft", "firework_rocket"), 20 * 20);
                    caughtPlayer.stopFallFlying();
                }
                player.sendSystemMessage(Component.literal("Medal: cel unieruchomiony!"));
            }
            return InteractionResult.SUCCESS;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !(player.getMainHandItem().is(BUG_NET) || player.getMainHandItem().is(TURBO_NEMOS)) || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }
            String cageItemId = player.getMainHandItem().is(TURBO_NEMOS) ? "turbo_nemos" : "bug_net";
            if (isCustomCooldownActive(player, cageItemId, world.getGameTime())) {
                player.sendSystemMessage(Component.literal("Bug Net: poczekaj na koniec cooldownu."));
                return InteractionResult.FAIL;
            }
            if (world instanceof ServerLevel serverLevel) {
                if (player.getMainHandItem().is(TURBO_NEMOS)) {
                    placeTurboNemos(serverLevel, target);
                    player.sendSystemMessage(Component.literal("TURBO NEMOS: obsydianowa pułapka aktywna!"));
                } else {
                    placeCage(serverLevel, target);
                    startCustomCooldown(player, "bug_net", world.getGameTime(), 20 * 120);
                    player.sendSystemMessage(Component.literal("Bug Net: klatka aktywna przez 10 sekund!"));
                }
            }
            return InteractionResult.SUCCESS;
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            tickCages(server);
            tickEarthCages(server);
            tickUltraElytra(server);
            tickPioruns(server);
            tickWaterNoodles(server);
            tickBananaGrowths(server);
            Iterator<Map.Entry<UUID, PawnState>> pawnIterator = PAWN_TARGETS.entrySet().iterator();
            while (pawnIterator.hasNext()) {
                Map.Entry<UUID, PawnState> entry = pawnIterator.next();
                if (server.overworld().getGameTime() < entry.getValue().expiresAt) continue;
                for (ServerLevel level : server.getAllLevels()) {
                    LivingEntity target = level.getEntitiesOfClass(LivingEntity.class,
                            new net.minecraft.world.phys.AABB(-3.0E7, -2048, -3.0E7, 3.0E7, 2048, 3.0E7),
                            e -> e.getUUID().equals(entry.getKey())).stream().findFirst().orElse(null);
                    if (target instanceof Mob mob) mob.setNoAi(entry.getValue().wasNoAi);
                    if (target != null) target.removeEffect(MobEffects.SLOWNESS);
                }
                pawnIterator.remove();
            }
            Iterator<Map.Entry<UUID, TemporaryInventory>> rodIterator = ROD_INVENTORIES.entrySet().iterator();
            while (rodIterator.hasNext()) {
                Map.Entry<UUID, TemporaryInventory> entry = rodIterator.next();
                Player affected = server.getPlayerList().getPlayer(entry.getKey());
                if (affected != null && affected.level().getGameTime() >= entry.getValue().expiresAt) {
                    for (Map.Entry<Integer, ItemStack> original : entry.getValue().originals.entrySet()) {
                        affected.getInventory().setItem(original.getKey(), original.getValue().copy());
                    }
                    affected.getInventory().setChanged();
                    affected.sendSystemMessage(Component.literal("Świąteczna Rózga: twoje przedmioty wróciły!"));
                    rodIterator.remove();
                }
            }
            Iterator<Map.Entry<UUID, Long>> microscopeIterator = MIKROSKOP_SCALE_EXPIRY.entrySet().iterator();
            while (microscopeIterator.hasNext()) {
                Map.Entry<UUID, Long> entry = microscopeIterator.next();
                Player scaledPlayer = server.getPlayerList().getPlayer(entry.getKey());
                if (scaledPlayer == null || scaledPlayer.level().getGameTime() >= entry.getValue()) {
                    if (scaledPlayer != null) {
                        var scaleAttribute = scaledPlayer.getAttribute(Attributes.SCALE);
                        if (scaleAttribute != null) scaleAttribute.removeModifier(MIKROSKOP_SCALE_MODIFIER);
                        scaledPlayer.sendSystemMessage(Component.literal("Mikroskop: wróciłeś do normalnego rozmiaru."));
                    }
                    microscopeIterator.remove();
                }
            }

            Iterator<Map.Entry<UUID, Long>> scaleIterator = PAD_PS5_SCALE_EXPIRY.entrySet().iterator();
            while (scaleIterator.hasNext()) {
                Map.Entry<UUID, Long> entry = scaleIterator.next();
                Player scaledPlayer = server.getPlayerList().getPlayer(entry.getKey());
                if (scaledPlayer == null || scaledPlayer.level().getGameTime() >= entry.getValue()) {
                    if (scaledPlayer != null) {
                        var scaleAttribute = scaledPlayer.getAttribute(Attributes.SCALE);
                        if (scaleAttribute != null) scaleAttribute.removeModifier(PAD_PS5_SCALE_MODIFIER);
                    }
                    scaleIterator.remove();
                }
            }
        });

        // Active Bug Net cages cannot be dismantled one block at a time in creative mode.
        // They remain intact until their normal timer expires.
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            if (!(world instanceof ServerLevel serverLevel)) {
                return true;
            }
            for (EarthCage cage : new ArrayList<>(EARTH_CAGES)) {
                if (cage.level == serverLevel && !cage.trigger.equals(pos) && cage.protectedBlocks.contains(pos)) {
                    player.sendSystemMessage(Component.literal("Ziemia: elementów klatki nie można niszczyć."));
                    return false;
                }
            }
            for (ActiveCage cage : ACTIVE_CAGES) {
                if (cage.level == serverLevel && cage.original.containsKey(pos)) {
                    player.sendSystemMessage(Component.literal("Bug Net: klatka jest tymczasowa i nie można jej rozebrać."));
                    return false;
                }
            }
            return true;
        });

        // Pionek Szachowy: unieruchamia cel na 10 sekund; cooldown 4 minuty.
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(PIONEK_SZACHOWY)
                    || !(entity instanceof LivingEntity target) || target == player || !target.isAlive()) {
                return InteractionResult.PASS;
            }
            long now = world.getGameTime();
            if (now < PAWN_COOLDOWNS.getOrDefault(player.getUUID(), 0L)) {
                player.sendSystemMessage(Component.literal("Pionek Szachowy: poczekaj na koniec cooldownu."));
                return InteractionResult.FAIL;
            }
            boolean wasNoAi = target instanceof Mob mob && mob.isNoAi();
            if (target instanceof Mob mob) mob.setNoAi(true);
            target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 10 * 20, 10, false, false, true));
            PAWN_TARGETS.put(target.getUUID(), new PawnState(now + 10 * 20L, wasNoAi));
            PAWN_COOLDOWNS.put(player.getUUID(), now + 4 * 60 * 20L);
            player.sendSystemMessage(Component.literal("Pionek Szachowy: cel unieruchomiony na 10 sekund."));
            return InteractionResult.SUCCESS;
        });

        // A player affected by the pawn cannot initiate attacks until the effect expires.
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (PAWN_TARGETS.containsKey(player.getUUID())) return InteractionResult.FAIL;
            return InteractionResult.PASS;
        });

        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(PIORUN_WLADCY) || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }
            if (isCustomCooldownActive(player, "piorun_wladcy", world.getGameTime())) {
                player.sendSystemMessage(Component.literal("Piorun Władcy: poczekaj na koniec cooldownu."));
                return InteractionResult.FAIL;
            }
            if (world instanceof ServerLevel serverLevel) {
                player.swing(hand);
                PiorunStorm storm = new PiorunStorm(serverLevel, target);
                ACTIVE_PIORUNS.add(storm);
                strikePiorun(storm);
                startCustomCooldown(player, "piorun_wladcy", world.getGameTime(), 20 * 180);
                player.sendSystemMessage(Component.literal("Piorun Władcy: burza nadciąga!"));
            }
            return InteractionResult.SUCCESS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !(entity instanceof LivingEntity target)) {
                return InteractionResult.PASS;
            }

            if (player.getMainHandItem().is(SWIATECZNA_ROZGA)) {
                if (!(target instanceof Player affected)) {
                    player.sendSystemMessage(Component.literal("Świąteczna Rózga działa tylko na graczy."));
                    return InteractionResult.FAIL;
                }
                if (isCustomCooldownActive(player, "swiateczna_rozga", world.getGameTime())
                        || ROD_INVENTORIES.containsKey(affected.getUUID())) return InteractionResult.FAIL;
                TemporaryInventory temporary = new TemporaryInventory(affected.level().getGameTime() + 30L * 20L);
                for (int i = 0; i < affected.getInventory().getContainerSize(); i++) {
                    ItemStack stack = affected.getInventory().getItem(i);
                    if (!stack.isEmpty() && stack.getMaxStackSize() > 1) {
                        temporary.originals.put(i, stack.copy());
                        affected.getInventory().setItem(i, new ItemStack(Items.COAL, stack.getCount()));
                    }
                }
                affected.getInventory().setChanged();
                ROD_INVENTORIES.put(affected.getUUID(), temporary);
                startCustomCooldown(player, "swiateczna_rozga", world.getGameTime(), 20 * 60);
                player.sendSystemMessage(Component.literal("Świąteczna Rózga: przedmioty zamienione na węgiel na 30 sekund!"));
                affected.sendSystemMessage(Component.literal("Świąteczna Rózga: twoje przedmioty wrócą za 30 sekund."));
                return InteractionResult.SUCCESS;
            }

            if (player.getMainHandItem().is(MAKARON_WODNY)) {
                LivingEntity noodleTarget = target;
                if (isCustomCooldownActive(player, "makaron_wodny", world.getGameTime())) {
                    return InteractionResult.FAIL;
                }
                noodleTarget.hurt(world.damageSources().playerAttack(player), 9.5F);
                if (world instanceof ServerLevel serverLevel) {
                    ACTIVE_WATER_NOODLES.add(new WaterNoodleEffect(serverLevel, noodleTarget));
                }
                startCustomCooldown(player, "makaron_wodny", world.getGameTime(), 20 * 5);
                player.sendSystemMessage(Component.literal("Makaron Wodny: efekt wodny nałożony!"));
                return InteractionResult.SUCCESS;
            }

            if (!player.getMainHandItem().is(LACIEK)) {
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

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(PAD_PS5) || !(entity instanceof LivingEntity)) {
                return InteractionResult.PASS;
            }
            if (isCustomCooldownActive(player, "pad_ps5", world.getGameTime())) {
                return InteractionResult.FAIL;
            }
            player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 5 * 20, 1));
            player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 7 * 20, 1));
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 5 * 20, 2));
            var scaleAttribute = player.getAttribute(Attributes.SCALE);
            if (scaleAttribute != null) {
                scaleAttribute.addTransientModifier(new AttributeModifier(
                        PAD_PS5_SCALE_MODIFIER, -0.75, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                PAD_PS5_SCALE_EXPIRY.put(player.getUUID(), player.level().getGameTime() + 20 * 20L);
            }
            startCustomCooldown(player, "pad_ps5", world.getGameTime(), 20 * 150);
            player.sendSystemMessage(Component.literal("Pad od PS5: efekty aktywne!"));
            return InteractionResult.PASS;
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClientSide() || hand != net.minecraft.world.InteractionHand.MAIN_HAND
                    || !player.getMainHandItem().is(BANAN) || !(entity instanceof LivingEntity target)
                    || !target.isAlive()) return InteractionResult.PASS;
            long now = world.getGameTime();
            if (now < BANANA_ATTACK_COOLDOWNS.getOrDefault(player.getUUID(), 0L)) {
                // Cooldown blocks only the banana effect, not ordinary melee attacks.
                return InteractionResult.PASS;
            }
            if (world instanceof ServerLevel serverLevel) {
                var scale = target.getAttribute(Attributes.SCALE);
                if (scale != null) {
                    scale.removeModifier(BANANA_SCALE_MODIFIER);
                    scale.addTransientModifier(new AttributeModifier(
                            BANANA_SCALE_MODIFIER, 2.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
                    BANANA_GROWTHS.put(target.getUUID(),
                            new BananaGrowthState(target, serverLevel, serverLevel.getGameTime() + 20L * 20L));
                }
                target.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 20 * 20, 0));
                BANANA_ATTACK_COOLDOWNS.put(player.getUUID(), now + 20L * 60L);
                player.sendSystemMessage(Component.literal("Banan: cel urósł i dostał mdłości na 20 sekund!"));
            }
            return InteractionResult.PASS;
        });
    }
}
