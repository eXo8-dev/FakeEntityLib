package me.eXo8_.fakeentity.nms.v1_21_R5;

import me.eXo8_.fakeentity.abstraction.IEntityHandler;
import me.eXo8_.fakeentity.abstraction.entity.*;
import org.bukkit.Location;
import org.bukkit.entity.BlockDisplay;
import org.bukkit.entity.Interaction;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.TextDisplay;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public class IEntityHandlerImpl implements IEntityHandler
{
    private static IEntityHandlerImpl instance;

    public static IEntityHandlerImpl getInstance() {
        if (instance == null) instance = new IEntityHandlerImpl();
        return instance;
    }

    private IEntityHandlerImpl() {}

    private final Map<Integer, FakeEntity> entityMap = new HashMap<>();
    @Override
    public me.eXo8_.fakeentity.abstraction.entity.FakeItemDisplay itemDisplay(Location loc, Consumer<ItemDisplay> factory) {
        return createEntity(loc, factory, FakeItemDisplay::new);
    }

    @Override
    public me.eXo8_.fakeentity.abstraction.entity.FakeTextDisplay textDisplay(Location loc, Consumer<TextDisplay> factory) {
        return createEntity(loc, factory, FakeTextDisplay::new);
    }

    @Override
    public me.eXo8_.fakeentity.abstraction.entity.FakeBlockDisplay blockDisplay(Location loc, Consumer<BlockDisplay> factory) {
        return createEntity(loc, factory, FakeBlockDisplay::new);
    }

    @Override
    public me.eXo8_.fakeentity.abstraction.entity.FakeInteraction interaction(Location loc, Consumer<Interaction> factory) {
        return createEntity(loc, factory, FakeInteraction::new);
    }

    private <T extends FakeEntity, B> T createEntity(
            Location loc,
            Consumer<B> factory,
            BiFunction<Location, Consumer<B>, T> constructor
    )
    {
        T fake = constructor.apply(loc, factory);
        entityMap.put(fake.getId(), fake);
        return fake;
    }

    @Override
    public boolean remove(int id) {
        return entityMap.remove(id) != null;
    }

    @Override
    public Optional<FakeEntity> get(int id) {
        return Optional.ofNullable(entityMap.get(id));
    }

    @Override
    public boolean contains(int id) {
        return entityMap.containsKey(id);
    }

    @Override
    public Collection<? extends FakeEntity> getAll() {
        return new ArrayList<>(entityMap.values());
    }
}