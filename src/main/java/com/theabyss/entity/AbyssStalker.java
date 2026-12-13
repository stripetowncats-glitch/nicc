package com.theabyss.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** A large trench creature that watches divers but never attacks. */
public class AbyssStalker extends Guardian {
    public AbyssStalker(EntityType<? extends AbyssStalker> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new RandomSwimmingGoal(this, 0.55D, 75));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 44.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
    }
}
