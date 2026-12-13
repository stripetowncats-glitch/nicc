package com.theabyss.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The Leviathan is a distant observer until a diver reaches the deepest layer
 * and comes within striking distance. It will not hunt players above Y -240.
 */
public class AbyssLeviathan extends ElderGuardian {
    public AbyssLeviathan(EntityType<? extends AbyssLeviathan> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 0.85D, true));
        this.goalSelector.addGoal(2, new RandomSwimmingGoal(this, 0.42D, 100));
        this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 64.0F));
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide() || this.tickCount % 5 != 0) {
            return;
        }

        Player nearby = this.level().getNearestPlayer(this, 13.0D);
        if (nearby != null && nearby.isAlive() && nearby.getY() <= -240.0D) {
            this.setTarget(nearby);
        } else {
            this.setTarget(null);
            Player watcher = this.level().getNearestPlayer(this, 64.0D);
            if (watcher != null) {
                this.getLookControl().setLookAt(watcher, 12.0F, 12.0F);
            }
        }
    }
}
