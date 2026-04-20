package com.pomelo.ynh.foundation.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record WaterBottleData(long creationTime) {
    public static final Codec<WaterBottleData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.LONG.fieldOf("creation_time").forGetter(WaterBottleData::creationTime)
        ).apply(instance, WaterBottleData::new)
    );
    
    public static final StreamCodec<ByteBuf, WaterBottleData> STREAM_CODEC = 
        StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, WaterBottleData::creationTime,
            WaterBottleData::new
        );
    
    public static WaterBottleData create(long gameTime) {
        return new WaterBottleData(gameTime);
    }
    
    public boolean shouldBecomeDirty(long currentGameTime) {
        return (currentGameTime - creationTime) >= 100;
    }
}
