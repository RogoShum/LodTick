package com.rogoshum.lodtick;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class LodTickCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("lod_tick")
                .then(Commands.literal("record")
                        .executes(ctx -> {
                            ModLoader.RECORD.startRecord(ctx.getSource(), 3);
                            return 1;
                        })
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                .executes(ctx -> {
                                    int seconds = IntegerArgumentType.getInteger(ctx, "seconds");
                                    ModLoader.RECORD.startRecord(ctx.getSource(), seconds);
                                    return 1;
                                })
                        )
                )
        );
    }
}