package me.eXo8_.fakeentity.nms.v1_21_R5;

import net.kyori.adventure.text.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.TextDisplay;
import org.bukkit.util.Transformation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

import java.util.function.Consumer;

public class FakeTextDisplay extends AbstractFakeEntity<Display.TextDisplay> implements me.eXo8_.fakeentity.abstraction.entity.FakeTextDisplay
{
    public FakeTextDisplay(Location loc, Consumer<TextDisplay> factory) {
        super(
                EntityType.TEXT_DISPLAY,
                loc,
                e -> factory.accept((TextDisplay) e),
                TextDisplay.class
        );
    }

    @Deprecated
    @Override
    public @Nullable String getText() {
        return getHandle().getText();
    }

    @Deprecated
    @Override
    public void setText(@Nullable String text) {
        getHandle().setText(text);
    }

    @Override
    public @NotNull Component text() {
        return getHandle().text();
    }

    @Override
    public void text(@Nullable Component text) {
        getHandle().text(text);
    }

    @Override
    public int getLineWidth() {
        return getHandle().getLineWidth();
    }

    @Override
    public void setLineWidth(int width) {
        getHandle().setLineWidth(width);
    }

    @Override
    public @Nullable Color getBackgroundColor() {
        return getHandle().getBackgroundColor();
    }

    @Override
    public void setBackgroundColor(@Nullable Color color) {
        getHandle().setBackgroundColor(color);
    }

    @Override
    public byte getTextOpacity() {
        return getHandle().getTextOpacity();
    }

    @Override
    public void setTextOpacity(byte opacity) {
        getHandle().setTextOpacity(opacity);
    }

    @Override
    public boolean isShadowed() {
        return getHandle().isShadowed();
    }

    @Override
    public void setShadowed(boolean shadow) {
        getHandle().setShadowed(shadow);
    }

    @Override
    public boolean isSeeThrough() {
        return getHandle().isSeeThrough();
    }

    @Override
    public void setSeeThrough(boolean seeThrough) {
        getHandle().setSeeThrough(seeThrough);
    }

    @Override
    public boolean isDefaultBackground() {
        return getHandle().isDefaultBackground();
    }

    @Override
    public void setDefaultBackground(boolean defaultBackground) {
        getHandle().setDefaultBackground(defaultBackground);
    }

    @Override
    public @NotNull TextAlignment getAlignment() {
        return getHandle().getAlignment();
    }

    @Override
    public void setAlignment(@NotNull TextAlignment alignment) {
        getHandle().setAlignment(alignment);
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
    public TextDisplay getHandle() {
        return (TextDisplay) super.getHandle();
    }
}