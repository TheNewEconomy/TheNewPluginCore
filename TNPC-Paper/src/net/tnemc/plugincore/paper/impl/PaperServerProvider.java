package net.tnemc.plugincore.paper.impl;

/*
 * The New Plugin Core
 * Copyright (C) 2022 - 2024 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import net.tnemc.item.AbstractItemStack;
import net.tnemc.item.paper.PaperCalculationsProvider;
import net.tnemc.item.paper.PaperItemStack;
import net.tnemc.plugincore.api.command.CommandSource;
import net.tnemc.plugincore.api.server.player.PlayerProvider;
import net.tnemc.plugincore.api.proxy.ProxyProvider;
import net.tnemc.plugincore.api.server.ServerConnector;
import net.tnemc.plugincore.api.server.world.WorldProvider;
import net.tnemc.plugincore.api.scheduler.SchedulerProvider;
import net.tnemc.plugincore.core.channel.ChannelMessageManager;
import net.tnemc.plugincore.paper.PaperPluginCore;
import net.tnemc.plugincore.paper.hook.PAPIParser;
import net.tnemc.plugincore.paper.impl.scheduler.PaperScheduler;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.command.CommandActor;

import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * BukkitServerProvider
 *
 * @author creatorfromhell
 * @since 0.1.2.0
 */
public class PaperServerProvider implements ServerConnector, Listener {

  protected final PaperProxyProvider proxy = new PaperProxyProvider();
  protected final PaperScheduler scheduler;
  protected PaperCalculationsProvider calc;
  protected String world = null;
  private final Map<UUID, com.destroystokyo.paper.profile.PlayerProfile> customProfiles =
      new ConcurrentHashMap<>();
  private JavaPlugin plugin;
  private boolean listenerRegistered;

  public PaperServerProvider() {

    this(new PaperCalculationsProvider());
  }

  public PaperServerProvider(final PaperCalculationsProvider calc) {

    this.calc = calc;
    this.scheduler = new PaperScheduler();
  }

  public PaperServerProvider(final PaperScheduler scheduler) {

    this.scheduler = scheduler;
  }

  public void setDefaultWorld(final String world) {

    this.world = world;
  }

  /** Registers the profile listener once the consuming plugin is enabled. */
  public synchronized void attach(final JavaPlugin plugin) {
    final JavaPlugin owner = java.util.Objects.requireNonNull(plugin, "plugin");
    if(listenerRegistered) {
      if(this.plugin != owner) {
        throw new IllegalStateException("PaperServerProvider is already attached to another plugin.");
      }
      return;
    }
    this.plugin = owner;
    Bukkit.getPluginManager().registerEvents(this, owner);
    listenerRegistered = true;
  }

  /** Applies a cached custom profile to players as they finish logging in. */
  @EventHandler
  public void onAsyncPlayerPreLogin(final AsyncPlayerPreLoginEvent event) {
    final com.destroystokyo.paper.profile.PlayerProfile profile =
        customProfiles.get(event.getUniqueId());
    if(profile != null) {
      event.setPlayerProfile(profile);
    }
  }

  /** Removes this provider's listener and in-memory profile overrides during shutdown. */
  public synchronized void detach() {
    if(listenerRegistered) {
      org.bukkit.event.HandlerList.unregisterAll(this);
      listenerRegistered = false;
    }
    customProfiles.clear();
    plugin = null;
  }

  /** Attaches the authenticated message router before plugin channels are registered. */
  public void channelManager(final ChannelMessageManager manager) {
    proxy.channelManager(manager);
  }

  @Override
  public String name() {

    return "paper";
  }

  /**
   * Finds a WorldProvider object based on the provided world name.
   *
   * @param world The name of the world to search for.
   *
   * @return An Optional containing the located WorldProvider object if found, or an empty Optional
   * otherwise.
   */
  @Override
  public Optional<WorldProvider> findWorld(final String world) {

    final World worldObj = Bukkit.getWorld(world);
    if(worldObj == null) {
      return Optional.empty();
    }

    return Optional.of(new PaperWorldProvider(worldObj));
  }

