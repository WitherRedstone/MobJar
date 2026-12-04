package com.chinaex123.mob_jar.compat.jei;

import com.chinaex123.mob_jar.MobJar;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionIngredient;
import com.chinaex123.mob_jar.crafting.recipe.MobConversionRecipe;
import com.chinaex123.mob_jar.data.mob_data.MobVariant;
import com.chinaex123.mob_jar.data.mob_data.StoredMob;
import com.chinaex123.mob_jar.init.MJItems;
import com.chinaex123.mob_jar.item.MobJarItem;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

public final class MobConversionRecipeCategory implements IRecipeCategory<MobConversionRecipe> {

    public static final RecipeType<MobConversionRecipe> TYPE =
            new RecipeType<>(MobJar.id("mob_conversion"), MobConversionRecipe.class);

    private static final int WIDTH = 150;
    private static final int HEIGHT = 64;
    private static final int INGREDIENT_LIMIT = 9;

    private final IDrawable background;
    private final IDrawable icon;
    private final IDrawable arrow;

    public MobConversionRecipeCategory(IGuiHelper guiHelper) {
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(MJItems.MOB_CONVERSION_JAR.get()));
        this.arrow = guiHelper.getRecipeArrow();
    }

    @Override
    public RecipeType<MobConversionRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.mob_jar.conversion.category");
    }

    @Override
    public IDrawable getIcon() {
        return this.icon;
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, MobConversionRecipe recipe,
                                   IFocusGroup focuses) {
        builder.addDrawable(this.background, 0, 0);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MobConversionRecipe recipe, IFocusGroup focuses) {
        addEntitySlot(builder, RecipeIngredientRole.INPUT, 1, 1, recipe.inputEntity());
        addEntitySlot(builder, RecipeIngredientRole.OUTPUT, 45, 1, recipe.resultEntity());
        addSpawnEggSlot(builder, recipe);

        List<MobConversionIngredient> ingredients = recipe.ingredients();
        int count = Math.min(ingredients.size(), INGREDIENT_LIMIT);
        for (int i = 0; i < count; i++) {
            MobConversionIngredient ingredient = ingredients.get(i);
            int x = 70 + (i % 3) * 20;
            int y = 1 + (i / 3) * 20;
            IRecipeSlotBuilder slot = builder.addInputSlot(x, y);
            slot.addItemStacks(displayStacks(ingredient));
            slot.setStandardSlotBackground();
        }

        recipe.fluid().ifPresent(sized -> {
            IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.INPUT, 130, 1);
            for (FluidStack fluid : sized.getFluids()) {
                slot.addFluidStack(fluid.getFluid(), fluid.getAmount());
            }
            slot.setFluidRenderer(sized.amount(), false, 16, 16);
        });
    }

    @Override
    public void draw(MobConversionRecipe recipe, IRecipeSlotsView slots, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        this.arrow.draw(graphics, 21, 2);

        var font = Minecraft.getInstance().font;
        graphics.drawString(font, Component.translatable("jei.mob_jar.conversion.time", recipe.time()),
                1, 25, 0x404040, false);
        if (recipe.experience() > 0) {
            graphics.drawString(font, Component.translatable("jei.mob_jar.conversion.experience", recipe.experience()),
                    1, 37, 0x404040, false);
        }
    }

    @Override
    public ResourceLocation getRegistryName(MobConversionRecipe recipe) {
        return MobJar.id("mob_conversion/" + recipe.inputEntity().getPath()
                + "_to_" + recipe.resultEntity().getPath()
                + "_" + Integer.toHexString(recipe.hashCode()));
    }

    private static List<ItemStack> displayStacks(MobConversionIngredient ingredient) {
        List<ItemStack> stacks = java.util.Arrays.stream(ingredient.ingredient().getItems())
                .map(stack -> stack.copyWithCount(ingredient.count()))
                .collect(java.util.stream.Collectors.toCollection(java.util.ArrayList::new));

        if (ingredient.effect().isPresent()) {
            Holder<MobEffect> effect = BuiltInRegistries.MOB_EFFECT
                    .getHolder(ingredient.effect().get()).orElse(null);
            if (effect != null) {
                for (ItemStack stack : stacks) {
                    if (stack.is(net.minecraft.world.item.Items.POTION)
                            || stack.is(net.minecraft.world.item.Items.SPLASH_POTION)
                            || stack.is(net.minecraft.world.item.Items.LINGERING_POTION)) {
                        stack.set(DataComponents.POTION_CONTENTS, PotionContents.EMPTY
                                .withEffectAdded(new MobEffectInstance(effect, 1, 0)));
                    }
                }
            }
        }
        return stacks;
    }

    private static void addEntitySlot(IRecipeLayoutBuilder builder, RecipeIngredientRole role,
                                      int x, int y, ResourceLocation entityId) {
        builder.addSlot(role, x, y)
                .addItemStack(jarFor(entityId))
                .setStandardSlotBackground();
    }

    private static void addSpawnEggSlot(IRecipeLayoutBuilder builder, MobConversionRecipe recipe) {
        ItemStack inputEgg = spawnEggFor(recipe.inputEntity());
        ItemStack resultEgg = spawnEggFor(recipe.resultEntity());
        if (inputEgg.isEmpty() && resultEgg.isEmpty()) {
            return;
        }

        var invisible = builder.addInvisibleIngredients(RecipeIngredientRole.INPUT);
        if (!inputEgg.isEmpty()) {
            invisible.addItemStack(inputEgg);
        }
        if (!resultEgg.isEmpty() && !ItemStack.isSameItemSameComponents(inputEgg, resultEgg)) {
            invisible.addItemStack(resultEgg);
        }

        IRecipeSlotBuilder slot = builder.addSlot(RecipeIngredientRole.RENDER_ONLY, 130, 46);
        if (!inputEgg.isEmpty()) {
            slot.addItemStack(inputEgg);
        }
        if (!resultEgg.isEmpty() && !ItemStack.isSameItemSameComponents(inputEgg, resultEgg)) {
            slot.addItemStack(resultEgg);
        }
        slot.setStandardSlotBackground();
    }

    private static ItemStack spawnEggFor(ResourceLocation entityId) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(entityId);
        if (type == null) {
            return ItemStack.EMPTY;
        }
        SpawnEggItem egg = SpawnEggItem.byId(type);
        return egg == null ? ItemStack.EMPTY : new ItemStack(egg);
    }

    private static ItemStack jarFor(ResourceLocation entityId) {
        CompoundTag data = new CompoundTag();
        data.putString("id", entityId.toString());
        StoredMob mob = new StoredMob(data, entityId.toString(), null, MobVariant.EMPTY, 1.0F, false);
        return MobJarItem.createFilled(MJItems.MOB_CONVERSION_JAR.get(), mob);
    }
}
