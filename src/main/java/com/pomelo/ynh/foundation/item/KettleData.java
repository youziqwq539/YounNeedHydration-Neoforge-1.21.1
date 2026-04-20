package com.pomelo.ynh.foundation.item;

import com.pomelo.ynh.content.purity.WaterPurity;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record KettleData(int drinksLeft, WaterPurity purity) {
    public static final Codec<KettleData> CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
            Codec.INT.fieldOf("drinks_left").forGetter(KettleData::drinksLeft),
            Codec.INT.fieldOf("purity").forGetter(data -> data.purity().getId())
        ).apply(instance, (drinks, purityId) -> new KettleData(drinks, WaterPurity.getById(purityId)))
    );
    
    public static final StreamCodec<FriendlyByteBuf, KettleData> STREAM_CODEC = StreamCodec.of(
        (buf, data) -> {
            buf.writeInt(data.drinksLeft());
            buf.writeInt(data.purity().getId());
        },
        buf -> new KettleData(buf.readInt(), WaterPurity.getById(buf.readInt()))
    );
    
    public static final int MAX_DRINKS = 5;
    
    public KettleData withDrinksLeft(int drinks) {
        return new KettleData(Math.max(0, Math.min(drinks, MAX_DRINKS)), this.purity);
    }
    
    public KettleData withPurity(WaterPurity purity) {
        return new KettleData(this.drinksLeft, purity);
    }
    
    public boolean isEmpty() {
        return drinksLeft <= 0;
    }
    
    public boolean isFull() {
        return drinksLeft >= MAX_DRINKS;
    }
    
    public static KettleData empty() {
        return new KettleData(0, WaterPurity.DIRTY);
    }
    
    public static KettleData fullDirty() {
        return new KettleData(MAX_DRINKS, WaterPurity.DIRTY);
    }
    
    public static KettleData fullPurified() {
        return new KettleData(MAX_DRINKS, WaterPurity.PURIFIED);
    }
}
