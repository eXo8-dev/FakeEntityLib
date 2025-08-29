package me.eXo8_.fakeentity.abstraction.entity;

import org.bukkit.entity.ItemDisplay;

/**
 * Represents a client-side {@link ItemDisplay} entity
 * that can be used to visually show items without a real entity.
 */
public interface FakeItemDisplay extends FakeEntity, ItemDisplay {

    /**
     * Gets the underlying Bukkit {@link ItemDisplay} handle of this fake entity.
     *
     * @return the item display handle
     */
    org.bukkit.entity.ItemDisplay getHandle();
}
