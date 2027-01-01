package net.tnemc.plugincore.bukkit.listener.server;

import net.kyori.adventure.key.Key;
import net.tnemc.plugincore.core.channel.ChannelMessageManager;
import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/** Routes Bukkit plugin messages into the current verified channel manager. */
public final class MessageChannelListener implements PluginMessageListener {
  private final ChannelMessageManager channels;

  public MessageChannelListener(final ChannelMessageManager channels) {
    this.channels = Objects.requireNonNull(channels, "channels");
  }

  @Override
  public void onPluginMessageReceived(
      @NotNull final String channel, @NotNull final Player player, final byte[] bytes) {
    channels.handle(Key.key(channel), bytes);
  }
}
