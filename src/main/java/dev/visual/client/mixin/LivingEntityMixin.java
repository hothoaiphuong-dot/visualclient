package dev.visual.client.mixin;

import dev.visual.client.module.ModuleManager;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chi anh huong hieu ung vung tay (hinh anh) cua chinh nguoi choi, khong gui gi len server. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void visualclient$slowSwing(CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.SWING == null || !ModuleManager.SWING.enabled) return;
        Object self = this;
        if (!(self instanceof ClientPlayerEntity)) return;
        double f = ModuleManager.SWING.num("Slowdown");
        cir.setReturnValue(Math.max(1, (int) Math.round(cir.getReturnValue() * f)));
    }
}
