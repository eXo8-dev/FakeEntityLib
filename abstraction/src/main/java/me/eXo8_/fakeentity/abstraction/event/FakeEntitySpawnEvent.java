package me.eXo8_.fakeentity.abstraction.event;

import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import org.jetbrains.annotations.NotNull;

public class FakeEntitySpawnEvent extends FakeEntityEvent
{
    public FakeEntitySpawnEvent(@NotNull FakeEntity fakeEntity) {
        super(fakeEntity);
    }
}