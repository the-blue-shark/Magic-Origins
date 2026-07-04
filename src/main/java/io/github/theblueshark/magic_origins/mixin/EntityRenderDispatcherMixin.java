package io.github.theblueshark.magic_origins.mixin;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.theblueshark.magic_origins.factories.power.MimicPower;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderDispatcher.class)
public class EntityRenderDispatcherMixin {
    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private static void mimicShadow(MatrixStack matrices, VertexConsumerProvider vertices, Entity entity, float opacity, float tickDelta, WorldView world, float radius, CallbackInfo ci) {
        if (entity instanceof PlayerEntity player) {
            MimicPower power = PowerHolderComponent.getPowers(player, MimicPower.class).stream().findFirst().orElse(null);
            if(power == null) return;
            if (power.getBlockState() != null) {
                ci.cancel();
            }
        }
    }
}

