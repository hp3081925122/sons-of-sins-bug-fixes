package com.hp.sonsofsinsbugfix.mixin;

import net.mcreator.sonsofsins.item.RemnantItem;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 修复 1.21.1 同型专用服/混合端崩溃隐患（MCR-03）：
 * RemnantItem 因同时订阅双端 RegisterEvent 而未在类上标注 Dist.CLIENT，导致其 registerItemExtensions
 * 同样在无端侧限定的情况下订阅了 RegisterClientExtensionsEvent；非客户端环境立即取消以防加载客户端模型类崩溃。
 */
@Mixin(RemnantItem.class)
public abstract class RemnantItemClientExtensionsMixin {
    @Inject(
            method = "registerItemExtensions(Lnet/neoforged/neoforge/client/extensions/common/RegisterClientExtensionsEvent;)V",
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
