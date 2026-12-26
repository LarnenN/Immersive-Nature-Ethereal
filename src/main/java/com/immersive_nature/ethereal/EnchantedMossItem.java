package com.immersive_nature.ethereal;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ToolAction;

/** The enchanted golden moss clump: covers a block with moss like an ordinary clump, but is not used up by it. */
public class EnchantedMossItem extends Item {

    /** Immersive Nature answers it with the mossy form of the block (if its config moss_shearing allows it). */
    private static final ToolAction GROW_MOSS = ToolAction.get(Ethereal.MAIN_MOD + ":grow_moss");

    public EnchantedMossItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        BlockState mossy = state.getToolModifiedState(context, GROW_MOSS, false);
        if (mossy == null || mossy == state) return super.useOn(context);
        Player player = context.getPlayer();
        level.playSound(player, pos, SoundEvents.MOSS_PLACE, SoundSource.BLOCKS, 1, 1);
        if (player instanceof ServerPlayer serverPlayer) {
            player.awardStat(Stats.ITEM_USED.get(this));
            level.setBlockAndUpdate(pos, mossy);
            CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(serverPlayer, pos, context.getItemInHand());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
