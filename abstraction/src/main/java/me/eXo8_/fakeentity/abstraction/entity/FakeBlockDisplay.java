package me.eXo8_.fakeentity.abstraction.entity;

import org.bukkit.entity.BlockDisplay;

/**
 * Represents a client-side {@link BlockDisplay} that only exists for players,
 * without being registered in the server world.
 */
public interface FakeBlockDisplay extends FakeEntity, BlockDisplay {

    /**
     * Gets the underlying Bukkit {@link BlockDisplay} handle of this fake entity.
     *
     * @return the block display handle
     */
    org.bukkit.entity.BlockDisplay getHandle();
}
