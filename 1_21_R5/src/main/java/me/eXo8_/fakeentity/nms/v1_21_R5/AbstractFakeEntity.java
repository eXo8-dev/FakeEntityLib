package me.eXo8_.fakeentity.nms.v1_21_R5;

import io.papermc.paper.datacomponent.DataComponentType;
import io.papermc.paper.entity.LookAnchor;
import io.papermc.paper.entity.TeleportFlag;
import io.papermc.paper.math.Position;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import me.eXo8_.fakeentity.abstraction.entity.FakeEntity;
import me.eXo8_.fakeentity.abstraction.event.*;
import net.kyori.adventure.audience.MessageType;
import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.util.TriState;
import net.md_5.bungee.api.chat.BaseComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.bukkit.*;
import org.bukkit.block.BlockFace;
import org.bukkit.block.PistonMoveReaction;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;

import org.bukkit.entity.EntitySnapshot;
import org.bukkit.entity.Player;
import org.bukkit.entity.SpawnCategory;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

public abstract class AbstractFakeEntity <T extends Entity> implements FakeEntity
{
    private final Set<UUID> viewers = new HashSet<>();
    protected final T entity;
    protected org.bukkit.entity.Entity bukkitEntity;
    private boolean isSpawned = false;

    protected AbstractFakeEntity(EntityType<T> type, Location loc, Consumer<org.bukkit.entity.Entity> factory, Class<?>... extraInterfaces)
    {
        this.entity = type.create(((CraftWorld) loc.getWorld()).getHandle(), EntitySpawnReason.EVENT);
        this.entity.setPos(new Vec3(loc.x(), loc.y(), loc.z()));
        this.bukkitEntity = wrapWithProxy(this, entity.getBukkitEntity(), extraInterfaces);
        if (factory != null) factory.accept(this.bukkitEntity);
    }

    @Override
    public void hide(Player player)
    {
        if (player == null) return;

        var event = new FakeEntityHideEvent(player, this);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        viewers.remove(player.getUniqueId());
        ((CraftPlayer) player).getHandle().connection.send(hidePacket());
    }

    @Override
    public void show(Player player)
    {
        if (player == null) return;

        var event = new FakeEntityShowEvent(player, this);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        viewers.add(player.getUniqueId());
        var packets = showPackets();
        for (var packet : packets) ((CraftPlayer) player).getHandle().connection.send(packet);
    }

    @Override
    public void update(Player player)
    {
        if (player == null) return;
        if (isSpawned || viewers.contains(player.getUniqueId()))
        {
            var event = new FakeEntityUpdateMetaPacketsEvent(player, this);
            Bukkit.getServer().getPluginManager().callEvent(event);
            if (event.isCancelled()) return;

            var packets = updateMetaPackets();
            for (var packet : packets) ((CraftPlayer) player).getHandle().connection.send(packet);
        }
    }

    @Override
    public int getId() {
        return entity.getId();
    }

    @Override
    public void spawn()
    {
        var event = new FakeEntitySpawnEvent(this);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        this.isSpawned = true;
        Bukkit.getServer().getOnlinePlayers().forEach(this::show);
    }

    @Override
    public void delete()
    {
        var event = new FakeEntityDeleteEvent(this);
        Bukkit.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) return;

        entity.remove(Entity.RemovalReason.DISCARDED);
        Bukkit.getOnlinePlayers().forEach(this::hide);
        IEntityHandlerImpl.getInstance().remove(this.getId());

