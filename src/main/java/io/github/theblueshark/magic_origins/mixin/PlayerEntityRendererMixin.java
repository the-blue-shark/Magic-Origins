package io.github.theblueshark.magic_origins.mixin;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.theblueshark.magic_origins.factories.power.MimicPower;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.OutlineVertexConsumerProvider;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.BlockRenderManager;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.render.entity.PlayerEntityRenderer;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.*;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.passive.CatEntity;
import net.minecraft.entity.passive.TameableEntity;
import net.minecraft.entity.passive.WanderingTraderEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerEntityRendererMixin {

    @Inject(method = "render(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V", at = @At("HEAD"), cancellable = true)
    private void renderMimic(AbstractClientPlayerEntity player, float yaw, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertices, int light, CallbackInfo ci) {

        MimicPower power = PowerHolderComponent.getPowers(player, MimicPower.class).stream().findFirst().orElse(null);
        if(power == null) return;
        if(power.getEntityType() == EntityType.PLAYER) return;
        MinecraftClient client = MinecraftClient.getInstance();
        if (power.getBlockState() != null) {
            BlockRenderManager manager = client.getBlockRenderManager();

            matrices.push();
            matrices.translate(-0.5, 0.0, -0.5);
            if (player.isSneaking()) {
                matrices.translate(0.0, 0.125, 0.0);
            }
            manager.renderBlockAsEntity(
                    power.getBlockState(),
                    matrices,
                    vertices,
                    light,
                    OverlayTexture.DEFAULT_UV
            );

            matrices.pop();
            ci.cancel();
            return;
        }

        Entity mimic = power.getRenderEntity(player.clientWorld);
        if (mimic != null) {
            if (mimic instanceof LivingEntity living) {
                mimic.setPos(player.getX(), player.getY(), player.getZ());
                living.bodyYaw = player.bodyYaw;
                living.headYaw = player.headYaw;

                living.setSneaking(player.isSneaking());
                living.setSprinting(player.isSprinting());
                living.setVelocity(player.getVelocity());

                living.prevBodyYaw = player.prevBodyYaw;
                living.prevHeadYaw = player.prevHeadYaw;
                living.speed = player.speed;

                living.hurtTime = player.hurtTime;
                living.deathTime = player.deathTime;
                living.age = player.age;

                double dx = player.getX() - player.prevX;
                double dz = player.getZ() - player.prevZ;


                float speed = (float)Math.sqrt(dx * dx + dz * dz);

                living.limbAnimator.updateLimbs(speed, 1.0f);

            }
            matrices.push();
            if (player.isSneaking()) {
                matrices.translate(0.0, 0.125, 0.0);
            }
            client.getEntityRenderDispatcher().render(
                    mimic,
                    0,
                    0,
                    0,
                    yaw,
                    tickDelta,
                    matrices,
                    vertices,
                    light
            );
            matrices.pop();
            ci.cancel();
        }

    }
}