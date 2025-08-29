package me.eXo8_.fakeentity.abstraction.event;

import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FakeEntityUpdateMetaPacketsEvent extends FakeEntityEvent
{
    private final @NotNull Player player;

    public FakeEntityUpdateMetaPacketsEvent(@NotNull Player player, @NotNull FakeEntity fakeEntity)
    {
        super(fakeEntity);
        this.player = player;
    }

    public @NotNull Player getPlayer() {
        return player;
    }
}