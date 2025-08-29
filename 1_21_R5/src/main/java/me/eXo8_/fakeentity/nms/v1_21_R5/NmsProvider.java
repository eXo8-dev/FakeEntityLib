package me.eXo8_.fakeentity.nms.v1_21_R5;

import me.eXo8_.fakeentity.abstraction.IEntityHandler;
import me.eXo8_.fakeentity.abstraction.version.VersionProvider;
import org.bukkit.plugin.java.JavaPlugin;

public class NmsProvider implements VersionProvider
{
    @Override
    public IEntityHandler createEntityHandler() {
        return IEntityHandlerImpl.getInstance();
    }

    @Override
    public PacketInjectorImpl createPacketInjector(JavaPlugin plugin) {
        return new PacketInjectorImpl(plugin);
    }
}