  /**
   * Used to replace placeholders from a string.
   *
   * @param player  The player to use for the placeholder replacement.
   * @param message The message to replace placeholders in.
   *
   * @return The string after placeholders have been replaced.
   */
  @Override
  public String replacePlaceholder(final UUID player, final String message) {

    if(player == null) return message;

    final Optional<PlayerProvider> playerOpt = PaperPluginCore.instance().context().server().findPlayer(player);
    if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI") && playerOpt.isPresent()
       && playerOpt.get() instanceof final PaperPlayerProvider bukkitPlayer) {

      return PAPIParser.parse(bukkitPlayer, message);
    }
    return message;
  }

  /**
   * The proxy provider to use for this implementation.
   *
   * @return The proxy provider to use for this implementation.
   */
  @Override
  public ProxyProvider proxy() {

    return proxy;
  }

  /**
   * Used to convert a {@link CommandActor} to the current API command source.
   *
   * @param actor The command actor.
   *
   * @return The command source for this actor.
   */
  public CommandSource<?> source(@NotNull final CommandActor actor) {

    return new PaperCMDSource((BukkitCommandActor)actor);
  }

  /**
   * Retrieves a set of online player names.
   *
   * @return Set of online player names.
   */
  @Override
  public Set<String> onlinePlayersList() {

    return Bukkit.getOnlinePlayers().stream()
            .map(Player::getName)
            .collect(Collectors.toSet());
  }

  /**
   * Used to get the amount of online players.
   *
   * @return The amount of online players.
   */
  @Override
  public int onlinePlayers() {

    return Bukkit.getOnlinePlayers().size();
  }

  /**
   * Attempts to find a {@link PlayerProvider player} based on an {@link UUID identifier}.
   *
   * @param identifier The identifier
   *
   * @return An Optional containing the located {@link PlayerProvider player}, or an empty Optional
   * if no player is located.
   */
  @Override
  public Optional<PlayerProvider> findPlayer(@NotNull final UUID identifier) {

    return Optional.of(PaperPlayerProvider.find(identifier.toString()));
  }

  /**
   * This is used to return an instance of an {@link PlayerProvider player} based on the provided
   * instance's player object.
   *
   * @param player The instance of the player.
   *
   * @return The initialized {@link PlayerProvider player object}.
   */
  @Override
  public PlayerProvider initializePlayer(@NotNull final Object player) {

    if(player instanceof final Player playerObj) {
      return new PaperPlayerProvider(playerObj);
    }
    throw new IllegalArgumentException("Unsupported Paper player type: " + player.getClass().getName());
  }

  /**
   * Creates a custom texture for a specific UUID.
   *
   * @param identifier The UUID to create the custom texture for.
   * @param username   The username of the profile for which the custom texture is being created.
   * @param texture    The custom texture data to apply to the profile.
   * @throws IllegalStateException if this provider has not been attached to its plugin
   */
  @Override
  public void createCustomTexture(final UUID identifier, final String username, final String texture) {
    final UUID playerId = java.util.Objects.requireNonNull(identifier, "identifier");
    final String playerName = java.util.Objects.requireNonNull(username, "username");
    final String textureValue = java.util.Objects.requireNonNull(texture, "texture");
    final JavaPlugin owner = plugin;
    if(owner == null) {
      throw new IllegalStateException("PaperServerProvider must be attached before setting textures.");
    }

    final com.destroystokyo.paper.profile.PlayerProfile profile =
        Bukkit.createProfile(playerId, playerName);
    profile.setProperty(new com.destroystokyo.paper.profile.ProfileProperty("textures", textureValue));
    customProfiles.put(playerId, profile);

    if(Bukkit.isPrimaryThread()) {
      applyToOnlinePlayer(playerId, profile);
    } else {
      Bukkit.getScheduler().runTask(owner, () -> applyToOnlinePlayer(playerId, profile));
    }
  }

  private void applyToOnlinePlayer(
      final UUID identifier,
      final com.destroystokyo.paper.profile.PlayerProfile profile) {
    final Player onlinePlayer = Bukkit.getPlayer(identifier);
    if(onlinePlayer != null) {
      onlinePlayer.setPlayerProfile(profile);
    }
  }

  /**
   * Used to determine if this player has played on this server before.
   *
   * @param uuid The {@link UUID} that is associated with the player.
   *
   * @return True if the player has played on the server before, otherwise false.
   */
  @Override
  public boolean playedBefore(final UUID uuid) {

    final OfflinePlayer player = Bukkit.getOfflinePlayer(uuid);
    return player.hasPlayedBefore();
  }

  /**
   * Used to determine if a player with the specified username has played before.
   *
   * @param name The username to search for.
   *
   * @return True if someone with the specified username has played before, otherwise false.
   */
  @Override
  public boolean playedBefore(final String name) {

    final OfflinePlayer player = Bukkit.getOfflinePlayer(name);
    return player.hasPlayedBefore();
  }

  /**
   * Used to determine if a player with the specified username is online.
   *
   * @param name The username to search for.
   *
   * @return True if someone with the specified username is online.
   */
  @Override
  public boolean online(final String name) {

    try {

      final UUID id = UUID.fromString(name);
      return Bukkit.getPlayer(id) != null;
    } catch(final Exception ignore) {
      return Bukkit.getPlayer(name) != null;
    }
  }

  @Override
  public Optional<UUID> fromName(final String name) {

    for(final OfflinePlayer player : Bukkit.getServer().getOfflinePlayers()) {
      if(player.getName() == null) continue;
      if(player.getName().equalsIgnoreCase(name)) {
        return Optional.of(player.getUniqueId());
      }
    }
    return Optional.empty();
  }

  /**
   * Used to locate a username for a specific name. This could be called from either a primary or
   * secondary thread, and should not call back to the Mojang API ever.
   *
   * @param id The {@link UUID} to use for the search.
   *
   * @return An optional containing the name if exists, otherwise false.
   */
  @Override
  public Optional<String> fromID(final UUID id) {

    for(final OfflinePlayer player : Bukkit.getServer().getOfflinePlayers()) {
      if(player.getUniqueId().equals(id)) {
        return Optional.ofNullable(player.getName());
      }
    }
    return Optional.empty();
  }

  /**
   * Returns the name of the default world.
   *
   * @return The name of the default world.
   */
  @Override
  public String defaultWorld() {

    if(world == null) {
      world = Bukkit.getServer().getWorlds().get(0).getName();
    }
    return world;
    /*

    if(world == null) {

      final Properties props = new Properties();
      try {

        props.load(new FileInputStream(new File(".", "server.properties")));
      } catch(IOException ignore) {
      }
      world = props.getProperty("level-name");
    }
    return world;*/
  }

  /**
   * Determines if a plugin with the correlating name is currently installed.
   *
   * @param name The name to use for our check.
   *
   * @return True if a plugin with that name exists, otherwise false.
   */
  @Override
  public boolean pluginAvailable(final String name) {

    return Bukkit.getPluginManager().isPluginEnabled(name);
  }

  /**
   * Used to replace colour codes in a string.
   *
   * @param string The string to format.
   * @param strip  If true, the color codes are striped from the string.
   *
   * @return The formatted string.
   */
  @Override
  public String replaceColours(final String string, final boolean strip) {

    if(strip) {
      return ChatColor.stripColor(string);
    }
    return ChatColor.translateAlternateColorCodes('&', string);
  }

  @Override
  public AbstractItemStack<?> stackBuilder() {

    return new PaperItemStack();
  }

  @Override
  public void saveResource(final String path, final boolean replace) {

    PaperPluginCore.instance().getPlugin().saveResource(path, replace);
  }

  /**
   * Retrieves an input stream for the specified filename from the resources.
   *
   * @param filename The name of the file to retrieve from the resources. Cannot be null.
   *
   * @return An input stream for the specified file, or null if the file is not found in the
   * resources.
   */
  @Override
  public @Nullable InputStream getResource(@NotNull final String filename) {

    return PaperPluginCore.instance().getPlugin().getResource(filename);
  }

  /**
   * Provides this implementation's {@link SchedulerProvider scheduler}.
   *
   * @return The scheduler for this implementation.
   */
  @Override
  public SchedulerProvider<?> scheduler() {

    return scheduler;
  }

  @Override
  public PaperCalculationsProvider calculations() {

    return calc;
  }
}
