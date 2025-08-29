package me.eXo8_.fakeentity.abstraction;

import me.eXo8_.fakeentity.abstraction.entity.*;
import org.bukkit.Location;
import org.bukkit.entity.*;

import java.util.Collection;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Handles the creation and management of fake entities.
 * Provides factory methods for spawning client-side entities and
 * utilities for managing their lifecycle.
 */
public interface IEntityHandler {

    /**
     * Creates a new {@link FakeItemDisplay} at the given location.
     *
     * @param loc the spawn location
     * @param factory a consumer to configure the {@link ItemDisplay} before spawning
     * @return the created fake item display
     */
    FakeItemDisplay itemDisplay(Location loc, Consumer<ItemDisplay> factory);

    /**
     * Creates a new {@link FakeTextDisplay} at the given location.
     *
     * @param loc the spawn location
     * @param factory a consumer to configure the {@link TextDisplay} before spawning
     * @return the created fake text display
     */
    FakeTextDisplay textDisplay(Location loc, Consumer<TextDisplay> factory);

    /**
     * Creates a new {@link FakeBlockDisplay} at the given location.
     *
     * @param loc the spawn location
     * @param factory a consumer to configure the {@link BlockDisplay} before spawning
     * @return the created fake block display
     */
    FakeBlockDisplay blockDisplay(Location loc, Consumer<BlockDisplay> factory);

    /**
     * Creates a new {@link FakeInteraction} at the given location.
     *
     * @param loc the spawn location
     * @param factory a consumer to configure the {@link Interaction} before spawning
     * @return the created fake interaction
     */
    FakeInteraction interaction(Location loc, Consumer<Interaction> factory);

    /**
     * Convenience method for creating a {@link FakeItemDisplay}
     * without providing a factory.
     */
    default FakeItemDisplay itemDisplay(Location loc) { return itemDisplay(loc, entity -> {}); }

    /**
     * Convenience method for creating a {@link FakeTextDisplay}
     * without providing a factory.
     */
    default FakeTextDisplay textDisplay(Location loc) { return textDisplay(loc, entity -> {}); }

    /**
     * Convenience method for creating a {@link FakeBlockDisplay}
     * without providing a factory.
     */
    default FakeBlockDisplay blockDisplay(Location loc) { return blockDisplay(loc, entity -> {}); }

    /**
     * Convenience method for creating a {@link FakeInteraction}
     * without providing a factory.
     */
    default FakeInteraction interaction(Location loc) { return interaction(loc, entity -> {}); }

    /**
     * Removes a fake entity by its ID.
     *
     * @param id the entity ID
     * @return true if successfully removed, false otherwise
     */
    boolean remove(int id);

    /**
     * Gets a fake entity by its ID.
     *
     * @param id the entity ID
     * @return an optional containing the fake entity if found
     */
    Optional<FakeEntity> get(int id);

    /**
     * Checks if a fake entity exists with the given ID.
     *
     * @param id the entity ID
     * @return true if exists, false otherwise
     */
    boolean contains(int id);

    /**
     * Gets all currently managed fake entities.
     *
     * @return a collection of fake entities
     */
    Collection<? extends FakeEntity> getAll();
}