package com.hp.sonsofsinsbugfix.mixin;

import net.mcreator.sonsofsins.item.UrnItem;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.mcreator.sonsofsins.block.UrnBlockBlock;
import net.mcreator.sonsofsins.block.entity.UrnBlockBlockEntity;
import net.mcreator.sonsofsins.init.SonsOfSinsModBlocks;
import net.mcreator.sonsofsins.init.SonsOfSinsModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

/** 只在服务端成功放置并写入九格内容后消耗骨灰坛。 */
@Mixin(UrnItem.class)
public abstract class UrnItemMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void sonsofsinsbugfix$placeUrn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (context == null || context.getPlayer() == null) {
            cir.setReturnValue(InteractionResult.PASS);
            return;
        }
        Player player = context.getPlayer();
        if (!player.isShiftKeyDown()) {
            return;
        }
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        BlockPos clicked = context.getClickedPos();
        BlockPos pos = level.getBlockState(clicked).is(BlockTags.REPLACEABLE)
                ? clicked : clicked.relative(context.getClickedFace());
        if (!stack.is(SonsOfSinsModItems.URN.get()) || !level.isInWorldBounds(pos)
                || !level.getWorldBorder().isWithinBounds(pos) || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, context.getClickedFace(), stack)
                || (!level.isEmptyBlock(pos) && !level.getBlockState(pos).is(BlockTags.REPLACEABLE))
                || level.getBlockEntity(pos) != null) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        if (level.isClientSide()) {
            cir.setReturnValue(InteractionResult.SUCCESS);
            return;
        }
        IItemHandler inventory = stack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        if (inventory == null || inventory.getSlots() != 9) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        ItemStack[] contents = new ItemStack[9];
        boolean hasAshes = false;
        for (int i = 0; i < contents.length; i++) {
            contents[i] = inventory.getStackInSlot(i).copy();
            hasAshes |= contents[i].is(SonsOfSinsModItems.ETHER_ASHES.get());
        }
        BlockState state = SonsOfSinsModBlocks.URN_BLOCK.get().defaultBlockState()
                .setValue(UrnBlockBlock.BLOCKSTATE, hasAshes ? 1 : 0);
        if (!level.setBlock(pos, state, 3)
                || !(level.getBlockEntity(pos) instanceof UrnBlockBlockEntity urn) || urn.isRemoved()) {
            cir.setReturnValue(InteractionResult.FAIL);
            return;
        }
        for (int i = 0; i < contents.length; i++) {
            if (!contents[i].isEmpty()) {
                urn.setItem(i, contents[i]);
            }
        }
        level.playSound(null, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        player.swing(context.getHand(), true);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        cir.setReturnValue(InteractionResult.SUCCESS);
    }
}
