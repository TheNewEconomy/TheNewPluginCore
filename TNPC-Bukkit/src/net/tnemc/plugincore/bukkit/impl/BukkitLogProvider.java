package net.tnemc.plugincore.bukkit.impl;

import net.tnemc.plugincore.api.logging.DebugLevel;
import net.tnemc.plugincore.api.logging.Logger;

import java.util.Objects;

/** Adapts Bukkit's logger to the current API logging contract. */
public final class BukkitLogProvider implements Logger {

  private final java.util.logging.Logger logger;

  public BukkitLogProvider(final java.util.logging.Logger logger) {
    this.logger = Objects.requireNonNull(logger, "logger");
  }

  @Override public void inform(final String message, final DebugLevel level) { logger.info(message); }
  @Override public void debug(final String message, final DebugLevel level) { logger.info("[DEBUG] " + message); }
  @Override public void warning(final String message, final DebugLevel level) { logger.warning(message); }
  @Override public void error(final String message, final DebugLevel level) { logger.severe(message); }
  @Override public void error(final String message, final Throwable throwable, final DebugLevel level) {
    logger.log(java.util.logging.Level.SEVERE, message, throwable);
  }
}
