package net.tnemc.plugincore.paper;

import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.PluginMetadata;
import net.tnemc.plugincore.api.callback.CallbackService;
import net.tnemc.plugincore.api.id.UUIDProvider;
import net.tnemc.plugincore.core.PluginBootstrap;
import net.tnemc.plugincore.core.PluginCore;
import net.tnemc.plugincore.core.PluginEngine;
import net.tnemc.plugincore.core.module.ModuleLoader;
import net.tnemc.plugincore.paper.impl.PaperPluginContext;
import net.tnemc.plugincore.paper.impl.PaperServerProvider;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

/** Paper lifecycle bridge for the current PluginCore. */
public final class PaperPluginCore extends PluginCore {

  private static PaperPluginCore instance;
  private final JavaPlugin plugin;

  /** Builds the standard platform dependencies around a consumer-provided engine factory. */
  public static PaperPluginCore create(
      final JavaPlugin plugin,
      final PluginMetadata metadata,
      final PluginBootstrap.PluginEngineFactory engineFactory) {
    final PaperServerProvider server = new PaperServerProvider();
    final PluginContext context = PaperPluginContext.from(
        plugin, metadata, server, server.scheduler());
    final PluginBootstrap.Runtime runtime = PluginBootstrap.create(
        context, plugin.getDataFolder().toPath().resolve("modules"), engineFactory);
    return new PaperPluginCore(
        plugin, runtime.context(), runtime.engine(), runtime.uuids(), runtime.callbacks(), runtime.modules());
  }

  public PaperPluginCore(
      final JavaPlugin plugin,
      final PluginContext context,
      final PluginEngine engine,
      final UUIDProvider uuids,
      final CallbackService callbacks,
      final ModuleLoader modules) {
    super(context, engine, uuids, callbacks, modules);
    this.plugin = Objects.requireNonNull(plugin, "plugin");
    instance = this;
  }

  public static PaperPluginCore instance() {
    if (instance == null) {
      throw new IllegalStateException("PaperPluginCore has not been initialized.");
    }
    return instance;
  }

  public void onLoad() {
    load();
  }

  public void onEnable() {
    if(context().server() instanceof final PaperServerProvider server) {
      server.attach(plugin);
    }
    enable();
  }

  public void onDisable() {
    if(context().server() instanceof final PaperServerProvider server) {
      server.detach();
    }
    close();
    if (instance == this) {
      instance = null;
    }
  }

  public JavaPlugin getPlugin() {
    return plugin;
  }
}
