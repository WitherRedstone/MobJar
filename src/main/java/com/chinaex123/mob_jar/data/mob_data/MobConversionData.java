package com.chinaex123.mob_jar.data.mob_data;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class MobConversionData {

    public static final String KEY = "MobJarConversion";
    private static final String INPUTS = "Inputs";
    private static final String PROGRESS = "Progress";

    private MobConversionData() {
    }

    public static List<ItemStack> inputs(StoredMob mob, HolderLookup.Provider registries) {
        if (mob == null || mob.isEmpty() || !mob.entityData().contains(KEY, Tag.TAG_COMPOUND)) {
            return List.of();
        }
        CompoundTag root = mob.entityData().getCompound(KEY);
        if (!root.contains(INPUTS, Tag.TAG_LIST)) {
            return List.of();
        }

        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        List<ItemStack> result = new ArrayList<>();
        ListTag list = root.getList(INPUTS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack.CODEC.parse(ops, list.getCompound(i)).result()
                    .filter(stack -> !stack.isEmpty())
                    .ifPresent(result::add);
        }
        return List.copyOf(result);
    }

    public static int progress(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return 0;
        }
        CompoundTag root = mob.entityData().getCompound(KEY);
        return Math.max(0, root.getInt(PROGRESS));
    }

    public static StoredMob withInputs(StoredMob mob, List<ItemStack> inputs, int progress,
            HolderLookup.Provider registries) {
        if (mob == null || mob.isEmpty()) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        CompoundTag root = new CompoundTag();
        ListTag list = new ListTag();
        RegistryOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, registries);
        for (ItemStack stack : inputs) {
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack.CODEC.encodeStart(ops, stack.copy()).result().ifPresent(list::add);
        }
        if (!list.isEmpty()) {
            root.put(INPUTS, list);
        }
        if (progress > 0) {
            root.putInt(PROGRESS, progress);
        }
        if (root.isEmpty()) {
            data.remove(KEY);
        } else {
            data.put(KEY, root);
        }
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }

    public static StoredMob addInput(StoredMob mob, ItemStack stack, HolderLookup.Provider registries) {
        List<ItemStack> inputs = new ArrayList<>(inputs(mob, registries));
        inputs.add(stack.copyWithCount(1));
        return withInputs(mob, inputs, progress(mob), registries);
    }

    public static StoredMob clear(StoredMob mob) {
        if (mob == null || mob.isEmpty()) {
            return mob;
        }
        CompoundTag data = mob.entityData().copy();
        data.remove(KEY);
        return new StoredMob(data, mob.entityId(), mob.customName(), mob.variant(),
                mob.maxHealth(), mob.baby());
    }
}
