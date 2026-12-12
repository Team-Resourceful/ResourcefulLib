package com.teamresourceful.resourcefullib.mixins.fabric;

import com.teamresourceful.resourcefullib.fabric.FabricServerProxy;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.dedicated.DedicatedServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DedicatedServer.class)
public abstract class DedicatedServerMixin {

    @Inject(method = "initServer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/server/players/UserNameToIdResolver;resolveOfflineUsers(Z)V",
                    shift = At.Shift.AFTER
            )
    )
    private void onServerStarting(CallbackInfoReturnable<Boolean> cir) {
        FabricServerProxy.server = (MinecraftServer) (Object) this;
    }
}
