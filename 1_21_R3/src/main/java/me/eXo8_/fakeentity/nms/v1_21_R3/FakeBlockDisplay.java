package me.eXo8_.fakeentity.nms.v1_21_R3;

import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.function.Consumer;

public class FakeBlockDisplay extends AbstractFakeEntity<Display.BlockDisplay> implements me.eXo8_.fakeentity.abstraction.entity.FakeBlockDisplay
{
    public FakeBlockDisplay(Location loc, Consumer<BlockDisplay> factory)
    {
        super(
                EntityType.BLOCK_DISPLAY,
                loc,
                e -> factory.accept((BlockDisplay) e),
                BlockDisplay.class
        );
    }

    @Override
    public @NotNull BlockData getBlock() {
        return getHandle().getBlock();
    }

    @Override
    public void setBlock(@NotNull BlockData block) {
        getHandle().setBlock(block);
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
    public org.bukkit.entity.BlockDisplay getHandle() {
        return (BlockDisplay) super.getHandle();
    }
}