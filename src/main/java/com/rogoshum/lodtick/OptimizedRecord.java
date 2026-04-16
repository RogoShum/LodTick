package com.rogoshum.lodtick;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class OptimizedRecord {
    private static final double STANDARD_TICK_MS = 50.0;

    private boolean isRecording = false;
    private int recordTicks = 0;
    private int recordTicksLeft = 0;
    private CommandSourceStack recordSource;

    private int livingTotal = 0;
    private int livingOptimized = 0;
    private long livingNano = 0;

    private int aiTotal = 0;
    private int aiOptimized = 0;
    private long aiNano = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (!isRecording || event.phase != TickEvent.Phase.END) return;

        if (--recordTicksLeft <= 0) {
            stopRecord();
        }
    }

    public void addLivingRecord(long time, boolean optimized) {
        livingTotal++;
        livingNano += time;
        if (optimized) {
            livingOptimized++;
        }
    }

    public void addAIRecord(long time, boolean optimized) {
        aiTotal++;
        aiNano += time;
        if (optimized) {
            aiOptimized++;
        }
    }

    public void startRecord(CommandSourceStack source, int seconds) {
        if (isRecording) {
            source.sendFailure(Component.literal("Recording already running!").withStyle(ChatFormatting.RED));
            return;
        }

        seconds = Math.max(1, seconds);

        isRecording = true;
        recordSource = source;

        livingTotal = livingOptimized = 0;
        aiTotal = aiOptimized = 0;
        livingNano = aiNano = 0;

        recordTicksLeft = seconds * 20;
        recordTicks = recordTicksLeft;

        int finalSeconds = seconds;
        source.sendSuccess(() -> Component.literal("Recording for " + finalSeconds + " seconds...").withStyle(ChatFormatting.GREEN), false);
    }

    private void stopRecord() {
        isRecording = false;

        double totalRecordTimeMs = recordTicks * STANDARD_TICK_MS;

        double livingMs = livingNano / 1_000_000.0;
        double aiMs = aiNano / 1_000_000.0;

        double livingOptPercent = livingTotal == 0 ? 0 : (livingOptimized * 100.0 / livingTotal);
        double aiOptPercent = aiTotal == 0 ? 0 : (aiOptimized * 100.0 / aiTotal);

        double livingTimePercent = (livingMs / totalRecordTimeMs) * 100.0;
        double aiTimePercent = (aiMs / totalRecordTimeMs) * 100.0;

        ChatFormatting lc = getColorForRate(livingOptPercent);
        ChatFormatting ac = getColorForRate(aiOptPercent);

        if (recordSource != null) {
            recordSource.sendSuccess(() -> Component.literal("===== LOD Tick Record =====\n")
                            // Living 行
                            .append("Living Tick: ")
                            .append(Component.literal(livingOptimized + "/" + livingTotal))
                            .append(" (").append(Component.literal(String.format("%.2f%%", livingOptPercent)).withStyle(lc)).append(")")
                            .append(" | Time: ").append(Component.literal(String.format("%.2fms", livingMs / recordTicks)))
                            .append(" | ").append(Component.literal(String.format("%.2f%%", livingTimePercent)).withStyle(ChatFormatting.GOLD))
                            .append("\n")

                            // AI 行
                            .append("AI Tick: ")
                            .append(Component.literal(aiOptimized + "/" + aiTotal))
                            .append(" (").append(Component.literal(String.format("%.2f%%", aiOptPercent)).withStyle(ac)).append(")")
                            .append(" | Time: ").append(Component.literal(String.format("%.2fms", aiMs / recordTicks)))
                            .append(" | ").append(Component.literal(String.format("%.2f%%", aiTimePercent)).withStyle(ChatFormatting.GOLD)),
                    false
            );
        }

        recordSource = null;
    }

    public boolean isRecording() {
        return isRecording;
    }

    private static ChatFormatting getColorForRate(double rate) {
        if (rate <= 25.0) return ChatFormatting.DARK_RED;
        if (rate <= 65.0) return ChatFormatting.YELLOW;
        return ChatFormatting.DARK_GREEN;
    }
}