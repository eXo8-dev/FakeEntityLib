package me.eXo8_.fakeentity.abstraction.event;

import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import me.eXo8_.fakeentity.abstraction.entity.FakeInteraction;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class FakeInteractionClickEvent extends FakeEntityEvent
{
    private final Player player;
    private final Result result;

    public FakeInteractionClickEvent(Player player, Result result, FakeEntity fakeEntity) {
        super(fakeEntity);
        this.player = player;
        this.result = result;
    }

    public Player getPlayer() {
        return player;
    }

    public Result getResult() {
        return result;
    }

    @Override
    public @NotNull FakeInteraction getEntity() {
        return (FakeInteraction) fakeEntity;
    }

    public enum Result
    {
        RIGHT_CLICK,
        LEFT_CLICK
    }
}