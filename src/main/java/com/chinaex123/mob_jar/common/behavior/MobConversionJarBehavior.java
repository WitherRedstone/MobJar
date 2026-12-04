package com.chinaex123.mob_jar.common.behavior;

import com.chinaex123.mob_jar.crafting.recipe.MobConversionIngredient;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipe;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipes;
import com.chinaex123.mob_jar.data.mob_data.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class MobConversionJarBehavior implements MobJarBehavior {

    @Override
    public ItemInteractionResult onUseItem(MobJarContext context, ItemStack stack,
            Player player, InteractionHand hand) {
        if (player == null || context.mob().isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        List<MobConversionRecipe> recipes = MobConversionRecipes.findForMob(context.level(), context.mob());
        if (recipes.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        MobConversionRecipe recipe = null;
        for (MobConversionRecipe candidate : recipes) {
            if (acceptsMore(candidate, context) && matchesUnfilledIngredient(candidate, context, stack)) {
                recipe = candidate;
                break;
            }
        }
        if (recipe == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (context.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }

        List<ItemStack> inputs = new ArrayList<>(
                MobConversionData.inputs(context.mob(), context.level().registryAccess()));
        inputs.add(stack.copyWithCount(1));
        context.jar().setStoredMob(MobConversionData.withInputs(context.mob(), inputs, 0,
                context.level().registryAccess()));
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        context.level().playSound(null, context.pos(), SoundEvents.ITEM_FRAME_ADD_ITEM,
                SoundSource.BLOCKS, 0.8F, 1.0F);
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    public void serverTick(MobJarContext context) {
        if (!(context.level() instanceof ServerLevel serverLevel)
                || serverLevel.getGameTime() % 20L != 0L
                || context.mob().isEmpty()) {
            return;
        }

        List<ItemStack> inputs = MobConversionData.inputs(context.mob(), serverLevel.registryAccess());
        FluidStack fluid = context.jar().getFluid();
        Optional<MobConversionRecipe> optional = MobConversionRecipes.findMatching(
                serverLevel, context.mob(), inputs, fluid);
        if (optional.isEmpty()) {
            if (MobConversionData.progress(context.mob()) > 0) {
                context.jar().setStoredMob(MobConversionData.withInputs(
                        context.mob(), inputs, 0, serverLevel.registryAccess()));
            }
            return;
        }
        MobConversionRecipe recipe = optional.get();

        int progress = MobConversionData.progress(context.mob()) + 20;
        int total = recipe.time() * 20;
        if (progress < total) {
            context.jar().setStoredMob(MobConversionData.withInputs(
                    context.mob(), inputs, progress, serverLevel.registryAccess()));
            return;
        }

        if (recipe.consume()) {
            RandomSource random = serverLevel.random;
            List<ItemStack> remaining = new ArrayList<>(inputs);
            for (MobConversionIngredient ingredient : recipe.ingredients()) {
                if (ingredient.shouldConsume(random)) {
                    removeIngredient(remaining, ingredient, ingredient.count());
                }
            }
            inputs = remaining.stream().filter(stack -> !stack.isEmpty()).toList();
            recipe.fluid().ifPresent(requirement -> context.jar().getFluidHandler()
                    .drain(requirement.amount(), IFluidHandler.FluidAction.EXECUTE));
        }

        var resultType = BuiltInRegistries.ENTITY_TYPE.get(recipe.resultEntity());
        if (resultType == null) {
            return;
        }
        String resultId = recipe.resultEntity().toString();
        MobVariant resultVariant = recipe.resultVariant()
                .map(value -> MobVariants.legacy(resultId, value))
                .orElse(null);
        StoredMob converted = MobData.convertTo(context.mob(), resultType, serverLevel,
                recipe.resultNbt().orElse(null), recipe.resultName().orElse(null), resultVariant);
        converted = MobConversionData.clear(converted);
        if (!inputs.isEmpty()) {
            converted = MobConversionData.withInputs(converted, inputs, 0, serverLevel.registryAccess());
        }
        context.jar().setStoredMob(converted);

        Player nearby = serverLevel.getNearestPlayer(context.pos().getX(), context.pos().getY(),
                context.pos().getZ(), 8.0D, false);
        if (nearby != null) {
            nearby.displayClientMessage(Component.translatable("message.mob_jar.conversion_complete"), true);
            if (recipe.experience() > 0) {
                nearby.giveExperiencePoints(recipe.experience());
            }
        }

        serverLevel.sendParticles(ParticleTypes.WITCH,
                context.pos().getX() + 0.5D, context.pos().getY() + 0.6D, context.pos().getZ() + 0.5D,
                18, 0.25D, 0.35D, 0.25D, 0.02D);
        serverLevel.playSound(null, context.pos(), SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public List<ItemStack> getOrbitItems(MobJarContext context) {
        return MobConversionData.inputs(context.mob(), context.level().registryAccess());
    }

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        Optional<MobConversionRecipe> optional = MobConversionRecipes
                .findForMob(context.level(), context.mob()).stream().findFirst();
        if (optional.isEmpty()) {
            return List.of();
        }
        MobConversionRecipe recipe = optional.get();
        int progress = MobConversionData.progress(context.mob());
        int total = recipe.time() * 20;
        Component resultName = recipe.resultName().orElseGet(() -> {
            var resultType = BuiltInRegistries.ENTITY_TYPE.get(recipe.resultEntity());
            return resultType == null
                    ? Component.literal(recipe.resultEntity().toString())
                    : resultType.getDescription();
        });
        return List.of(
                Component.translatable("tooltip.mob_jar.jade.conversion_mode"),
                Component.translatable("tooltip.mob_jar.jade.conversion_progress",
                        MobData.formatTicks(progress), MobData.formatTicks(total)),
                Component.translatable("tooltip.mob_jar.jade.conversion_result", resultName)
        );
    }

    private static boolean acceptsMore(MobConversionRecipe recipe, MobJarContext context) {
        List<ItemStack> inputs = MobConversionData.inputs(context.mob(), context.level().registryAccess());
        for (MobConversionIngredient ingredient : recipe.ingredients()) {
            int have = 0;
            for (ItemStack stack : inputs) {
                if (ingredient.accepts(stack)) {
                    have += stack.getCount();
                }
            }
            if (have < ingredient.count()) {
                return true;
            }
        }
        return false;
    }

    private static boolean matchesUnfilledIngredient(
            MobConversionRecipe recipe, MobJarContext context, ItemStack stack) {
        List<ItemStack> inputs = MobConversionData.inputs(context.mob(), context.level().registryAccess());
        for (MobConversionIngredient ingredient : recipe.ingredients()) {
            if (!ingredient.accepts(stack)) {
                continue;
            }
            int have = 0;
            for (ItemStack stored : inputs) {
                if (ingredient.accepts(stored)) {
                    have += stored.getCount();
                }
            }
            if (have < ingredient.count()) {
                return true;
            }
        }
        return false;
    }

    private static void removeIngredient(List<ItemStack> inputs, MobConversionIngredient ingredient, int count) {
        int remaining = count;
        for (ItemStack stack : inputs) {
            if (remaining <= 0) {
                return;
            }
            if (!ingredient.accepts(stack)) {
                continue;
            }
            int taken = Math.min(remaining, stack.getCount());
            stack.shrink(taken);
            remaining -= taken;
        }
    }
}
