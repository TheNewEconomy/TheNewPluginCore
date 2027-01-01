package net.tnemc.plugincore.core;

import net.tnemc.plugincore.api.PluginContext;
import net.tnemc.plugincore.api.callback.CallbackService;
import net.tnemc.plugincore.api.id.UUIDProvider;
import net.tnemc.plugincore.api.service.ServiceRegistry;
import net.tnemc.plugincore.core.callback.StandardCallbackService;
import net.tnemc.plugincore.core.id.BaseUUIDProvider;
import net.tnemc.plugincore.core.module.ModuleLoader;
import net.tnemc.plugincore.core.module.update.ModuleUpdateService;
import net.tnemc.plugincore.core.service.StandardServiceRegistry;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Creates the platform-neutral runtime dependencies for a consuming plugin.
 *
 * @author creatorfromhell
 * @since 2.0.0.0
 */
public final class PluginBootstrap {

  /** Prevents construction of this utility class. */
  private PluginBootstrap() {}

  /**
   * Creates a runtime using the standard UUID, callback, and service implementations.
   * The engine factory receives the same service instances that the module loader will use.
   *
   * @param context the platform context for the consuming plugin
   * @param moduleDirectory the directory from which modules are loaded
   * @param engineFactory the factory used to create the consumer's plugin engine
   * @return the runtime dependencies required by a platform plugin-core bridge
   * @throws NullPointerException if a required argument or factory result is null
   * @throws IllegalArgumentException if the created engine uses a different plugin context
   */
  public static Runtime create(
      final PluginContext context,
      final Path moduleDirectory,
      final PluginEngineFactory engineFactory) {
    return create(context, moduleDirectory, engineFactory, null);
  }

  /**
   * Creates a runtime and optionally enables module update checks.
   *
   * @param context the platform context for the consuming plugin
   * @param moduleDirectory the directory from which modules are loaded
   * @param engineFactory the factory used to create the consumer's plugin engine
   * @param updates the module update service, or {@code null} to disable update checks
   * @return the runtime dependencies required by a platform plugin-core bridge
   * @throws NullPointerException if a required argument or factory result is null
   * @throws IllegalArgumentException if the created engine uses a different plugin context
   */
  public static Runtime create(
      final PluginContext context,
      final Path moduleDirectory,
      final PluginEngineFactory engineFactory,
      final ModuleUpdateService updates) {
    final PluginContext pluginContext = Objects.requireNonNull(context, "context");
    final Path modulesPath = Objects.requireNonNull(moduleDirectory, "moduleDirectory");
    final PluginEngineFactory factory = Objects.requireNonNull(engineFactory, "engineFactory");

    final UUIDProvider uuids = new BaseUUIDProvider();
    final CallbackService callbacks = new StandardCallbackService();
    final ServiceRegistry services = new StandardServiceRegistry();
    final ModuleLoader modules = new ModuleLoader(
        modulesPath, pluginContext, services, pluginContext.metadata().version(), updates);
    final PluginEngine engine = Objects.requireNonNull(
        factory.create(pluginContext, uuids, callbacks, services), "engineFactory result");
    if(engine.context() != pluginContext) {
      throw new IllegalArgumentException("PluginEngine must be constructed with the supplied PluginContext.");
    }

    return new Runtime(pluginContext, engine, uuids, callbacks, services, modules);
  }

  /**
   * The complete set of dependencies used to create a platform plugin-core bridge.
   *
   * @param context the platform context
   * @param engine the consumer's plugin engine
   * @param uuids the UUID provider shared with the engine
   * @param callbacks the callback service shared with the engine
   * @param services the service registry shared with the engine and module loader
   * @param modules the module loader using this runtime's context and service registry
   * @author creatorfromhell
   * @since 2.0.0.0
   */
  public record Runtime(
      PluginContext context,
      PluginEngine engine,
      UUIDProvider uuids,
      CallbackService callbacks,
      ServiceRegistry services,
      ModuleLoader modules) {

    /**
     * Validates that the runtime contains all required components.
     *
     * @throws NullPointerException if any runtime component is null
     */
    public Runtime {
      Objects.requireNonNull(context, "context");
      Objects.requireNonNull(engine, "engine");
      Objects.requireNonNull(uuids, "uuids");
      Objects.requireNonNull(callbacks, "callbacks");
      Objects.requireNonNull(services, "services");
      Objects.requireNonNull(modules, "modules");
    }
  }

  /**
   * Creates a consumer-owned engine using the runtime services prepared by this bootstrap.
   *
   * @author creatorfromhell
   * @since 2.0.0.0
   */
  @FunctionalInterface
  public interface PluginEngineFactory {

    /**
     * Constructs the consuming plugin's engine.
     *
     * @param context the platform context the engine must retain
     * @param uuids the UUID provider for the runtime
     * @param callbacks the callback service for the runtime
     * @param services the service registry shared with loaded modules
     * @return the engine constructed with the supplied context
     */
    PluginEngine create(
        PluginContext context,
        UUIDProvider uuids,
        CallbackService callbacks,
        ServiceRegistry services);
  }
}
