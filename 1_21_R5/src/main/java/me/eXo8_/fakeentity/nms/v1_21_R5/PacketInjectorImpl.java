package me.eXo8_.fakeentity.nms.v1_21_R5;

import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import me.eXo8_.fakeentity.abstraction.PacketInjector;
import me.eXo8_.fakeentity.abstraction.event.FakeInteractionClickEvent;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import org.bukkit.Bukkit;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public class PacketInjectorImpl implements PacketInjector
{
    private final JavaPlugin plugin;

    public PacketInjectorImpl(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void inject(Player player)
    {
        String handlerName = getHandlerName(player);
        var channel = ((CraftPlayer) player).getHandle().connection.connection.channel.pipeline();
        if (channel.get(handlerName) == null) channel.addBefore("packet_handler", handlerName, new PlayerConnection(player));
    }

    @Override
    public void uninject(Player player)
    {
        String handlerName = getHandlerName(player);
        var channel = ((CraftPlayer) player).getHandle().connection.connection.channel.pipeline();
        if (channel.get(handlerName) != null) channel.remove(handlerName);
    }

    private String getHandlerName(Player player) {
        return "FakeEntityLib_" + player.getName();
    }

    private class PlayerConnection extends ChannelDuplexHandler
    {
        private final Player player;

        private PlayerConnection(Player player) {
            this.player = player;
        }

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception
        {
            if (msg instanceof final ServerboundInteractPacket packet)
            {
                final int entityId = packet.getEntityId();
                IEntityHandlerImpl.getInstance().get(entityId).ifPresent(entity -> {
                    final var result = packet.isAttack() ?
                            FakeInteractionClickEvent.Result.LEFT_CLICK :
                            FakeInteractionClickEvent.Result.RIGHT_CLICK;
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        Bukkit.getServer().getPluginManager().callEvent(new FakeInteractionClickEvent(player, result, entity));
                    });
                });
            }
            super.channelRead(ctx, msg);
        }

        @Override
        public void write(ChannelHandlerContext ctx, Object msg, ChannelPromise promise) throws Exception {
            super.write(ctx, msg, promise);
        }
    }
}