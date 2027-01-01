package net.tnemc.plugincore.bukkit;

import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.PluginMetadata;
import net.tnemc.plugincore.api.callback.CallbackService;
import net.tnemc.plugincore.api.id.UUIDProvider;
import net.tnemc.plugincore.bukkit.impl.BukkitPluginContext;
import net.tnemc.plugincore.bukkit.impl.BukkitServerProvider;
import net.tnemc.plugincore.core.PluginBootstrap;
import net.tnemc.plugincore.core.PluginCore;
import net.tnemc.plugincore.core.PluginEngine;
import net.tnemc.plugincore.core.module.ModuleLoader;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

/** Bukkit lifecycle bridge for the current PluginCore. */
public final class BukkitPluginCore extends PluginCore {

  private static BukkitPluginCore instance;
  private final JavaPlugin plugin;

  /** Builds the standard platform dependencies around a consumer-provided engine factory. */
  public static BukkitPluginCore create(
      final JavaPlugin plugin,
      final PluginMetadata metadata,
      final PluginBootstrap.PluginEngineFactory engineFactory) {
    final BukkitServerProvider server = new BukkitServerProvider();
    final PluginContext context = BukkitPluginContext.from(
        plugin, metadata, server, server.scheduler());
    final PluginBootstrap.Runtime runtime = PluginBootstrap.create(
        context, plugin.getDataFolder().toPath().resolve("modules"), engineFactory);
    return new BukkitPluginCore(
        plugin, runtime.context(), runtime.engine(), runtime.uuids(), runtime.callbacks(), runtime.modules());
  }

  public BukkitPluginCore(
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

  public static BukkitPluginCore instance() {
    if (instance == null) {
      throw new IllegalStateException("BukkitPluginCore has not been initialized.");
    }
    return instance;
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

  public JavaPlugin getPlugin() {
    return plugin;
  }
}
