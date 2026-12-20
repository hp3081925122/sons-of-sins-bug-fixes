package com.hp.sonsofsinsbugfix.mixin;

import net.mcreator.sonsofsins.procedures.BludTradeOnEntityTickUpdateProcedure;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 五种交易生成失败后跳过对空实体的写入，保留交易计时和清理逻辑。 */
@Mixin(value = BludTradeOnEntityTickUpdateProcedure.class, remap = false)
public abstract class BludTradeSpawnMixin {
    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private static void sonsofsinsbugfix$guardMovement(Entity target, Vec3 movement) {
        if (target != null) {
            target.setDeltaMovement(movement);
        }
    }

    @Redirect(method = "execute", at = @At(value = "INVOKE", remap = true,
            target = "Lnet/minecraft/world/entity/Entity;setCustomName(Lnet/minecraft/network/chat/Component;)V"))
    private static void sonsofsinsbugfix$guardName(Entity target, Component name) {
        if (target != null) {
            target.setCustomName(name);
        }
    }
}
