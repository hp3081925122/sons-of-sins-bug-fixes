package com.hp.sonsofsinsbugfix.mixin;

import net.mcreator.sonsofsins.fluid.types.BloodFluidType;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 1.21.1 专有专用服/混合端崩溃问题（MCR-03）：
 * BloodFluidType 标有 @EventBusSubscriber(bus = Bus.MOD) 却缺失 Dist.CLIENT 限定，
 * 在非客户端环境触发 RegisterClientExtensionsEvent 时立即取消，防止加载客户端渲染类（ClientLevel 等）崩溃。
 */
@Mixin(BloodFluidType.class)
public abstract class BloodFluidTypeMixin {
    @Inject(
            method = "registerFluidTypeExtensions(Lnet/neoforged/neoforge/client/extensions/common/RegisterClientExtensionsEvent;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void sonsofsinsbugfix$skipOnDedicatedServer(RegisterClientExtensionsEvent event, CallbackInfo ci) {
        if (!FMLEnvironment.dist.isClient()) {
            ci.cancel();
        }
    }
}
