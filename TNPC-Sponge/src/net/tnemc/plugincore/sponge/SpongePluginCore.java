package net.tnemc.plugincore.sponge;

import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.PluginMetadata;
import net.tnemc.plugincore.api.callback.CallbackService;
import net.tnemc.plugincore.api.id.UUIDProvider;
import net.tnemc.plugincore.core.PluginBootstrap;
import net.tnemc.plugincore.core.PluginCore;
import net.tnemc.plugincore.core.PluginEngine;
import net.tnemc.plugincore.core.module.ModuleLoader;
import net.tnemc.plugincore.sponge.impl.SpongePluginContext;
import net.tnemc.plugincore.sponge.impl.SpongeServerProvider;
import org.apache.logging.log4j.Logger;
import org.spongepowered.api.ResourceKey;
import org.spongepowered.plugin.PluginContainer;

import java.nio.file.Path;
import java.util.Objects;

/** Sponge lifecycle bridge for the current PluginCore. */
public final class SpongePluginCore extends PluginCore {

  private static SpongePluginCore instance;
  private final PluginContainer container;

  /** Builds the standard platform dependencies around a consumer-provided engine factory. */
  public static SpongePluginCore create(
      final PluginContainer container,
      final PluginMetadata metadata,
      final Logger platformLogger,
      final Path dataDirectory,
      final String version,
      final PluginBootstrap.PluginEngineFactory engineFactory) {
    final SpongeServerProvider server = new SpongeServerProvider();
    final PluginContext context = SpongePluginContext.from(
        metadata, platformLogger, server, server.scheduler(), dataDirectory, version);
    final PluginBootstrap.Runtime runtime = PluginBootstrap.create(
        context, dataDirectory.resolve("modules"), engineFactory);
    return new SpongePluginCore(
        container, runtime.context(), runtime.engine(), runtime.uuids(), runtime.callbacks(), runtime.modules());
  }

  public SpongePluginCore(
      final PluginContainer container,
      final PluginContext context,
      final PluginEngine engine,
      final UUIDProvider uuids,
      final CallbackService callbacks,
      final ModuleLoader modules) {
    super(context, engine, uuids, callbacks, modules);
    this.container = Objects.requireNonNull(container, "container");
    instance = this;
  }

  public static SpongePluginCore instance() {
    if (instance == null) {
      throw new IllegalStateException("SpongePluginCore has not been initialized.");
    }
    return instance;
  }

  public static ResourceKey key(final String key) {
    final int separator = key.indexOf(':');
    return separator < 0
        ? ResourceKey.of("minecraft", key)
        : ResourceKey.of(key.substring(0, separator), key.substring(separator + 1));
  }

  public PluginContainer getContainer() {
    return container;
  }

  public void onLoad() {
    load();
  }

  public void onEnable() {
    enable();
  }

  public void onDisable() {
    close();
    if (instance == this) {
      instance = null;
    }
  }
}
