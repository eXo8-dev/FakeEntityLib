package me.eXo8_.fakeentity.nms.v1_21_R5;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Interaction;
import org.bukkit.Location;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public class FakeInteraction extends AbstractFakeEntity<Interaction> implements me.eXo8_.fakeentity.abstraction.entity.FakeInteraction
{
    public FakeInteraction(Location loc, Consumer<org.bukkit.entity.Interaction> factory) {
        super(
                EntityType.INTERACTION,
                loc,
                e -> factory.accept((org.bukkit.entity.Interaction) e),
                org.bukkit.entity.Interaction.class
        );
    }

    @Override
    public @Nullable PreviousInteraction getLastInteraction() {
        return getHandle().getLastInteraction();
    }

    @Override
    public @Nullable PreviousInteraction getLastAttack() {
        return getHandle().getLastAttack();
    }

    @Override
    public void setResponsive(boolean response) {
        getHandle().setResponsive(response);
    }

    @Override
    public boolean isResponsive() {
        return getHandle().isResponsive();
    }

    @Override
    public void setInteractionHeight(float height) {
        getHandle().setInteractionHeight(height);
    }

    @Override
    public float getInteractionHeight() {
        return getHandle().getInteractionHeight();
    }

    @Override
    public void setInteractionWidth(float width) {
        getHandle().setInteractionWidth(width);
    }

    @Override
    public float getInteractionWidth() {
        return getHandle().getInteractionWidth();
    }

    @Override
    public org.bukkit.entity.Interaction getHandle() {
        return (org.bukkit.entity.Interaction) super.getHandle();
    }
}