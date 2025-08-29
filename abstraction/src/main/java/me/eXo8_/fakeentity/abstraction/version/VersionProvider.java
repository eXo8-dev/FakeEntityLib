package me.eXo8_.fakeentity.abstraction.version;

import me.eXo8_.fakeentity.abstraction.IEntityHandler;
import me.eXo8_.fakeentity.abstraction.PacketInjector;
import org.bukkit.plugin.java.JavaPlugin;

public interface VersionProvider
{
    IEntityHandler createEntityHandler();
    PacketInjector createPacketInjector(JavaPlugin plugin);

    static VersionProvider load() {
        String version = org.bukkit.Bukkit.getBukkitVersion().split("-")[0];

        try {
            String revision = switch(version) {
                case "1.21.4" -> "v1_21_R3";
                case "1.21.5" -> "v1_21_R4";
                case "1.21.6" -> "v1_21_R5";
                case "1.21.7" -> "v1_21_R5";
                case "1.21.8" -> "v1_21_R5";
                default -> throw new RuntimeException("Unsupported Minecraft version!");
            };

            String className = "me.eXo8_.fakeentity.nms." + revision + ".NmsProvider";
            return (VersionProvider) Class.forName(className).getConstructor().newInstance();
        } catch (Exception e) {
            throw new RuntimeException("Unsupported Minecraft version: " + version, e);
        }
    }
}