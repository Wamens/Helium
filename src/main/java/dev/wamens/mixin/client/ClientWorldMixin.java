package dev.wamens.mixin.client;

import dev.wamens.client.HeliumEngineOptimizer;
import dev.wamens.client.HeliumRuntimeOptimizer;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Set;

@Mixin(ClientWorld.class)
public abstract class ClientWorldMixin {
    @Shadow @Final private static Set<Item> BLOCK_MARKER_ITEMS;
    @Shadow private MinecraftClient client;
    @Shadow public abstract void randomBlockDisplayTick(int xCenter, int yCenter, int zCenter, int radius, net.minecraft.util.math.random.Random random, Block block, BlockPos.Mutable pos);

    @Inject(method = "doRandomBlockDisplayTicks", at = @At("HEAD"), cancellable = true)
    private void helium$skipRandomDisplayTicks(int centerX, int centerY, int centerZ, CallbackInfo ci) {
        if (HeliumRuntimeOptimizer.shouldSkipRandomDisplayTicks()) {
            ci.cancel();
            return;
        }

        if (!HeliumRuntimeOptimizer.shouldOptimizeRandomDisplayTicks()) {
            return;
        }

        net.minecraft.util.math.random.Random random = net.minecraft.util.math.random.Random.create();
        Block markerBlock = this.helium$getBlockMarkerBlock();
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int nearIterations = HeliumRuntimeOptimizer.getNearRandomDisplayTickIterations();
        int wideIterations = HeliumRuntimeOptimizer.getWideRandomDisplayTickIterations();

        for (int index = 0; index < nearIterations; index++) {
            this.randomBlockDisplayTick(centerX, centerY, centerZ, 16, random, markerBlock, mutable);

            if (index < wideIterations) {
                this.randomBlockDisplayTick(centerX, centerY, centerZ, 32, random, markerBlock, mutable);
            }
        }

        ci.cancel();
    }

    @Inject(method = "tickEntity", at = @At("HEAD"), cancellable = true)
    private void helium$budgetClientEntityTicks(Entity entity, CallbackInfo ci) {
        if (HeliumEngineOptimizer.shouldSkipClientEntityTick(entity)) {
            ci.cancel();
        }
    }

    @Inject(method = "getCrammedEntities", at = @At("HEAD"), cancellable = true)
    private void helium$budgetCollisionQueries(Entity entity, Box box, CallbackInfoReturnable<java.util.List<Entity>> cir) {
        if (HeliumEngineOptimizer.shouldSkipCrammingQuery(entity, box)) {
            cir.setReturnValue(Collections.emptyList());
        }
    }

    private Block helium$getBlockMarkerBlock() {
        if (this.client == null || this.client.player == null || this.client.interactionManager == null) {
            return null;
        }

        if (this.client.interactionManager.getCurrentGameMode() != GameMode.CREATIVE) {
            return null;
        }

        Item item = this.client.player.getMainHandStack().getItem();

        if (!BLOCK_MARKER_ITEMS.contains(item) || !(item instanceof BlockItem blockItem)) {
            return null;
        }

        return blockItem.getBlock();
    }
}
