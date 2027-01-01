package net.tnemc.plugincore.sponge.impl;

import net.kyori.adventure.text.Component;
import net.tnemc.plugincore.api.command.CommandSource;
import net.tnemc.plugincore.api.server.player.PlayerProvider;
import net.tnemc.plugincore.sponge.SpongePluginCore;
import revxrsal.commands.sponge.actor.SpongeCommandActor;

import java.util.Objects;
import java.util.Optional;

/** Sponge command actor adapter. */
public final class SpongeCMDSource implements CommandSource<SpongeCommandActor> {
  private final SpongeCommandActor actor;
  private final PlayerProvider player;

  public SpongeCMDSource(final SpongeCommandActor actor) {
    this.actor = Objects.requireNonNull(actor, "actor");
    this.player = actor.isPlayer() && actor.asPlayer() != null
        ? new SpongePlayerProvider(actor.asPlayer().user(), SpongePluginCore.instance().getContainer())
        : null;
  }

  @Override public String name() { return actor.name(); }
  @Override public boolean isPlayer() { return player != null; }
  @Override public Optional<PlayerProvider> player() { return Optional.ofNullable(player); }
  @Override public boolean hasPermission(final String permission) { return actor.hasPermission(permission); }
  @Override public void message(final String message) {
    actor.cause().audience().sendMessage(Component.text(message));
  }
  @Override public SpongeCommandActor actor() { return actor; }
}
