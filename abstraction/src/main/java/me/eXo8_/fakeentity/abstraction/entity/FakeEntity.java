package me.eXo8_.fakeentity.abstraction.entity;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.Set;
import java.util.UUID;

/**
 * Represents a fake entity that exists only for the client side (players),
 * but is not registered in the actual server world.
 * <p>
 * Fake entities are mainly used for creating custom client-side visuals,
 * such as block displays, item displays, text displays, or interactions.
 */
public interface FakeEntity extends Entity {

    /**
     * Gets the underlying handle of this entity.
     * This may refer to an NMS or Bukkit representation depending on the implementation.
     *
     * @return the entity handle
     */
    Entity getHandle();

    /**
     * Returns a set of players (by UUID) who can currently see this fake entity.
     *
     * @return a set of player UUIDs
     */
    Set<UUID> getViewers();

    /**
     * Sends this entity to the given player, making it visible on the client.
     *
     * @param player the player to show the entity to
     */
    void show(Player player);

    /**
     * Hides this entity from the given player.
     *
     * @param player the player to hide the entity from
     */
    void hide(Player player);

    /**
     * Updates the entity state for the given player.
     * Can be used to resend metadata, position, or other properties.
     *
     * @param player the player to update
     */
    void update(Player player);

    boolean addViewer(UUID id);
    boolean removeViewer(UUID id);

    default void update() {
        Bukkit.getOnlinePlayers().forEach(player -> {
            if (isSpawned() || getViewers().contains(player.getUniqueId()))
                update(player);
        });
    }

    /**
     * Gets the unique entity ID assigned to this fake entity.
     *
     * @return the entity ID
     */
    int getId();

    /**
     * Spawns this fake entity, making it available for players to see.
     */
    void spawn();

    /**
     * Deletes this fake entity, removing it from all players' clients.
     */
    void delete();

    /**
     * Checks whether this fake entity is currently created and visible to everyone.
     *
     * @return true if the entity is created, false otherwise.
     */
    boolean isSpawned();
    void setSpawned(boolean isSpawned);
}