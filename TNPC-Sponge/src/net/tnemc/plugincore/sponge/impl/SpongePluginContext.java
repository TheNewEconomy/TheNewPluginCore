package net.tnemc.plugincore.sponge.impl;

import net.tnemc.plugincore.api.Platform;
import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.PluginMetadata;
import net.tnemc.plugincore.api.logging.Logger;
import net.tnemc.plugincore.api.scheduler.SchedulerProvider;
import net.tnemc.plugincore.api.server.ServerConnector;

import java.nio.file.Path;
import java.util.Objects;

/** Sponge implementation of the current platform-neutral plugin context. */
public record SpongePluginContext(
    PluginMetadata metadata,
    net.tnemc.plugincore.api.logging.Logger logger,
    ServerConnector server,
    SchedulerProvider<?> scheduler,
    Path dataDirectory,
    String version) implements PluginContext {

  public SpongePluginContext {
    Objects.requireNonNull(metadata, "metadata");
    Objects.requireNonNull(logger, "logger");
    Objects.requireNonNull(server, "server");
    Objects.requireNonNull(scheduler, "scheduler");
    Objects.requireNonNull(dataDirectory, "dataDirectory");
    Objects.requireNonNull(version, "version");
  }

  public static SpongePluginContext from(final PluginMetadata metadata,
                                         final org.apache.logging.log4j.Logger platformLogger,
                                         final ServerConnector server, final SchedulerProvider<?> scheduler,
                                         final Path dataDirectory, final String version) {
    return new SpongePluginContext(metadata, new SpongeLogProvider(platformLogger), server,
        scheduler, dataDirectory, version);
  }

  @Override public Platform platform() { return Platform.SPONGE; }
}
