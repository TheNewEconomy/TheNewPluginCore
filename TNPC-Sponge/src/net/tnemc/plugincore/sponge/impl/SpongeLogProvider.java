package net.tnemc.plugincore.sponge.impl;

import net.tnemc.plugincore.api.logging.DebugLevel;
import net.tnemc.plugincore.api.logging.Logger;

import java.util.Objects;

/** Adapts Sponge's logger to the current API logging contract. */
public final class SpongeLogProvider implements Logger {

  private final org.apache.logging.log4j.Logger logger;

  public SpongeLogProvider(final org.apache.logging.log4j.Logger logger) {
    this.logger = Objects.requireNonNull(logger, "logger");
  }

  @Override public void inform(final String message, final DebugLevel level) { logger.info(message); }
  @Override public void debug(final String message, final DebugLevel level) { logger.debug(message); }
  @Override public void warning(final String message, final DebugLevel level) { logger.warn(message); }
  @Override public void error(final String message, final DebugLevel level) { logger.error(message); }
  @Override public void error(final String message, final Throwable throwable, final DebugLevel level) {
    logger.error(message, throwable);
  }
}
