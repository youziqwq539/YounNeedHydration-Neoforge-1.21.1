package com.pomelo.ynh.foundation.hydration;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record HydrationEntry(
    ResourceLocation itemId,
    int thirstRestoration,
    int quenchedRestoration,
    boolean isDirty,
    boolean enabled,
    int thirstEffectDuration
) {
    public static final int DEFAULT_EFFECT_DURATION = 30;
    
    public static final Codec<HydrationEntry> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            ResourceLocation.CODEC.fieldOf("item").forGetter(HydrationEntry::itemId),
            Codec.INT.fieldOf("thirst_restoration").forGetter(HydrationEntry::thirstRestoration),
            Codec.INT.fieldOf("quenched_restoration").forGetter(HydrationEntry::quenchedRestoration),
            Codec.BOOL.optionalFieldOf("is_dirty", false).forGetter(HydrationEntry::isDirty),
            Codec.BOOL.optionalFieldOf("enabled", true).forGetter(HydrationEntry::enabled),
            Codec.INT.optionalFieldOf("thirst_effect_duration", DEFAULT_EFFECT_DURATION).forGetter(HydrationEntry::thirstEffectDuration)
        ).apply(instance, HydrationEntry::new)
    );

    public HydrationEntry withEnabled(boolean enabled) {
        return new HydrationEntry(itemId, thirstRestoration, quenchedRestoration, isDirty, enabled, thirstEffectDuration);
    }
    
    public int getEffectDurationTicks() {
        return thirstEffectDuration * 20;
    }
}
