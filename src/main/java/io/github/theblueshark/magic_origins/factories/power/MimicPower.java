package io.github.theblueshark.magic_origins.factories.power;

import com.mojang.authlib.GameProfile;
import io.github.apace100.apoli.component.PowerHolderComponent;
import io.github.apace100.apoli.power.Power;
import io.github.apace100.apoli.power.PowerType;
import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.calio.data.SerializableData;
import io.github.apace100.calio.data.SerializableDataTypes;
import io.github.theblueshark.magic_origins.MagicOriginsMod;
import io.github.theblueshark.magic_origins.utils.MimicScale;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SkullBlock;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.AbstractHorseEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.PlayerHeadItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Objects;

public class MimicPower extends Power {

    public enum MimicModeType {
        SIMPLE_BLOCK,
        SIMPLE_ENTITY,
        INVENTORY,
        INTERACT
    }

    private final MimicModeType mode;

    private BlockState blockState;
    private EntityType<?> entityType;
    private NbtCompound entityTag;
    private Entity renderEntity;
    private boolean entityDirty = true;
    private GameProfile playerProfile;

    private boolean awaitingInteraction = false;

    public MimicPower(PowerType<?> type, LivingEntity entity, MimicModeType mode) {
        super(type, entity);
        this.mode = mode;
        setTicking(true);
    }

    public BlockState getBlockState() {
        return blockState;
    }

    public GameProfile getGameProfile() {
        return playerProfile;
    }

    public NbtCompound getEntityTag() {
        return entityTag;
    }

    public EntityType<? extends Entity> getEntityType() {
        return entityType;
    }

    public Entity getRenderEntity(World world) {
        if (entityType == null) return null;
        if (renderEntity == null || entityDirty) {
            renderEntity = entityType.create(world);
            if (renderEntity != null && entityTag != null) {
                renderEntity.readNbt(entityTag.copy());
            }
            entityDirty = false;
        }
        return renderEntity;
    }

    public void setBlock(BlockState state) {
        if (Objects.equals(this.blockState, state)) {
            return;
        }
        this.blockState = state;
        this.entityTag = null;
        this.entityType = null;
        sync();
    }
    public void setGameProfile(GameProfile profile) {
        if (Objects.equals(this.playerProfile, profile)) {
            return;
        }
        this.blockState = null;
        this.entityTag = null;
        this.entityType = EntityType.PLAYER;
        sync();
    }

    public void setEntity(EntityType<?> type, NbtCompound tag) {
        if (Objects.equals(this.entityType, type)&&Objects.equals(this.entityTag, tag)) {
            return;
        }
        this.entityType = type;
        this.entityTag = tag == null ? null : tag.copy();
        this.blockState = null;
        this.entityDirty = true;
        sync();
    }

    public void clearBlock() {
        if(this.blockState == null) return;
        this.blockState = null;
        sync();
    }

    public void clearEntity() {
        if(this.entityType == null) return;
        this.entityType = null;
        this.entityTag = null;
        sync();
    }

