package me.eXo8_.fakeentity.abstraction.entity;

import org.bukkit.entity.Interaction;

/**
 * Represents a client-side {@link Interaction} entity
 * that allows for custom interaction mechanics.
 */
public interface FakeInteraction extends FakeEntity, Interaction {

    /**
     * Gets the underlying Bukkit {@link Interaction} handle of this fake entity.
     *
     * @return the interaction handle
     */
    org.bukkit.entity.Interaction getHandle();
}
