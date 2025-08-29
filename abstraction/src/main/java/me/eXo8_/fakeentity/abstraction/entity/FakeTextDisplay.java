package me.eXo8_.fakeentity.abstraction.entity;

import org.bukkit.entity.TextDisplay;

/**
 * Represents a client-side {@link TextDisplay} entity
 * that allows showing custom text to players without spawning a real entity.
 */
public interface FakeTextDisplay extends FakeEntity, TextDisplay {

    /**
     * Gets the underlying Bukkit {@link TextDisplay} handle of this fake entity.
     *
     * @return the text display handle
     */
    org.bukkit.entity.TextDisplay getHandle();
}
