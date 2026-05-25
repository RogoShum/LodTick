package com.rogoshum.lodtick;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Targeting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@Mod(ModLoader.MOD_ID)
public class ModLoader {
    public static final String MOD_ID = "lod_tick";
    public static final OptimizedRecord RECORD = new OptimizedRecord();

    public ModLoader(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.register(RECORD);
        modEventBus.register(new Config());
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    public static boolean continueTickLiving(LivingEntity living) {
        long start = System.nanoTime();
        boolean should = living.getCommandSenderWorld().isClientSide() || !shouldOptimizeTick(living);
        long end = System.nanoTime();

        if (RECORD.isRecording() && !living.getCommandSenderWorld().isClientSide()) {
            RECORD.addLivingRecord(end - start, !should);
        }
        return should;
    }

    public static boolean continueTickAI(LivingEntity living) {
        long start = System.nanoTime();
        boolean should = living.getCommandSenderWorld().isClientSide() || !shouldOptimizeAI(living);
        long end = System.nanoTime();

        if (RECORD.isRecording() && !living.getCommandSenderWorld().isClientSide()) {
            RECORD.addAIRecord(end - start, !should);
        }
        return should;
    }

    private static boolean shouldOptimizeTick(LivingEntity entity) {

        if (isExemptEntity(entity)) {
            return false;
        }

        ServerLevel world = (ServerLevel) entity.level();
        int minDistanceSq = Config.tickMaxDistanceSq;

        // 使用distanceToSqr避免开方
        for (Player player : world.players()) {
            if (entity.level() != player.level()) continue;

            double distanceSq = entity.distanceToSqr(player);

            // 在最小距离内，保持正常更新
            if (distanceSq <= Config.tickMinDistanceSq) {
                return false;
            }

            minDistanceSq = Math.min(minDistanceSq, (int) distanceSq);
        }

        // 根据距离计算更新频率
        int tickRate = Math.max(1, (int) Math.sqrt(minDistanceSq) / Config.tickBaseRate);

        return entity.tickCount % tickRate != 0;
    }

    private static boolean shouldOptimizeAI(LivingEntity entity) {
        if (isExemptEntity(entity)) {
            return false;
        }

        ServerLevel world = (ServerLevel) entity.level();
        boolean isVisible = false;
        int minDistanceSq = Config.aiMaxDistanceSq;

        for (Player player : world.players()) {
            if (entity.level() != player.level()) continue;

            double distanceSq = entity.distanceToSqr(player);

            // 在最小距离内，保持正常AI更新
            if (distanceSq <= Config.aiMinDistanceSq) {
                return false;
            }

            minDistanceSq = Math.min(minDistanceSq, (int) distanceSq);

            // 计算视线方向
            Vec3 toEntity = entity.position().subtract(player.position()).normalize();
            double dotProduct = player.getLookAngle().dot(toEntity);

            if (dotProduct > Config.aiDotThreshold) {
                isVisible = true;
                break;
            }
        }

        if (!isVisible) {
            // 根据距离计算更新频率
            int tickRate = Math.max(1, (int) Math.sqrt(minDistanceSq) / Config.aiBaseRate);

            return entity.tickCount % tickRate != 0;
        }

        return false;
    }

    private static boolean isExemptEntity(LivingEntity entity) {
        if (entity instanceof Player || entity.getHealth() <= 0 || entity.hurtTime > 0 || entity.deathTime > 0) {
            return true;
        }

        if (entity instanceof Targeting mob && mob.getTarget() != null) {
            return true;
        }

        ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return Config.exemptEntities.contains(entityId.toString());
    }

    @SubscribeEvent
    public void onRegisterCommand(RegisterCommandsEvent event) {
        LodTickCommand.register(event.getDispatcher());
    }
}