    @Override
    public void tick() {
        if (!(entity instanceof PlayerEntity player)) return;

        if(this.isActive()) {
            switch (mode) {
                case SIMPLE_BLOCK -> {
                    if (blockState == null) return;
                    MimicScale.updateScale(player, blockState);
                }
                case SIMPLE_ENTITY -> {
                    if(entityType==null) return;
                    MimicScale.updateScale(player, this.getRenderEntity(player.getWorld()));
                }
                case INVENTORY -> {
                    ItemStack stack = player.getMainHandStack();
                    if (stack.getItem() instanceof SpawnEggItem spawnEgg) {
                        EntityType<?> type = spawnEgg.getEntityType(stack.getNbt());
                        NbtCompound entityTag = null;
                        NbtCompound stackNbt = stack.getNbt();
                        if (stackNbt != null && stackNbt.contains("EntityTag", NbtElement.COMPOUND_TYPE)) {
                            entityTag = stackNbt.getCompound("EntityTag").copy();
                        }
                        this.setEntity(type, entityTag);
                        MimicScale.updateScale(player, this.getRenderEntity(player.getWorld()));
                        break;
                    }
                    if (stack.getItem() instanceof BlockItem blockItem && !blockItem.getBlock().getDefaultState().hasBlockEntity()) {
                        BlockState state = blockItem.getBlock().getDefaultState();

                        if (this.blockState == null || !this.blockState.equals(state)) {
                            this.setBlock(state);
                        }
                        MimicScale.updateScale(player, state);
                        break;
                    }
                    this.clearBlock();
                    this.clearEntity();
                    MimicScale.resetScale(player);
                }
                case INTERACT -> {
                /*
                TODO:
                - keybind things
                - get Entity/Block & copy nbt etc
                - screen title for things
                */
                    if (!awaitingInteraction) {
                        MimicScale.resetScale(player);
                    }
                }
            }
        } else {MimicScale.resetScale(player);}
    }

    @Override
    public void onLost(){
        if(entity instanceof PlayerEntity player){
            MimicScale.resetScale(player);
        }
    }

    @Override
    public NbtElement toTag(boolean sync) {
        NbtCompound tag = new NbtCompound();
        if (blockState != null) {
            tag.put("BlockState", NbtHelper.fromBlockState(blockState));
        }
        if (entityType != null) {
            tag.putString("EntityType", EntityType.getId(entityType).toString());
        }
        if (entityTag != null) {
            tag.put("EntityTag", entityTag.copy());
        }
        return tag;
    }

    @Override
    public void fromTag(NbtElement element) {
        if (!(element instanceof NbtCompound tag)) {
            return;
        }
        if (tag.contains("BlockState")) {
            blockState = NbtHelper.toBlockState(
                    Registries.BLOCK.getReadOnlyWrapper(),
                    tag.getCompound("BlockState")
            );
        } else {
            blockState = null;
        }
        if (tag.contains("EntityType")) {
            entityType = Registries.ENTITY_TYPE.get(
                    new Identifier(tag.getString("EntityType"))
            );
        } else {
            entityType = null;
        }

        if (tag.contains("EntityTag")) {
            entityTag = tag.getCompound("EntityTag").copy();
        } else {
            entityTag = null;
        }
        entityDirty = true;
    }

    private void sync() {
        if (entity instanceof ServerPlayerEntity serverPlayer) {
            PowerHolderComponent.syncPower(serverPlayer, this.getType());
        }
    }

    public static PowerFactory<?> createFactory() {
        return new PowerFactory<>(
                new Identifier(MagicOriginsMod.MODID, "mimic"),
                new SerializableData()
                        .add("mode", SerializableDataTypes.STRING)
                        .add("block", SerializableDataTypes.BLOCK_STATE, null)
                        .add("entity_type", SerializableDataTypes.ENTITY_TYPE, null)
                        .add("nbt", SerializableDataTypes.NBT, null),
                data -> (type, entity) -> {
                    MimicModeType mode = switch (data.getString("mode")) {

                        case "simple_block" -> MimicModeType.SIMPLE_BLOCK;
                        case "simple_entity" -> MimicModeType.SIMPLE_ENTITY;
                        case "inventory" -> MimicModeType.INVENTORY;
                        case "interact" -> MimicModeType.INTERACT;

                        default -> throw new IllegalArgumentException(
                                "Unknown mimic mode: " + data.getString("mode"));
                    };

                    MimicPower power = new MimicPower(type, entity, mode);
                    if (data.isPresent("block")) {
                        power.setBlock(data.get("block"));
                    }
                    if (data.isPresent("entity_type")) {
                        EntityType entity2 = data.get("entity_type");
                        if(entity2 == EntityType.ENDER_DRAGON) {
                            entity2 = null;
                        }
                        power.setEntity(
                                entity2,
                                data.get("nbt")
                        );
                    }
                    return power;
                }
        ).allowCondition();
    }
}