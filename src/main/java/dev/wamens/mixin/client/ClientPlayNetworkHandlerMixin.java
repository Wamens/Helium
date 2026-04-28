package dev.wamens.mixin.client;

import dev.wamens.client.HeliumClientMetrics;
import dev.wamens.client.HeliumChunkOptimizer;
import dev.wamens.client.HeliumEngineOptimizer;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.network.packet.s2c.play.LightUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.UpdateTickRateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayNetworkHandler.class)
public abstract class ClientPlayNetworkHandlerMixin {
    @Inject(method = "onUpdateTickRate", at = @At("TAIL"))
    private void helium$captureServerTickRate(UpdateTickRateS2CPacket packet, CallbackInfo ci) {
        HeliumClientMetrics.updateTickRate(packet.tickRate());
    }

    @Inject(method = "onWorldTimeUpdate", at = @At("TAIL"))
    private void helium$estimateRemoteTiming(WorldTimeUpdateS2CPacket packet, CallbackInfo ci) {
        HeliumClientMetrics.updateWorldTimePacket();
    }

    @Inject(method = "onLightUpdate", at = @At("HEAD"))
    private void helium$recordLightUpdateBurst(LightUpdateS2CPacket packet, CallbackInfo ci) {
        HeliumChunkOptimizer.recordLightUpdateBurst();
    }

    @Inject(method = "onWorldEvent", at = @At("HEAD"), cancellable = true)
    private void helium$budgetDistantWorldEvents(WorldEventS2CPacket packet, CallbackInfo ci) {
        if (HeliumEngineOptimizer.shouldSkipWorldEvent(packet.getPos(), packet.isGlobal())) {
            ci.cancel();
        }
    }

    @Inject(method = "onBlockEvent", at = @At("HEAD"), cancellable = true)
    private void helium$budgetDistantBlockEvents(BlockEventS2CPacket packet, CallbackInfo ci) {
        if (HeliumEngineOptimizer.shouldSkipWorldEvent(packet.getPos(), false)) {
            ci.cancel();
        }
    }
}
