package net.tnemc.plugincore.bukkit.impl;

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
import net.tnemc.item.bukkit.BukkitCalculationsProvider;
import net.tnemc.item.bukkit.BukkitItemStack;
import net.tnemc.plugincore.bukkit.BukkitPluginCore;
import net.tnemc.plugincore.bukkit.hook.PAPIParser;
import net.tnemc.plugincore.bukkit.impl.scheduler.BukkitScheduler;
import net.tnemc.plugincore.api.command.CommandSource;
import net.tnemc.plugincore.api.server.player.PlayerProvider;
import net.tnemc.plugincore.api.proxy.ProxyProvider;
import net.tnemc.plugincore.api.server.ServerConnector;
import net.tnemc.plugincore.api.server.world.WorldProvider;
import net.tnemc.plugincore.api.scheduler.SchedulerProvider;
import net.tnemc.plugincore.core.channel.ChannelMessageManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;
import revxrsal.commands.command.CommandActor;

import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * BukkitServerProvider
 *
 * @author creatorfromhell
 * @since 0.1.2.0
 */
public class BukkitServerProvider implements ServerConnector {

  private final Map<UUID, org.bukkit.profile.PlayerProfile> customProfiles = new ConcurrentHashMap<>();

  protected final BukkitCalculationsProvider calc = new BukkitCalculationsProvider();
  protected final BukkitProxyProvider proxy = new BukkitProxyProvider();

  protected final BukkitScheduler scheduler;

  protected String world = null;

  public BukkitServerProvider() {

    this.scheduler = new BukkitScheduler();
  }

  public BukkitServerProvider(final BukkitScheduler scheduler) {

    this.scheduler = scheduler;
  }

  public void setDefaultWorld(final String world) {

    this.world = world;
  }

  /** Attaches the authenticated message router before plugin channels are registered. */
  public void channelManager(final ChannelMessageManager manager) {
    proxy.channelManager(manager);
  }

  @Override
  public String name() {

    return "bukkit";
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

    return Optional.of(new BukkitWorldProvider(worldObj));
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

    final Optional<PlayerProvider> playerOpt = BukkitPluginCore.instance().context().server().findPlayer(player);
    if(Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI") && playerOpt.isPresent()
       && playerOpt.get() instanceof final BukkitPlayerProvider bukkitPlayer) {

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

    return new BukkitCMDSource((BukkitCommandActor)actor);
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

    return Optional.of(BukkitPlayerProvider.find(identifier.toString()));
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
      return new BukkitPlayerProvider(playerObj);
    }
    throw new IllegalArgumentException("Unsupported Bukkit player type: " + player.getClass().getName());
  }

  /**
   * Creates a custom texture for a specific UUID.
   *
   * @param identifier The UUID to create the custom texture for.
   * @param username   The username of the profile for which the custom texture is being created.
   * @param texture    The custom texture data to apply to the profile.
   * @throws IllegalArgumentException if the encoded texture does not contain a valid skin URL.
   */
  @Override
  public void createCustomTexture(final UUID identifier, final String username, final String texture) {
    final UUID playerId = java.util.Objects.requireNonNull(identifier, "identifier");
    final String playerName = java.util.Objects.requireNonNull(username, "username");
    final String textureValue = java.util.Objects.requireNonNull(texture, "texture");
    final URL skinUrl = skinUrl(textureValue);
    final org.bukkit.profile.PlayerProfile profile =
        Bukkit.createPlayerProfile(playerId, playerName);
    final org.bukkit.profile.PlayerTextures textures = profile.getTextures();
    textures.setSkin(skinUrl);
    profile.setTextures(textures);
    customProfiles.put(playerId, profile);
  }

  /**
   * Returns the cached custom profile created for the supplied player identifier.
   *
   * @param identifier The UUID associated with the custom profile.
   * @return The cached profile, or an empty optional when no profile has been created.
   */
  public Optional<org.bukkit.profile.PlayerProfile> customProfile(final UUID identifier) {
    return Optional.ofNullable(customProfiles.get(identifier));
  }

  /**
   * Decodes the texture payload and extracts its skin URL.
   *
   * @param encodedTexture The Base64-encoded texture property value.
   * @return The URL declared by the skin texture payload.
   * @throws IllegalArgumentException if the payload is malformed or has no skin URL.
   */
  private URL skinUrl(final String encodedTexture) {
    try {
      final String json =
          new String(Base64.getDecoder().decode(encodedTexture), StandardCharsets.UTF_8);
      final Object parsed = new org.json.simple.parser.JSONParser().parse(json);
      if (parsed instanceof final org.json.simple.JSONObject root
          && root.get("textures") instanceof final org.json.simple.JSONObject textureData
          && textureData.get("SKIN") instanceof final org.json.simple.JSONObject skin
          && skin.get("url") instanceof final String url) {
        return new URL(url);
      }
    } catch (final Exception exception) {
      throw new IllegalArgumentException("Invalid encoded custom texture.", exception);
    }
    throw new IllegalArgumentException("Encoded custom texture does not contain a skin URL.");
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

    return new BukkitItemStack();
  }

  @Override
  public void saveResource(final String path, final boolean replace) {

    BukkitPluginCore.instance().getPlugin().saveResource(path, replace);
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

    return BukkitPluginCore.instance().getPlugin().getResource(filename);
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
  public BukkitCalculationsProvider calculations() {

    return calc;
  }
}
