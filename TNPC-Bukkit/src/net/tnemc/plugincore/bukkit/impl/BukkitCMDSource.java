package net.tnemc.plugincore.bukkit.impl;

import net.kyori.adventure.text.Component;
import net.tnemc.plugincore.api.command.CommandSource;
import net.tnemc.plugincore.api.server.player.PlayerProvider;
import revxrsal.commands.bukkit.actor.BukkitCommandActor;

import java.util.Objects;
import java.util.Optional;

/** Bukkit command actor adapter. */
public final class BukkitCMDSource implements CommandSource<BukkitCommandActor> {
  private final BukkitCommandActor actor;
  private final PlayerProvider player;

  public BukkitCMDSource(final BukkitCommandActor actor) {
    this.actor = Objects.requireNonNull(actor, "actor");
    this.player = actor.isPlayer() && actor.asPlayer() != null
        ? BukkitPluginCore.instance().context().server().initializePlayer(actor.asPlayer())
        : null;
  }

  @Override public String name() { return actor.sender().getName(); }
  @Override public boolean isPlayer() { return player != null; }
  @Override public Optional<PlayerProvider> player() { return Optional.ofNullable(player); }
  @Override public boolean hasPermission(final String permission) { return actor.sender().hasPermission(permission); }
  @Override public void message(final String message) { actor.sender().sendMessage(Component.text(message)); }
  @Override public BukkitCommandActor actor() { return actor; }
}
