package me.eXo8_.fakeentity.abstraction.event;

import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

abstract public class FakeEntityEvent extends Event implements Cancellable
{
    private static final HandlerList handlers = new HandlerList();

    protected final @NotNull FakeEntity fakeEntity;
    private boolean cancel = false;

    public FakeEntityEvent(@NotNull FakeEntity fakeEntity) {
        this.fakeEntity = fakeEntity;
    }

    public @NotNull FakeEntity getEntity() {
        return fakeEntity;
    }

    @Override
    public boolean isCancelled() {
        return cancel;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancel = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}
