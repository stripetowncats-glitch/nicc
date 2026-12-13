package com.theabyss.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.level.Level;

public class AbyssLantern extends GlowSquid {
    public AbyssLantern(EntityType<? extends AbyssLantern> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 0.65D, 65));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 36.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
}
