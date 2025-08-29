package me.eXo8_.fakeentity.nms.v1_21_R4;

import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.function.Consumer;

public class FakeItemDisplay extends AbstractFakeEntity<Display.ItemDisplay> implements me.eXo8_.fakeentity.abstraction.entity.FakeItemDisplay
{
    public FakeItemDisplay(Location loc, Consumer<ItemDisplay> factory) {
        super(
                EntityType.ITEM_DISPLAY,
                loc,
                e -> factory.accept((ItemDisplay) e),
                ItemDisplay.class
        );
    }

    @Override
    public @NotNull ItemStack getItemStack() {
        return getHandle().getItemStack();
    }

    @Override
    public void setItemStack(@Nullable ItemStack item) {
        getHandle().setItemStack(item);
    }

    @Override
    public @NotNull ItemDisplayTransform getItemDisplayTransform() {
        return getHandle().getItemDisplayTransform();
    }

    @Override
    public void setItemDisplayTransform(@NotNull ItemDisplayTransform display) {
        getHandle().setItemDisplayTransform(display);
    }

    @Override
    public @NotNull Transformation getTransformation() {
        return getHandle().getTransformation();
    }

    @Override
    public void setTransformation(@NotNull Transformation transformation) {
        getHandle().setTransformation(transformation);
    }

    @Override
    public void setTransformationMatrix(@NotNull Matrix4f transformationMatrix) {
        getHandle().setTransformationMatrix(transformationMatrix);
    }

    @Override
    public int getInterpolationDuration() {
        return getHandle().getInterpolationDuration();
    }

    @Override
    public void setInterpolationDuration(int duration) {
        getHandle().setInterpolationDuration(duration);
    }

    @Override
    public int getTeleportDuration() {
        return getHandle().getTeleportDuration();
    }

    @Override
    public void setTeleportDuration(int duration) {
        getHandle().setTeleportDuration(duration);
    }

    @Override
    public float getViewRange() {
        return getHandle().getViewRange();
    }

    @Override
    public void setViewRange(float range) {
        getHandle().setViewRange(range);
    }

    @Override
    public float getShadowRadius() {
        return getHandle().getShadowRadius();
    }

    @Override
    public void setShadowRadius(float radius) {
        getHandle().setShadowRadius(radius);
    }

    @Override
    public float getShadowStrength() {
        return getHandle().getShadowStrength();
    }

    @Override
    public void setShadowStrength(float strength) {
        getHandle().setShadowStrength(strength);
    }

    @Override
    public float getDisplayWidth() {
        return getHandle().getDisplayWidth();
    }

    @Override
    public void setDisplayWidth(float width) {
        getHandle().setDisplayWidth(width);
    }

    @Override
    public float getDisplayHeight() {
        return getHandle().getDisplayHeight();
    }

    @Override
    public void setDisplayHeight(float height) {
        getHandle().setDisplayHeight(height);
    }

    @Override
    public int getInterpolationDelay() {
        return getHandle().getInterpolationDelay();
    }

    @Override
    public void setInterpolationDelay(int ticks) {
        getHandle().setInterpolationDelay(ticks);
    }

    @Override
    public @NotNull Billboard getBillboard() {
        return getHandle().getBillboard();
    }

    @Override
    public void setBillboard(@NotNull Billboard billboard) {
        getHandle().setBillboard(billboard);
    }

    @Override
    public @Nullable Color getGlowColorOverride() {
        return getHandle().getGlowColorOverride();
    }

    @Override
    public void setGlowColorOverride(@Nullable Color color) {
        getHandle().setGlowColorOverride(color);
    }

    @Override
    public @Nullable Brightness getBrightness() {
        return getHandle().getBrightness();
    }

    @Override
    public void setBrightness(@Nullable Brightness brightness) {
        getHandle().setBrightness(brightness);
    }

    @Override
    public ItemDisplay getHandle() {
        return (ItemDisplay) super.getHandle();
    }
}