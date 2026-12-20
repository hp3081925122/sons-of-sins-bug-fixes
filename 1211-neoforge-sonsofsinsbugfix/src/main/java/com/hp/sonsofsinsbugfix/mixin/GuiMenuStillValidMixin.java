package com.hp.sonsofsinsbugfix.mixin;

import java.util.function.Supplier;
import net.mcreator.sonsofsins.network.SonsOfSinsModVariables;
import net.mcreator.sonsofsins.world.inventory.FlessCarcassGUIMenu;
import net.mcreator.sonsofsins.world.inventory.PuppetOfStrifeGUIMenu;
import net.mcreator.sonsofsins.world.inventory.UrnBlockGUIMenu;
import net.mcreator.sonsofsins.world.inventory.UrnGUIMenu;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修复 MCR-13 与 currentOpenItem 泄漏（NeoForge 1.21.1）。
 */
@Mixin({
        FlessCarcassGUIMenu.class,
        PuppetOfStrifeGUIMenu.class,
        UrnGUIMenu.class,
        UrnBlockGUIMenu.class
})
public abstract class GuiMenuStillValidMixin extends AbstractContainerMenu {
    @Shadow(remap = false)
    private boolean bound;

    @Shadow(remap = false)
    private BlockEntity boundBlockEntity;

    @Shadow(remap = false)
    private Entity boundEntity;

    @Shadow(remap = false)
    private Supplier<Boolean> boundItemMatcher;

    protected GuiMenuStillValidMixin(MenuType<?> type, int containerId) {
        super(type, containerId);
    }

    // 合并已有物品时也必须按待放入的来源栈判断，空槽仍走原来的第二次检查。
    @Redirect(method = "moveItemStackTo", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/inventory/Slot;mayPlace(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean sonsofsinsbugfix$checkIncomingStack(
            Slot slot, ItemStack existing, ItemStack incoming, int start, int end, boolean reverse) {
        return !existing.isEmpty() && slot.mayPlace(incoming);
    }

    // 手持容器按组件读出副本，部分取出时只标脏不会改变组件里的数量。
    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void sonsofsinsbugfix$writeBackRemainder(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        int firstPlayerSlot = this.slots.size() - 36;
        if (this.boundItemMatcher == null || index < 0 || index >= firstPlayerSlot) {
            return;
        }
        Slot slot = this.slots.get(index);
        ItemStack source = slot.getItem();
        if (source.isEmpty() || !slot.mayPickup(player) || !this.stillValid(player)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        ItemStack remaining = source.copy();
        if (!this.moveItemStackTo(remaining, firstPlayerSlot, this.slots.size(), true)) {
            cir.setReturnValue(ItemStack.EMPTY);
            return;
        }
        slot.onQuickCraft(remaining, source);
        slot.set(remaining.isEmpty() ? ItemStack.EMPTY : remaining);
        slot.onTake(player, remaining);
        cir.setReturnValue(source);
    }

    @Inject(method = "stillValid", at = @At("HEAD"), cancellable = true)
    private void sonsofsinsbugfix$safeStillValid(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (player == null || !player.isAlive() || player.isRemoved()) {
            cir.setReturnValue(false);
            return;
        }
        if (!this.bound) {
            cir.setReturnValue(false);
            return;
        }
        if (this.boundBlockEntity != null) {
            boolean valid = !this.boundBlockEntity.isRemoved()
                    && this.boundBlockEntity.getLevel() == player.level()
                    && player.distanceToSqr(
                            this.boundBlockEntity.getBlockPos().getX() + 0.5,
                            this.boundBlockEntity.getBlockPos().getY() + 0.5,
                            this.boundBlockEntity.getBlockPos().getZ() + 0.5) <= 64.0;
            cir.setReturnValue(valid);
            return;
        }
        if (this.boundEntity != null) {
            cir.setReturnValue(this.boundEntity.isAlive() && player.distanceToSqr(this.boundEntity) <= 64.0);
            return;
        }
        if (this.boundItemMatcher != null) {
            cir.setReturnValue(Boolean.TRUE.equals(this.boundItemMatcher.get()));
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player != null && !player.level().isClientSide()) {
            SonsOfSinsModVariables.PlayerVariables vars = player.getData(SonsOfSinsModVariables.PLAYER_VARIABLES);
            if (vars != null && !vars.currentOpenItem.isEmpty()) {
                vars.currentOpenItem = ItemStack.EMPTY;
                vars.syncPlayerVariables(player);
            }
        }
    }
}
