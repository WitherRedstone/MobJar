package com.chinaex123.mob_jar.blockentity;

import com.chinaex123.mob_jar.common.behavior.MobJarBehaviors;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.data.mob_data.MobData;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJBlockEntities;
import com.chinaex123.mob_jar.init.MJDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MobJarBlockEntity extends BlockEntity {

    private static final String STORED_MOB_KEY = "stored_mob";
    private static final String DISPLAY_YAW_KEY = "display_yaw";
    private static final String BEHAVIOR_ITEMS_KEY = "behavior_items";
    private static final String LEGACY_WORKSTATION_KEY = "workstation";
    private static final String LEGACY_ALLAY_FILTER_KEY = "allay_filter";
    private static final String FLUID_KEY = "fluid";

    public static final int FLUID_CAPACITY = 1000;

    private StoredMob storedMob = StoredMob.EMPTY;
    private final Map<String, ItemStack> behaviorItems = new LinkedHashMap<>();
    private final FluidTank fluidTank = new FluidTank(FLUID_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            MobJarBlockEntity.this.onFluidChanged();
        }
    };
    private float displayYaw;

    private Entity clientEntity;
    private StoredMob clientMob = StoredMob.EMPTY;

    public MobJarBlockEntity(BlockPos pos, BlockState state) {
        super(MJBlockEntities.MOB_JAR.get(), pos, state);
        MobJarBehaviors.init();
    }

    public StoredMob getStoredMob() {
        return storedMob;
    }

    public IFluidHandler getFluidHandler() {
        return this.fluidTank;
    }

    public FluidStack getFluid() {
        return this.fluidTank.getFluid();
    }

    public void setFluid(FluidStack fluid) {
        FluidStack value = fluid == null ? FluidStack.EMPTY : fluid.copy();
        if (value.getAmount() > FLUID_CAPACITY) {
            value.setAmount(FLUID_CAPACITY);
        }
        this.fluidTank.setFluid(value);
        this.onFluidChanged();
    }

    public void fillWater(int amount) {
        if (amount > 0) {
            this.fluidTank.fill(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    public void drainWater(int amount) {
        if (amount > 0) {
            this.fluidTank.drain(new FluidStack(Fluids.WATER, amount), IFluidHandler.FluidAction.EXECUTE);
        }
    }

    private void onFluidChanged() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(),
                    Block.UPDATE_CLIENTS);
        }
    }

    public ItemStack getBehaviorItem(String key) {
        ItemStack stack = this.behaviorItems.get(key);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    public void setBehaviorItem(String key, ItemStack stack) {
        if (key == null || key.isBlank()) {
            return;
        }

        ItemStack value = stack == null || stack.isEmpty()
                ? ItemStack.EMPTY
                : stack.copyWithCount(1);
        if (value.isEmpty()) {
            this.behaviorItems.remove(key);
        } else {
            this.behaviorItems.put(key, value);
        }
        this.setChanged();

        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(),
                    Block.UPDATE_CLIENTS);
        }
    }

    public float getDisplayYaw() {
        return displayYaw;
    }

    public static float snapDisplayYaw(float yaw) {
        return Math.round(yaw / 90.0F) * 90.0F;
    }

    public void setDisplayYaw(float yaw) {
        this.displayYaw = yaw;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(),
                    Block.UPDATE_CLIENTS);
        }
    }

    public void setStoredMob(StoredMob mob) {
        this.storedMob = mob == null ? StoredMob.EMPTY : mob;
        this.clientEntity = null;
        this.clientMob = StoredMob.EMPTY;
        this.setChanged();

        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(),
                    Block.UPDATE_CLIENTS);
            this.level.updateNeighbourForOutputSignal(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    public Entity getClientEntity() {
        if (this.level == null || !this.level.isClientSide || this.storedMob.isEmpty()) {
            return null;
        }

        MobJarContext context = new MobJarContext(this.level, this.worldPosition, this, this.storedMob);
        if (this.clientEntity != null && this.clientMob == this.storedMob) {
            MobJarBehaviors.get(this.storedMob).applyDisplayState(context, this.clientEntity);
            return this.clientEntity;
        }

        this.clientEntity = MobData.createDisplayEntity(this.storedMob, this.level);
        this.clientMob = this.storedMob;
        if (this.clientEntity != null) {
            MobData.prepareDisplayEntity(this.clientEntity);
            MobJarBehaviors.get(this.storedMob).applyDisplayState(context, this.clientEntity);
        }
        return this.clientEntity;
    }

    public ItemStack getDisplayItem() {
        if (this.level == null || this.storedMob.isEmpty()) {
            return ItemStack.EMPTY;
        }
        MobJarContext context = new MobJarContext(this.level, this.worldPosition, this, this.storedMob);
        return MobJarBehaviors.get(this.storedMob).getDisplayItem(context);
    }

    public List<ItemStack> getOrbitItems() {
        if (this.level == null || this.storedMob.isEmpty()) {
            return List.of();
        }
        MobJarContext context = new MobJarContext(this.level, this.worldPosition, this, this.storedMob);
        return MobJarBehaviors.get(this.storedMob).getOrbitItems(context);
    }

    public List<Component> getBehaviorJadeLines() {
        if (this.level == null || this.storedMob.isEmpty()) {
            return List.of();
        }
        MobJarContext context = new MobJarContext(this.level, this.worldPosition, this, this.storedMob);
        return MobJarBehaviors.get(this.storedMob).getJadeLines(context);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MobJarBlockEntity jar) {
        if (level.isClientSide || jar.storedMob.isEmpty()) {
            return;
        }

        StoredMob mob = MobData.migrateLegacyTimers(jar.storedMob, level.getGameTime());
        if (mob != jar.storedMob) {
            jar.setStoredMob(mob);
        }

        if (level.getGameTime() % 20L == 0L) {
            StoredMob timed = MobData.tickTimers(mob, 20L);
            if (!timed.equals(mob)) {
                if (timed.isEmpty()) {
                    MobJarContext escapeContext = new MobJarContext(level, pos, jar, mob);
                    MobJarBehaviors.get(mob).onEscape(escapeContext);
                    jar.setStoredMob(StoredMob.EMPTY);
                    return;
                }
                jar.setStoredMob(timed);
                mob = timed;
            }
        }

        MobJarContext context = new MobJarContext(level, pos, jar, mob);
        MobJarBehaviors.get(mob).serverTick(context);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putFloat(DISPLAY_YAW_KEY, this.displayYaw);
        if (!this.storedMob.isEmpty()) {
            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
            StoredMob.CODEC.encodeStart(ops, this.storedMob).result()
                    .ifPresent(encoded -> {
                        if (encoded instanceof CompoundTag compound) {
                            tag.put(STORED_MOB_KEY, compound);
                        }
                    });
        }
        if (!this.behaviorItems.isEmpty()) {
            RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
            CompoundTag items = new CompoundTag();
            for (Map.Entry<String, ItemStack> entry : this.behaviorItems.entrySet()) {
                ItemStack stack = entry.getValue();
                if (stack.isEmpty()) {
                    continue;
                }
                ItemStack.CODEC.encodeStart(ops, stack).result()
                        .ifPresent(encoded -> {
                            if (encoded instanceof CompoundTag compound) {
                                items.put(entry.getKey(), compound);
                            }
                        });
            }
            if (!items.isEmpty()) {
                tag.put(BEHAVIOR_ITEMS_KEY, items);
            }
        }
        CompoundTag fluidTag = new CompoundTag();
        this.fluidTank.writeToNBT(registries, fluidTag);
        if (!fluidTag.isEmpty()) {
            tag.put(FLUID_KEY, fluidTag);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedMob = StoredMob.EMPTY;
        this.behaviorItems.clear();
        this.fluidTank.setFluid(FluidStack.EMPTY);
        this.displayYaw = tag.getFloat(DISPLAY_YAW_KEY);

        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        if (tag.contains(STORED_MOB_KEY, CompoundTag.TAG_COMPOUND)) {
            StoredMob.CODEC.parse(ops, tag.getCompound(STORED_MOB_KEY)).result()
                    .ifPresent(mob -> this.storedMob = mob);
        }
        if (tag.contains(FLUID_KEY, CompoundTag.TAG_COMPOUND)) {
            this.fluidTank.readFromNBT(registries, tag.getCompound(FLUID_KEY));
        }
        this.loadBehaviorItems(tag, ops);
        this.clientEntity = null;
        this.clientMob = StoredMob.EMPTY;
    }

    private void loadBehaviorItems(CompoundTag tag, RegistryOps<Tag> ops) {
        if (tag.contains(BEHAVIOR_ITEMS_KEY, CompoundTag.TAG_COMPOUND)) {
            CompoundTag items = tag.getCompound(BEHAVIOR_ITEMS_KEY);
            for (String key : items.getAllKeys()) {
                if (!items.contains(key, CompoundTag.TAG_COMPOUND)) {
                    continue;
                }
                ItemStack.CODEC.parse(ops, items.getCompound(key)).result()
                        .ifPresent(stack -> this.behaviorItems.put(key, stack.copyWithCount(1)));
            }
        }

        this.loadLegacyBehaviorItem(tag, LEGACY_WORKSTATION_KEY, "workstation", ops);
        this.loadLegacyBehaviorItem(tag, LEGACY_ALLAY_FILTER_KEY, "allay_filter", ops);
    }

    private void loadLegacyBehaviorItem(CompoundTag tag, String legacyKey, String key,
            RegistryOps<net.minecraft.nbt.Tag> ops) {
        if (this.behaviorItems.containsKey(key)
                || !tag.contains(legacyKey, CompoundTag.TAG_COMPOUND)) {
            return;
        }
        ItemStack.CODEC.parse(ops, tag.getCompound(legacyKey)).result()
                .ifPresent(stack -> this.behaviorItems.put(key, stack.copyWithCount(1)));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void saveToItem(ItemStack stack, HolderLookup.Provider registries) {
        if (!this.storedMob.isEmpty()) {
            stack.set(MJDataComponents.STORED_MOB.get(), this.storedMob);
        }
        if (!this.fluidTank.isEmpty()) {
            stack.set(MJDataComponents.FLUID.get(), SimpleFluidContent.copyOf(this.fluidTank.getFluid()));
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        this.clientEntity = null;
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        this.clientEntity = null;
    }
}
