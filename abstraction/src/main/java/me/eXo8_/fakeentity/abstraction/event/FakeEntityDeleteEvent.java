package me.eXo8_.fakeentity.abstraction.event;

import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import org.jetbrains.annotations.NotNull;

public class FakeEntityDeleteEvent extends FakeEntityEvent
{
    public FakeEntityDeleteEvent(@NotNull FakeEntity fakeEntity) {
        super(fakeEntity);
    }
}
