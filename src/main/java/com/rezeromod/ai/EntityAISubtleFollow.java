package com.rezeromod.ai;

import com.rezeromod.entity.EntityRem;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

public class EntityAISubtleFollow extends EntityAIBase {
    private final EntityRem rem;
    private EntityPlayer owner;
    private int updateTimer;
    private double sideOffsetAngle = 125.0D;

    public EntityAISubtleFollow(EntityRem rem) {
        this.rem = rem;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        this.owner = this.rem.getOwnerPlayer();
        if (this.owner == null || this.owner.isSpectator()) return false;
        if (this.rem.isOniMode() || this.rem.getPatTimer() > 0 || this.rem.getKissTimer() > 0) return false;

        // Подходит, только если ты отошёл дальше 6.5 блоков (42.25 = 6.5^2)
        return this.rem.getDistanceSq(this.owner) > 42.25D;
    }

    @Override
    public boolean shouldContinueExecuting() {
        if (this.owner == null || !this.owner.isEntityAlive()) return false;
        if (this.rem.isOniMode() || this.rem.getPatTimer() > 0 || this.rem.getKissTimer() > 0) return false;

        // Останавливается в комфортных ~4 блоках сбоку, не липнет вплотную
        return this.rem.getDistanceSq(this.owner) > 16.0D;
    }

    @Override
    public void startExecuting() {
        this.updateTimer = 0;
        // Периодически меняет сторону (слева или справа позади игрока)
        this.sideOffsetAngle = this.rem.getRNG().nextBoolean() ? 125.0D : -125.0D;
    }

    @Override
    public void updateTask() {
        if (--this.updateTimer > 0) return;
        this.updateTimer = 10;

        double distSq = this.rem.getDistanceSq(this.owner);

        // Если убежал далеко (> 22 блоков) — незаметно телепортируется неподалёку
        if (distSq > 484.0D) {
            double angle = Math.toRadians(this.owner.rotationYaw + this.sideOffsetAngle);
            double tx = this.owner.posX + Math.cos(angle) * 4.0D;
            double tz = this.owner.posZ + Math.sin(angle) * 4.0D;
            this.rem.setLocationAndAngles(tx, this.owner.posY, tz, this.rem.rotationYaw, this.rem.rotationPitch);
            this.rem.getNavigator().clearPath();
            return;
        }

        // Идёт к точке чуть сбоку позади тебя, словно просто прогуливается рядом
        double angle = Math.toRadians(this.owner.rotationYaw + this.sideOffsetAngle);
        double targetX = this.owner.posX + Math.cos(angle) * 3.8D;
        double targetZ = this.owner.posZ + Math.sin(angle) * 3.8D;

        double speed = (distSq > 144.0D) ? 1.15D : 0.92D;
        this.rem.getNavigator().tryMoveToXYZ(targetX, this.owner.posY, targetZ, speed);
    }
}
