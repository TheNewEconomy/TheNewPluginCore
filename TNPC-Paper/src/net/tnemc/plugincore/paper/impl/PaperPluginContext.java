package net.tnemc.plugincore.paper.impl;

import net.tnemc.plugincore.api.Platform;
import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.PluginMetadata;
import net.tnemc.plugincore.api.logging.Logger;
import net.tnemc.plugincore.api.scheduler.SchedulerProvider;
import net.tnemc.plugincore.api.server.ServerConnector;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.file.Path;
import java.util.Objects;

/** Paper implementation of the current platform-neutral plugin context. */
public record PaperPluginContext(
    PluginMetadata metadata,
    Logger logger,
    ServerConnector server,
    SchedulerProvider<?> scheduler,
    Path dataDirectory,
    String version) implements PluginContext {

  public PaperPluginContext {
    Objects.requireNonNull(metadata, "metadata");
    Objects.requireNonNull(logger, "logger");
    Objects.requireNonNull(server, "server");
    Objects.requireNonNull(scheduler, "scheduler");
    Objects.requireNonNull(dataDirectory, "dataDirectory");
    Objects.requireNonNull(version, "version");
  }

  public static PaperPluginContext from(final JavaPlugin plugin, final PluginMetadata metadata,
                                        final ServerConnector server, final SchedulerProvider<?> scheduler) {
    Objects.requireNonNull(plugin, "plugin");
    return new PaperPluginContext(metadata, new PaperLogProvider(plugin.getLogger()), server,
        scheduler, plugin.getDataFolder().toPath(), plugin.getServer().getBukkitVersion().split("-")[0]);
  }

  @Override public Platform platform() { return Platform.PAPER; }
}
