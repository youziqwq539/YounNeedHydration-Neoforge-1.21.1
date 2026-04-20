package com.pomelo.ynh.foundation.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.pomelo.ynh.YouNeedHydration;
import com.pomelo.ynh.foundation.hydration.HydrationEntry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class HydrationCommand {
    
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("hydration")
            .requires(source -> source.hasPermission(4))
            .then(Commands.literal("config")
                .executes(HydrationCommand::openConfig)
            )
            .then(Commands.literal("list")
                .executes(HydrationCommand::listEntries)
            )
            .then(Commands.literal("add")
                .then(Commands.argument("item", ResourceLocationArgument.id())
                    .then(Commands.argument("thirst", IntegerArgumentType.integer(0, 20))
                        .then(Commands.argument("quenched", IntegerArgumentType.integer(0, 20))
                            .executes(HydrationCommand::addEntryDefault)
                            .then(Commands.argument("duration", IntegerArgumentType.integer(1, 600))
                                .executes(HydrationCommand::addEntryWithDuration)
                            )
                        )
                    )
                )
            )
            .then(Commands.literal("remove")
                .then(Commands.argument("item", ResourceLocationArgument.id())
                    .executes(HydrationCommand::removeEntry)
                )
            )
        );
    }
    
    private static int openConfig(CommandContext<CommandSourceStack> context) {
        context.getSource().sendSuccess(() -> Component.literal("Use /hydration config to open the GUI (requires client)"), false);
        return 1;
    }
    
    private static int listEntries(CommandContext<CommandSourceStack> context) {
        var dataManager = YouNeedHydration.getHydrationDataManager();
        if (dataManager == null) {
            context.getSource().sendFailure(Component.literal("Hydration data manager not available"));
            return 0;
        }
        
        java.util.List<HydrationEntry> entries = java.util.List.copyOf(dataManager.getAllEntries());
        if (entries.isEmpty()) {
            context.getSource().sendSuccess(() -> Component.literal("No hydration entries configured"), false);
            return 1;
        }
        
        context.getSource().sendSuccess(() -> Component.literal("=== Hydration Entries ==="), false);
        for (HydrationEntry entry : entries) {
            context.getSource().sendSuccess(() -> Component.literal(
                String.format("%s: Thirst=%d, Quenched=%d, Dirty=%s, Duration=%ds, Enabled=%s",
                    entry.itemId(),
                    entry.thirstRestoration(),
                    entry.quenchedRestoration(),
                    entry.isDirty() ? "Yes" : "No",
                    entry.thirstEffectDuration(),
                    entry.enabled() ? "Yes" : "No"
                )
            ), false);
        }
        return entries.size();
    }
    
    private static int addEntryDefault(CommandContext<CommandSourceStack> context) {
        return addEntryWithDuration(context, HydrationEntry.DEFAULT_EFFECT_DURATION);
    }
    
    private static int addEntryWithDuration(CommandContext<CommandSourceStack> context) {
        int duration = IntegerArgumentType.getInteger(context, "duration");
        return addEntryWithDuration(context, duration);
    }
    
    private static int addEntryWithDuration(CommandContext<CommandSourceStack> context, int duration) {
        var dataManager = YouNeedHydration.getHydrationDataManager();
        if (dataManager == null) {
            context.getSource().sendFailure(Component.literal("Hydration data manager not available"));
            return 0;
        }
        
        ResourceLocation itemId = ResourceLocationArgument.getId(context, "item");
        int thirst = IntegerArgumentType.getInteger(context, "thirst");
        int quenched = IntegerArgumentType.getInteger(context, "quenched");
        
        HydrationEntry entry = new HydrationEntry(itemId, thirst, quenched, true, true, duration);
        dataManager.setRuntimeOverride(itemId, entry);
        
        context.getSource().sendSuccess(() -> Component.literal(
            String.format("Added hydration entry for %s: Thirst=%d, Quenched=%d, Duration=%ds",
                itemId, thirst, quenched, duration)
        ), false);
        
        return 1;
    }
    
    private static int removeEntry(CommandContext<CommandSourceStack> context) {
        var dataManager = YouNeedHydration.getHydrationDataManager();
        if (dataManager == null) {
            context.getSource().sendFailure(Component.literal("Hydration data manager not available"));
            return 0;
        }
        
        ResourceLocation itemId = ResourceLocationArgument.getId(context, "item");
        dataManager.removeRuntimeOverride(itemId);
        
        context.getSource().sendSuccess(() -> Component.literal("Removed hydration entry for " + itemId), false);
        return 1;
    }
}
