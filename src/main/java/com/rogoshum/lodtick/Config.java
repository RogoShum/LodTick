package com.rogoshum.lodtick;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Mod.EventBusSubscriber(modid = ModLoader.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    // Tick更新相关配置
    private static final ForgeConfigSpec.ConfigValue<Integer> TICK_MIN_DISTANCE = BUILDER
            .comment("Minimum distance for entity tick updates (blocks). Within this range, entities update normally")
            .define("tick_min_distance", 48);

    private static final ForgeConfigSpec.ConfigValue<Integer> TICK_MAX_DISTANCE = BUILDER
            .comment("Maximum distance for entity tick updates (blocks)")
            .define("tick_max_distance", 48);

    private static final ForgeConfigSpec.ConfigValue<Integer> TICK_BASE_RATE = BUILDER
            .comment("Base tick rate for entity updates")
            .define("tick_base_rate", 2);

    // AI更新相关配置
    private static final ForgeConfigSpec.ConfigValue<Integer> AI_MIN_DISTANCE = BUILDER
            .comment("Minimum distance for AI updates (blocks). Within this range, AI updates normally")
            .define("ai_min_distance", 32);

    private static final ForgeConfigSpec.ConfigValue<Integer> AI_MAX_DISTANCE = BUILDER
            .comment("Maximum distance for AI updates (blocks)")
            .define("ai_max_distance", 36);

    private static final ForgeConfigSpec.ConfigValue<Double> AI_DOT_THRESHOLD = BUILDER
            .comment("Dot product threshold for AI updates (0.0-1.0). 0.57 ≈ 110° FOV")
            .define("ai_dot_threshold", 0.57);

    private static final ForgeConfigSpec.ConfigValue<Integer> AI_BASE_RATE = BUILDER
            .comment("Base tick rate for AI updates")
            .define("ai_base_rate", 4);

    // 豁免实体列表
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXEMPT_ENTITIES = BUILDER
            .comment("List of entity types that are exempt from optimization")
            .defineList("exempt_entities",
                    Arrays.asList(
                            "minecraft:wither",
                            "minecraft:ender_dragon"
                    ),
                    s -> s instanceof String);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    // 运行时配置值
    public static int tickMinDistanceSq; // 存储平方值
    public static int tickMaxDistanceSq; // 存储平方值
    public static int tickBaseRate;
    public static int aiMinDistanceSq;   // 存储平方值
    public static int aiMaxDistanceSq;   // 存储平方值
    public static double aiDotThreshold;
    public static int aiBaseRate;
    public static Set<String> exemptEntities;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        // 预计算距离的平方值
        tickMinDistanceSq = TICK_MIN_DISTANCE.get() * TICK_MIN_DISTANCE.get();
        tickMaxDistanceSq = TICK_MAX_DISTANCE.get() * TICK_MAX_DISTANCE.get();
        tickBaseRate = TICK_BASE_RATE.get();

        aiMinDistanceSq = AI_MIN_DISTANCE.get() * AI_MIN_DISTANCE.get();
        aiMaxDistanceSq = AI_MAX_DISTANCE.get() * AI_MAX_DISTANCE.get();
        aiDotThreshold = AI_DOT_THRESHOLD.get();
        aiBaseRate = AI_BASE_RATE.get();

        exemptEntities = new HashSet<>(EXEMPT_ENTITIES.get());
    }
}