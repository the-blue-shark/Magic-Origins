package io.github.theblueshark.magic_origins.mixin;

import com.mojang.authlib.GameProfile;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.theblueshark.magic_origins.factories.power.MimicPower;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public class AbstractClientPlayerEntityMixin {

    @Inject(method = "getSkinTextures", at = @At("HEAD"), cancellable = true)
    private void overrideSkin(CallbackInfoReturnable<SkinTextures> cir) {

        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity)(Object)this;

        MimicPower power =
                PowerHolderComponent.getPowers(self, MimicPower.class)
                        .stream().findFirst().orElse(null);

        if (power == null) return;

        if (power.getEntityType() != EntityType.PLAYER) return;

        GameProfile profile = power.getGameProfile();
        if (profile == null) return;
        MinecraftClient client = MinecraftClient.getInstance();
        SkinTextures textures =
                client.getSkinProvider().getSkinTextures(profile);

        cir.setReturnValue(textures);
    }
}
