package com.pomelo.ynh.content.thirst;

import com.pomelo.ynh.content.registry.EffectInit;
import com.pomelo.ynh.foundation.capability.IThirst;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

public class PlayerThirst implements IThirst {
    private final Player player;
    
    private int thirst = 20;
    private int quenched = 5;
    private float exhaustion = 0;
    private int damageTimer = 0;
    private boolean shouldTickThirst = true;
    
    // 疾跑距离追踪
    private double lastSprintX = 0;
    private double lastSprintY = 0;
    private double lastSprintZ = 0;
    private double sprintDistance = 0;
    private boolean wasSprinting = false;

    public PlayerThirst(Player player) {
        this.player = player;
        // 初始化位置
        this.lastSprintX = player.getX();
        this.lastSprintY = player.getY();
        this.lastSprintZ = player.getZ();
    }

    @Override
    public int getThirst() {
        return thirst;
    }

    @Override
    public void setThirst(int value) {
        this.thirst = Mth.clamp(value, 0, 20);
    }

    @Override
    public int getQuenched() {
        return quenched;
    }

    @Override
    public void setQuenched(int value) {
        this.quenched = Mth.clamp(value, 0, 20);
    }

    @Override
    public float getExhaustion() {
        return exhaustion;
    }

    @Override
    public void setExhaustion(float value) {
        this.exhaustion = value;
    }

    @Override
    public void setShouldTickThirst(boolean value) {
        this.shouldTickThirst = value;
    }

    @Override
    public boolean getShouldTickThirst() {
        return shouldTickThirst;
    }

    @Override
    public void drink(int thirst, int quenched) {
        int extraQuenched = Math.max(this.thirst + thirst - 20, 0);
        this.thirst = Math.min(this.thirst + thirst, 20);
        this.quenched = Math.min(this.quenched + quenched + extraQuenched, this.thirst);
    }

    @Override
    public void tick() {
        if (!shouldTickThirst) {
            return;
        }
        
        if (player.getAbilities().invulnerable) {
            return;
        }

        Difficulty difficulty = player.level().getDifficulty();
        
        boolean hasThirstEffect = player.hasEffect(EffectInit.THIRST);
        float exhaustionMultiplier = hasThirstEffect ? 2.0f : 1.0f;
        
        trackSprintDistance(exhaustionMultiplier);
        
        if (player.tickCount % 20 == 0) {
            exhaustion += 0.05f * exhaustionMultiplier;
            
            if (player.isSwimming()) {
                exhaustion += 0.03f * exhaustionMultiplier;
            }
        }
        
        while (exhaustion >= 8.0f) {
            exhaustion -= 8.0f;
            if (thirst > 0) {
                thirst--;
                if (quenched > thirst) {
                    quenched = thirst;
                }
            }
        }
        
        if (thirst <= 0) {
            damageTimer++;
            if (damageTimer >= 80) {
                player.hurt(player.damageSources().starve(), 1.0f);
                damageTimer = 0;
            }
        } else {
            damageTimer = 0;
        }
    }
    
    private void trackSprintDistance(float exhaustionMultiplier) {
        double currentX = player.getX();
        double currentY = player.getY();
        double currentZ = player.getZ();
        
        boolean isSprinting = player.isSprinting();
        
        if (isSprinting && wasSprinting) {
            double dx = currentX - lastSprintX;
            double dy = currentY - lastSprintY;
            double dz = currentZ - lastSprintZ;
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
            
            sprintDistance += distance;
            
            if (sprintDistance >= 60.0) {
                int sprintCount = (int) (sprintDistance / 60.0);
                sprintDistance -= sprintCount * 60.0;
                
                for (int i = 0; i < sprintCount; i++) {
                    addSprintExhaustion(exhaustionMultiplier);
                }
            }
        }
        
        lastSprintX = currentX;
        lastSprintY = currentY;
        lastSprintZ = currentZ;
        wasSprinting = isSprinting;
    }
    
    private void addSprintExhaustion(float exhaustionMultiplier) {
        exhaustion += 8.0f * exhaustionMultiplier;
        
        while (exhaustion >= 8.0f) {
            exhaustion -= 8.0f;
            if (thirst > 0) {
                thirst--;
                if (quenched > thirst) {
                    quenched = thirst;
                }
            }
        }
    }

    @Override
    public void copyFrom(IThirst other) {
        this.thirst = other.getThirst();
        this.quenched = other.getQuenched();
        this.exhaustion = other.getExhaustion();
        this.shouldTickThirst = other.getShouldTickThirst();
    }
    
    // NeoForge的Capability系统会自动调用这些方法进行序列化
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("thirst", thirst);
        tag.putInt("quenched", quenched);
        tag.putFloat("exhaustion", exhaustion);
        tag.putBoolean("shouldTickThirst", shouldTickThirst);
        tag.putDouble("sprintDistance", sprintDistance);
        return tag;
    }
    
    public void deserializeNBT(CompoundTag tag) {
        thirst = tag.getInt("thirst");
        quenched = tag.getInt("quenched");
        exhaustion = tag.getFloat("exhaustion");
        shouldTickThirst = tag.getBoolean("shouldTickThirst");
        sprintDistance = tag.getDouble("sprintDistance");
    }
}