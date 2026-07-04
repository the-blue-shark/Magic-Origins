package io.github.theblueshark.magic_origins.utils;

import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.theblueshark.magic_origins.factories.power.MimicPower;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import virtuoel.pehkui.api.ScaleTypes;

public class MimicScale{

    public static void updateScale(PlayerEntity player, BlockState state) {
        if (state == null) return;
        VoxelShape shape = state.getOutlineShape(player.getWorld(),player.getBlockPos());
        Box box = shape.getBoundingBox();
        float width = (float) (box.maxX - box.minX);
        float height = (float) (box.maxY - box.minY);
        updateScale(player,width, height, height*(1.62F/1.8F));
    }
    public static void updateScale(PlayerEntity player, Entity entity) {
        if (entity == null) return;
        float eyeHeight = entity.getEyeHeight(entity.getPose());
        float width = entity.getWidth();
        float height = entity.getHeight();
        updateScale(player,width, height, eyeHeight);
    }

    public static void resetScale(PlayerEntity player) {

        ScaleTypes.HITBOX_WIDTH.getScaleData(player)
                        .resetScale();
        ScaleTypes.HITBOX_HEIGHT.getScaleData(player)
                .resetScale();
        ScaleTypes.EYE_HEIGHT.getScaleData(player)
                .resetScale();
    }
    private static void updateScale(PlayerEntity player, float width, float height, float eyeHeight){
        float baseHeight = 1.8F;
        float baseWidth = 0.6F;
        float baseEyeHeight = 1.62F;
        if (player.isSneaking()) {
            baseHeight = baseHeight-0.3F;
            baseEyeHeight = baseEyeHeight-0.35F;
        }

        ScaleTypes.HITBOX_WIDTH.getScaleData(player)
                .setTargetScale(width / baseWidth);

        ScaleTypes.HITBOX_HEIGHT.getScaleData(player)
                .setTargetScale(height / baseHeight);
        ScaleTypes.EYE_HEIGHT.getScaleData(player)
                .setTargetScale(eyeHeight / baseEyeHeight);
    }
}
