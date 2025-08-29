package me.eXo8_.fakeentity;

import me.eXo8_.fakeentity.abstraction.IEntityHandler;
import me.eXo8_.fakeentity.abstraction.PacketInjector;
import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import me.eXo8_.fakeentity.abstraction.version.VersionProvider;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Logger;

public class FakeEntityLib implements Listener
{
    private static final String PREFIX = "[FakeEntityLib] ";
    private static JavaPlugin plugin;
    private static IEntityHandler iEntityHandler;
    private static PacketInjector packetInjector;
    private static Logger logger;

    public static boolean init(JavaPlugin plugin) {
        FakeEntityLib.plugin = plugin;
        FakeEntityLib.logger = plugin.getLogger();

        String numericVersion = plugin.getServer().getBukkitVersion().split("-")[0];
        info("Detected version - " + numericVersion);

        VersionProvider provider = VersionProvider.load();

        iEntityHandler = provider.createEntityHandler();
        packetInjector = provider.createPacketInjector(plugin);

        if (iEntityHandler == null || packetInjector == null) {
            severe("==========================================");
            severe("  FakeEntityLib: Unsupported Minecraft version!");
            severe("  Detected: " + numericVersion);
            severe("  Minimum supported version: 1.21.4");
            severe("  Please update your server to continue using this plugin.");
            severe("==========================================");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return false;
        }

        Bukkit.getPluginManager().registerEvents(new FakeEntityLib(), plugin);
        Bukkit.getServer().getOnlinePlayers().forEach(packetInjector::inject);

        return true;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e)
    {
        packetInjector.inject(e.getPlayer());
        iEntityHandler.getAll().forEach(entity -> {if (entity.isSpawned() || entity.getViewers().contains(e.getPlayer().getUniqueId())) entity.show(e.getPlayer());});
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        packetInjector.uninject(e.getPlayer());
    }

    @EventHandler
    public void onDisable(PluginDisableEvent e) {
        if (!e.getPlugin().equals(plugin)) return;
        if (packetInjector != null) Bukkit.getServer().getOnlinePlayers().forEach(packetInjector::uninject);
        if (iEntityHandler != null) iEntityHandler.getAll().forEach(FakeEntity::delete);
    }

    public static IEntityHandler getEntityHandler() {
        return iEntityHandler;
    }

    private static void info(String str) {
        logger.info(PREFIX + str);
    }

    private static void warning(String str) {
        logger.warning(PREFIX + str);
    }

    private static void severe(String str) {
        logger.severe(PREFIX + str);
    }
}