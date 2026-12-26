package com.immersive_nature.ethereal;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/** A bee flies after the nearest player with a flower crown on the head, up to 10 blocks away, and hovers above him. */
public class FollowCrownGoal extends Goal {

    private static final TargetingConditions CROWNED = TargetingConditions.forNonCombat().range(10).ignoreLineOfSight()
            .selector(player -> player.getItemBySlot(EquipmentSlot.HEAD).is(Ethereal.FLOWER_CROWN.get()));
    private static final double CLOSE = 2.5;

    private final Bee bee;
    @Nullable
    private Player player;

    public FollowCrownGoal(Bee bee) {
        this.bee = bee;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        player = bee.level().getNearestPlayer(CROWNED, bee);
        return player != null;
    }

    @Override
    public void stop() {
        player = null;
        bee.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (player == null) return;
        bee.getLookControl().setLookAt(player, bee.getMaxHeadYRot() + 20, bee.getMaxHeadXRot());
        if (bee.distanceToSqr(player) < CLOSE * CLOSE) bee.getNavigation().stop();
        else bee.getNavigation().moveTo(player.getX(), player.getY() + 2, player.getZ(), 1);
    }
}
