package com.theabyss.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.squid.Squid;
import net.minecraft.world.level.Level;

public class AbyssDrifter extends Squid {
    public AbyssDrifter(EntityType<? extends AbyssDrifter> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 0.75D, 55));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 28.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
}