        this.isSpawned = false;
    }

    @Override
    public boolean isSpawned() {
        return this.isSpawned;
    }

    @Override
    public void setSpawned(boolean isSpawned) {
        this.isSpawned = isSpawned;
    }

    @Override
    public org.bukkit.entity.Entity getHandle() {
        return bukkitEntity;
    }

    @Override
    public Set<UUID> getViewers() {
        return Set.copyOf(this.viewers);
    }

    @Override
    public boolean addViewer(UUID id) {
        return viewers.add(id);
    }

    @Override
    public boolean removeViewer(UUID id) {
        return viewers.remove(id);
    }

    protected List<Packet<?>> showPackets() {
        List<Packet<?>> packets = new ArrayList<>();

        packets.add(new ClientboundTeleportEntityPacket(
                entity.getId(),
                new PositionMoveRotation(
                        entity.position(),
                        entity.getDeltaMovement(),
                        entity.getYRot(),
                        entity.getXRot()
                ),
                EnumSet.noneOf(Relative.class),
                entity.onGround()
        ));

        packets.add(new ClientboundAddEntityPacket(
                entity.getId(),
                entity.getUUID(),
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                entity.getYRot(),
                entity.getXRot(),
                entity.getType(),
                0,
                entity.getDeltaMovement(),
                entity.getYHeadRot()
        ));

        packets.addAll(updateMetaPackets());

        return packets;
    }

    protected Packet<?> hidePacket() {
        return new ClientboundRemoveEntitiesPacket(entity.getId());
    }

    protected List<Packet<?>> updateMetaPackets() {
        List<SynchedEntityData.DataValue<?>> values = entity.getEntityData().packAll();
        return new ArrayList<>(Arrays.asList(
                new ClientboundSetEntityDataPacket(entity.getId(), values),
                new ClientboundTeleportEntityPacket(
                        entity.getId(),
                        new PositionMoveRotation(
                                entity.position(),
                                entity.getDeltaMovement(),
                                entity.getYRot(),
                                entity.getXRot()
                        ),
                        EnumSet.noneOf(Relative.class),
                        entity.onGround()
                )
        ));
    }


    @SuppressWarnings("unchecked")
    protected static <I> I wrapWithProxy(AbstractFakeEntity<?> fakeEntity, I delegate, Class<?>... extraInterfaces)
    {
        Set<Class<?>> interfaces = new HashSet<>();
        Class<?> current = delegate.getClass();

        while (current != null)
        {
            interfaces.addAll(Arrays.asList(current.getInterfaces()));
            current = current.getSuperclass();
        }

        interfaces.addAll(Arrays.asList(extraInterfaces));

        return (I) Proxy.newProxyInstance(
                delegate.getClass().getClassLoader(),
                interfaces.toArray(new Class[0]),
                (proxy, method, args) -> {
                    try {
                        Object result = method.invoke(delegate, args == null ? new Object[0] : args);
                        fakeEntity.update();
                        return result;
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }

    @Override
    public @NotNull Location getLocation() {
        return getHandle().getLocation();
    }

    @Contract("null -> null; !null -> !null")
    @Override
    public @Nullable Location getLocation(@Nullable Location loc) {
        return getHandle().getLocation(loc);
    }

    @Override
    public void setVelocity(@NotNull Vector velocity) {
        getHandle().setVelocity(velocity);
    }

    @Override
    public @NotNull Vector getVelocity() {
        return getHandle().getVelocity();
    }

    @Override
    public double getHeight() {
        return getHandle().getHeight();
    }

    @Override
    public double getWidth() {
        return getHandle().getWidth();
    }

    @Override
    public @NotNull BoundingBox getBoundingBox() {
        return getHandle().getBoundingBox();
    }

    @Override
    public boolean isOnGround() {
        return getHandle().isOnGround();
    }

    @Override
    public boolean isInWater() {
        return getHandle().isInWater();
    }

    @Override
    public @NotNull World getWorld() {
        return getHandle().getWorld();
    }

    @Override
    public void setRotation(float yaw, float pitch) {
        getHandle().setRotation(yaw, pitch);
    }

    @Override
    public boolean teleport(@NotNull Location location, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        return getHandle().teleport(location, teleportFlags);
    }

    @Override
    public boolean teleport(@NotNull Location location, PlayerTeleportEvent.@NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        return getHandle().teleport(location, cause, teleportFlags);
    }

    @Override
    public void lookAt(double x, double y, double z, @NotNull LookAnchor entityAnchor) {
        getHandle().lookAt(x, y, z, entityAnchor);
    }

    @Override
    public void lookAt(@NotNull Position position, @NotNull LookAnchor entityAnchor) {
        getHandle().lookAt(position, entityAnchor);
    }

    @Override
    public boolean teleport(@NotNull Location location) {
        return getHandle().teleport(location);
    }

    @Override
    public boolean teleport(@NotNull Location location, PlayerTeleportEvent.@NotNull TeleportCause cause) {
        return getHandle().teleport(location, cause);
    }

    @Override
    public boolean teleport(@NotNull org.bukkit.entity.Entity destination) {
        return getHandle().teleport(destination);
    }

    @Override
    public boolean teleport(@NotNull org.bukkit.entity.Entity destination, PlayerTeleportEvent.@NotNull TeleportCause cause) {
        return getHandle().teleport(destination, cause);
    }

    @Override
    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc) {
        return getHandle().teleportAsync(loc);
    }

    @Override
    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, PlayerTeleportEvent.@NotNull TeleportCause cause) {
        return getHandle().teleportAsync(loc, cause);
    }

    @Override
    public @NotNull CompletableFuture<Boolean> teleportAsync(@NotNull Location loc, PlayerTeleportEvent.@NotNull TeleportCause cause, @NotNull TeleportFlag @NotNull ... teleportFlags) {
        return getHandle().teleportAsync(loc, cause, teleportFlags);
    }

    @Override
    public @NotNull List<org.bukkit.entity.Entity> getNearbyEntities(double x, double y, double z) {
        return getHandle().getNearbyEntities(x, y, z);
    }

    @Override
    public int getEntityId() {
        return getHandle().getEntityId();
    }

    @Override
    public int getFireTicks() {
        return getHandle().getFireTicks();
    }

    @Override
    public int getMaxFireTicks() {
        return getHandle().getMaxFireTicks();
    }

    @Override
    public void setFireTicks(int ticks) {
        getHandle().setFireTicks(ticks);
    }

    @Override
    public void setVisualFire(boolean fire) {
        getHandle().setVisualFire(fire);
    }

    @Override
    public boolean isVisualFire() {
        return getHandle().isVisualFire();
    }

    @Override
    public int getFreezeTicks() {
        return getHandle().getFreezeTicks();
    }

    @Override
    public int getMaxFreezeTicks() {
        return getHandle().getMaxFreezeTicks();
    }

    @Override
    public void setFreezeTicks(int ticks) {
        getHandle().setFreezeTicks(ticks);
    }

    @Override
    public boolean isFrozen() {
        return getHandle().isFrozen();
    }

    @Override
    public void setInvisible(boolean invisible) {
        getHandle().setInvisible(invisible);
    }

    @Override
    public boolean isInvisible() {
        return getHandle().isInvisible();
    }

    @Override
    public void setNoPhysics(boolean noPhysics) {
        getHandle().setNoPhysics(noPhysics);
    }

    @Override
    public boolean hasNoPhysics() {
        return getHandle().hasNoPhysics();
    }

    @Override
    public boolean isFreezeTickingLocked() {
        return getHandle().isFreezeTickingLocked();
    }

    @Override
    public void lockFreezeTicks(boolean locked) {
        getHandle().lockFreezeTicks(locked);
    }

    @Override
    public void remove() {
        getHandle().remove();
    }

    @Override
    public boolean isDead() {
        return getHandle().isDead();
    }

    @Override
    public boolean isValid() {
        return getHandle().isValid();
    }

    @Override
    public @NotNull Server getServer() {
        return getHandle().getServer();
    }

    @Override
    public boolean isPersistent() {
        return getHandle().isPersistent();
    }

    @Override
    public void setPersistent(boolean persistent) {
        getHandle().setPersistent(persistent);
    }

    @Deprecated(since = "1.11.2")
    @Override
    public @Nullable org.bukkit.entity.Entity getPassenger() {
        return getHandle().getPassenger();
    }

    @Deprecated(since = "1.11.2")
    @Override
    public boolean setPassenger(@NotNull org.bukkit.entity.Entity passenger) {
        return getHandle().setPassenger(passenger);
    }

    @Override
    public @NotNull List<org.bukkit.entity.Entity> getPassengers() {
        return getHandle().getPassengers();
    }

    @Override
    public boolean addPassenger(@NotNull org.bukkit.entity.Entity passenger) {
        return getHandle().addPassenger(passenger);
    }

    @Override
    public boolean removePassenger(@NotNull org.bukkit.entity.Entity passenger) {
        return getHandle().removePassenger(passenger);
    }

    @Override
    public boolean isEmpty() {
        return getHandle().isEmpty();
    }

    @Override
    public boolean eject() {
        return getHandle().eject();
    }

    @Override
    public float getFallDistance() {
        return getHandle().getFallDistance();
    }

    @Override
    public void setFallDistance(float distance) {
        getHandle().setFallDistance(distance);
    }

    @Deprecated(since = "1.20.4", forRemoval = true)
    @Override
    public void setLastDamageCause(@Nullable EntityDamageEvent event) {
        getHandle().setLastDamageCause(event);
    }

    @Override
    public @Nullable EntityDamageEvent getLastDamageCause() {
        return getHandle().getLastDamageCause();
    }

    @Override
    public @NotNull UUID getUniqueId() {
        return getHandle().getUniqueId();
    }

    @Override
    public int getTicksLived() {
        return getHandle().getTicksLived();
    }

    @Override
    public void setTicksLived(int value) {
        getHandle().setTicksLived(value);
    }

    @Override
    public void playEffect(@NotNull EntityEffect effect) {
        getHandle().playEffect(effect);
    }

    @Override
    public org.bukkit.entity.@NotNull EntityType getType() {
        return getHandle().getType();
    }

    @Override
    public @NotNull Sound getSwimSound() {
        return getHandle().getSwimSound();
    }

    @Override
    public @NotNull Sound getSwimSplashSound() {
        return getHandle().getSwimSplashSound();
    }

    @Override
    public @NotNull Sound getSwimHighSpeedSplashSound() {
        return getHandle().getSwimHighSpeedSplashSound();
    }

    @Override
    public boolean isInsideVehicle() {
        return getHandle().isInsideVehicle();
    }

    @Override
    public boolean leaveVehicle() {
        return getHandle().leaveVehicle();
    }

    @Override
    public @Nullable org.bukkit.entity.Entity getVehicle() {
        return getHandle().getVehicle();
    }

    @Override
    public void setCustomNameVisible(boolean flag) {
        getHandle().setCustomNameVisible(flag);
    }

    @Override
    public boolean isCustomNameVisible() {
        return getHandle().isCustomNameVisible();
    }

    @Override
    public void setVisibleByDefault(boolean visible) {
        getHandle().setVisibleByDefault(visible);
    }

    @Override
    public boolean isVisibleByDefault() {
        return getHandle().isVisibleByDefault();
    }

    @Override
    public @NotNull Set<Player> getTrackedBy() {
        return getHandle().getTrackedBy();
    }

    @Override
    public void setGlowing(boolean flag) {
        getHandle().setGlowing(flag);
    }

    @Override
    public boolean isGlowing() {
        return getHandle().isGlowing();
    }

    @Override
    public void setInvulnerable(boolean flag) {
        getHandle().setInvulnerable(flag);
    }

    @Override
    public boolean isInvulnerable() {
        return getHandle().isInvulnerable();
    }

    @Override
    public boolean isSilent() {
        return getHandle().isSilent();
    }

    @Override
    public void setSilent(boolean flag) {
        getHandle().setSilent(flag);
    }

    @Override
    public boolean hasGravity() {
        return getHandle().hasGravity();
    }

    @Override
    public void setGravity(boolean gravity) {
        getHandle().setGravity(gravity);
    }

    @Override
    public int getPortalCooldown() {
        return getHandle().getPortalCooldown();
    }

    @Override
    public void setPortalCooldown(int cooldown) {
        getHandle().setPortalCooldown(cooldown);
    }

    @Override
    public @NotNull Set<String> getScoreboardTags() {
        return getHandle().getScoreboardTags();
    }

    @Override
    public boolean addScoreboardTag(@NotNull String tag) {
        return getHandle().addScoreboardTag(tag);
    }

    @Override
    public boolean removeScoreboardTag(@NotNull String tag) {
        return getHandle().removeScoreboardTag(tag);
    }

    @Override
    public @NotNull PistonMoveReaction getPistonMoveReaction() {
        return getHandle().getPistonMoveReaction();
    }

    @Override
    public @NotNull BlockFace getFacing() {
        return getHandle().getFacing();
    }

    @Override
    public org.bukkit.entity.@NotNull Pose getPose() {
        return getHandle().getPose();
    }

    @Override
    public boolean isSneaking() {
        return getHandle().isSneaking();
    }

    @Override
    public void setSneaking(boolean sneak) {
        getHandle().setSneaking(sneak);
    }

    @Override
    public void setPose(org.bukkit.entity.@NotNull Pose pose) {
        getHandle().setPose(pose);
    }

    @Override
    public void setPose(org.bukkit.entity.@NotNull Pose pose, boolean fixed) {
        getHandle().setPose(pose, fixed);
    }

    @Override
    public boolean hasFixedPose() {
        return getHandle().hasFixedPose();
    }

    @Override
    public @NotNull SpawnCategory getSpawnCategory() {
        return getHandle().getSpawnCategory();
    }

    @Override
    public boolean isInWorld() {
        return getHandle().isInWorld();
    }

    @ApiStatus.Experimental
    @Override
    public @Nullable String getAsString() {
        return getHandle().getAsString();
    }

    @ApiStatus.Experimental
    @Override
    public @Nullable EntitySnapshot createSnapshot() {
        return getHandle().createSnapshot();
    }

    @ApiStatus.Experimental
    @Override
    public @NotNull org.bukkit.entity.Entity copy() {
        return getHandle().copy();
    }

    @ApiStatus.Experimental
    @Override
    public @NotNull org.bukkit.entity.Entity copy(@NotNull Location to) {
        return getHandle().copy(to);
    }

    @Override
    public @NotNull Spigot spigot() {
        return getHandle().spigot();
    }

    @Override
    public @NotNull Component teamDisplayName() {
        return getHandle().teamDisplayName();
    }

    @Override
    public @NotNull HoverEvent<HoverEvent.ShowEntity> asHoverEvent(@NotNull UnaryOperator<HoverEvent.ShowEntity> op) {
        return getHandle().asHoverEvent(op);
    }

    @Override
    public @Nullable Location getOrigin() {
        return getHandle().getOrigin();
    }

    @Override
    public boolean fromMobSpawner() {
        return getHandle().fromMobSpawner();
    }

    @Override
    public @NotNull Chunk getChunk() {
        return getHandle().getChunk();
    }

    @Override
    public CreatureSpawnEvent.@NotNull SpawnReason getEntitySpawnReason() {
        return getHandle().getEntitySpawnReason();
    }

    @Override
    public boolean isUnderWater() {
        return getHandle().isUnderWater();
    }

    @Override
    public boolean isInRain() {
        return getHandle().isInRain();
    }

    @Override
    public boolean isInBubbleColumn() {
        return getHandle().isInBubbleColumn();
    }

    @Override
    public boolean isInWaterOrRain() {
        return getHandle().isInWaterOrRain();
    }

    @Override
    public boolean isInWaterOrBubbleColumn() {
        return getHandle().isInWaterOrBubbleColumn();
    }

    @Override
    public boolean isInWaterOrRainOrBubbleColumn() {
        return getHandle().isInWaterOrRainOrBubbleColumn();
    }

    @Override
    public boolean isInLava() {
        return getHandle().isInLava();
    }

    @Override
    public boolean isTicking() {
        return getHandle().isTicking();
    }

    @Deprecated
    @Override
    public @NotNull Set<Player> getTrackedPlayers() {
        return getHandle().getTrackedPlayers();
    }

    @Override
    public boolean spawnAt(@NotNull Location location) {
        return getHandle().spawnAt(location);
    }

    @Override
    public boolean spawnAt(@NotNull Location location, CreatureSpawnEvent.@NotNull SpawnReason reason) {
        return getHandle().spawnAt(location, reason);
    }

    @Override
    public boolean isInPowderedSnow() {
        return getHandle().isInPowderedSnow();
    }

    @Override
    public double getX() {
        return getHandle().getX();
    }

    @Override
    public double getY() {
        return getHandle().getY();
    }

    @Override
    public double getZ() {
        return getHandle().getZ();
    }

    @Override
    public float getPitch() {
        return getHandle().getPitch();
    }

    @Override
    public float getYaw() {
        return getHandle().getYaw();
    }

    @Override
    public boolean collidesAt(@NotNull Location location) {
        return getHandle().collidesAt(location);
    }

    @Override
    public boolean wouldCollideUsing(@NotNull BoundingBox boundingBox) {
        return getHandle().wouldCollideUsing(boundingBox);
    }

    @Override
    public @NotNull EntityScheduler getScheduler() {
        return getHandle().getScheduler();
    }

    @Override
    public @NotNull String getScoreboardEntryName() {
        return getHandle().getScoreboardEntryName();
    }

    @Override
    public void broadcastHurtAnimation(@NotNull Collection<Player> players) {
        getHandle().broadcastHurtAnimation(players);
    }

    @Override
    public void setMetadata(@NotNull String metadataKey, @NotNull MetadataValue newMetadataValue) {
        getHandle().setMetadata(metadataKey, newMetadataValue);
    }

    @Override
    public @NotNull List<MetadataValue> getMetadata(@NotNull String metadataKey) {
        return getHandle().getMetadata(metadataKey);
    }

    @Override
    public boolean hasMetadata(@NotNull String metadataKey) {
        return getHandle().hasMetadata(metadataKey);
    }

    @Override
    public void removeMetadata(@NotNull String metadataKey, @NotNull Plugin owningPlugin) {
        getHandle().removeMetadata(metadataKey, owningPlugin);
    }

    @ApiStatus.Obsolete
    @Override
    public void sendMessage(@NotNull String message) {
        getHandle().sendMessage(message);
    }

    @ApiStatus.Obsolete
    @Override
    public void sendMessage(@NotNull String... messages) {
        getHandle().sendMessage(messages);
    }

    @Deprecated
    @Override
    public void sendMessage(@Nullable UUID sender, @NotNull String message) {
        getHandle().sendMessage(sender, message);
    }

    @Deprecated
    @Override
    public void sendMessage(@Nullable UUID sender, @NotNull String... messages) {
        getHandle().sendMessage(sender, messages);
    }

    @Override
    public @NotNull String getName() {
        return getHandle().getName();
    }

    @Override
    public @NotNull Component name() {
        return getHandle().name();
    }

    @Override
    public void sendMessage(@NotNull Identity identity, @NotNull Component message, @NotNull MessageType type) {
        getHandle().sendMessage(identity, message, type);
    }

    @Override
    public void sendRichMessage(@NotNull String message) {
        getHandle().sendRichMessage(message);
    }

    @Override
    public void sendRichMessage(@NotNull String message, @NotNull TagResolver... resolvers) {
        getHandle().sendRichMessage(message, resolvers);
    }

    @Override
    public void sendPlainMessage(@NotNull String message) {
        getHandle().sendPlainMessage(message);
    }

    @Deprecated
    @Override
    public void sendMessage(@NotNull BaseComponent component) {
        getHandle().sendMessage(component);
    }

    @Deprecated
    @Override
    public void sendMessage(@NotNull BaseComponent... components) {
        getHandle().sendMessage(components);
    }

    @Override
    public boolean isPermissionSet(@NotNull String name) {
        return getHandle().isPermissionSet(name);
    }

    @Override
    public boolean isPermissionSet(@NotNull Permission perm) {
        return getHandle().isPermissionSet(perm);
    }

    @Override
    public boolean hasPermission(@NotNull String name) {
        return getHandle().hasPermission(name);
    }

    @Override
    public boolean hasPermission(@NotNull Permission perm) {
        return getHandle().hasPermission(perm);
    }

    @Override
    public @NotNull PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value) {
        return getHandle().addAttachment(plugin, name, value);
    }

    @Override
    public @NotNull PermissionAttachment addAttachment(@NotNull Plugin plugin) {
        return getHandle().addAttachment(plugin);
    }

    @Override
    public @Nullable PermissionAttachment addAttachment(@NotNull Plugin plugin, @NotNull String name, boolean value, int ticks) {
        return getHandle().addAttachment(plugin, name, value, ticks);
    }

    @Override
    public @Nullable PermissionAttachment addAttachment(@NotNull Plugin plugin, int ticks) {
        return getHandle().addAttachment(plugin, ticks);
    }

    @Override
    public void removeAttachment(@NotNull PermissionAttachment attachment) {
        getHandle().removeAttachment(attachment);
    }

    @Override
    public void recalculatePermissions() {
        getHandle().recalculatePermissions();
    }

    @Override
    public @NotNull Set<PermissionAttachmentInfo> getEffectivePermissions() {
        return getHandle().getEffectivePermissions();
    }

    @Override
    public @NotNull TriState permissionValue(@NotNull Permission permission) {
        return getHandle().permissionValue(permission);
    }

    @Override
    public @NotNull TriState permissionValue(@NotNull String permission) {
        return getHandle().permissionValue(permission);
    }

    @Override
    public boolean isOp() {
        return getHandle().isOp();
    }

    @Override
    public void setOp(boolean value) {
        getHandle().setOp(value);
    }

    @Override
    public @Nullable Component customName() {
        return getHandle().customName();
    }

    @Override
    public void customName(@Nullable Component customName) {
        getHandle().customName(customName);
    }

    @Deprecated
    @Override
    public @Nullable String getCustomName() {
        return getHandle().getCustomName();
    }

    @Deprecated
    @Override
    public void setCustomName(@Nullable String name) {
        getHandle().setCustomName(name);
    }

    @Override
    public @NotNull PersistentDataContainer getPersistentDataContainer() {
        return getHandle().getPersistentDataContainer();
    }

    @Override
    public void setVisualFire(@NotNull TriState fire) {
        getHandle().setVisualFire(fire);
    }

    @Override
    public @NotNull TriState getVisualFire() {
        return getHandle().getVisualFire();
    }

    @Override
    public @NotNull ItemStack getPickItemStack() {
        return getHandle().getPickItemStack();
    }

    @Override
    public boolean isTrackedBy(@NotNull Player player) {
        return getHandle().isTrackedBy(player);
    }

    @Override
    public <T> @Nullable T getData(DataComponentType.@NotNull Valued<T> type) {
        return getHandle().getData(type);
    }

    @Override
    public <T> @Nullable T getDataOrDefault(DataComponentType.@NotNull Valued<? extends T> type, @Nullable T fallback) {
        return getHandle().getDataOrDefault(type, fallback);
    }

    @Override
    public boolean hasData(@NotNull DataComponentType type) {
        return getHandle().hasData(type);
    }
}
