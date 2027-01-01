package net.tnemc.plugincore.sponge.impl;

import net.kyori.adventure.key.Key;
import net.tnemc.plugincore.core.channel.ChannelMessageManager;
import net.tnemc.plugincore.api.proxy.ProxyProvider;
import net.tnemc.plugincore.sponge.SpongePluginCore;
import org.spongepowered.api.Sponge;
import org.spongepowered.api.network.channel.raw.RawDataChannel;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** Sponge raw-channel adapter for verified plugin messages. */
public final class SpongeProxyProvider implements ProxyProvider {

  private final Map<String, RawDataChannel> channels = new ConcurrentHashMap<>();
  private volatile ChannelMessageManager manager;

  public void channelManager(final ChannelMessageManager manager) {
    this.manager = Objects.requireNonNull(manager, "manager");
  }

  @Override
  public void registerChannel(final String channel) {
    final ChannelMessageManager messageManager = manager;
    if (messageManager == null) {
      throw new IllegalStateException("A ChannelMessageManager must be attached before channel registration.");
    }

    final Key key = Key.key(channel);
    final RawDataChannel raw = Sponge.game().channelManager()
        .ofType(SpongePluginCore.key(channel), RawDataChannel.class);
    raw.play().addHandler((data, connection) -> {
      final byte[] payload = new byte[data.available()];
      data.readBytes(payload);
      messageManager.handle(key, payload);
    });
    channels.put(channel, raw);
  }

  @Override
  public void send(final String channel, final byte[] bytes) {
    final RawDataChannel raw = channels.get(channel);
    if (raw == null) {
      throw new IllegalArgumentException("Channel is not registered: " + channel);
    }
    raw.play().sendToAllPlayers(buffer -> buffer.writeBytes(bytes));
  }
}
