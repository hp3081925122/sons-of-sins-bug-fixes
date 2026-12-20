package com.hp.sonsofsinsbugfix.mixin;

import net.mcreator.sonsofsins.procedures.AcidBloodstreamOnEffectActiveTickProcedure;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.mcreator.sonsofsins.SonsOfSinsMod;
import net.minecraft.world.effect.MobEffectInstance;

/** 酸性血流只在服务端解毒，并避开活动效果表的遍历期。 */
@Mixin(value = AcidBloodstreamOnEffectActiveTickProcedure.class, remap = false)
public abstract class AcidBloodstreamFixMixin {

    @Inject(method = "execute(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private static void sonsofsinsbugfix$deferPoisonRemoval(Entity entity, CallbackInfo ci) {
        ci.cancel();
        if (!(entity instanceof LivingEntity living) || living.level().isClientSide()) {
            return;
        }
        MobEffectInstance poison = living.getEffect(MobEffects.POISON);
        if (poison != null) {
            // 只清除本次检测到的效果，保留同一刻移除后重新施加的中毒。
            SonsOfSinsMod.queueServerWork(1, () -> {
                if (living.isAlive() && living.getEffect(MobEffects.POISON) == poison) {
                    living.removeEffect(MobEffects.POISON);
                }
            });
        }
    }
}
