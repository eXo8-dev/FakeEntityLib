package me.eXo8_.fakeentity.abstraction;

import org.bukkit.entity.Player;
public interface PacketInjector
{
    /**
     * Implements a listener into the player's connection.
     * @param player The player whose connection the injector should be implemented into.
     */
    void inject(Player player);

    /**
     * Removes the listener from the player's connection (for example, when the player leaves).
     * @param player the player from whose connection the injector needs to be removed
     */
    void uninject(Player player);
}