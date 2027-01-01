package net.tnemc.plugincore.api.scheduler;
/*
 * The New Plugin Core
 * Copyright (C) 2022 - 2026 Daniel "creatorfromhell" Vidmar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

import java.util.concurrent.TimeUnit;
import java.util.Objects;

/**
 * ChoreTime represents a time for a {@link Chore}.
 *
 * @author creatorfromhell
 * @see Chore
 * @since 0.1.2.0
 */
public class ChoreTime {

  private final int time;
  private final TimeUnit unit;

  public ChoreTime(final int ticks) {

    if(ticks < 0) {
      throw new IllegalArgumentException("Ticks cannot be negative.");
    }

    this.time = ticks;

    //We set our unit to null for ticks.
    this.unit = null;
  }

  public ChoreTime(final int time, final TimeUnit unit) {

    if(time < 0) {
      throw new IllegalArgumentException("Time cannot be negative.");
    }

    this.time = time;
    this.unit = Objects.requireNonNull(unit, "unit");
  }

  public long asSeconds() {

    if(unit == null) {
      return (time + 19L) / 20L;
    }
    final long nanos = unit.toNanos(time);
    return nanos / 1_000_000_000L + (nanos % 1_000_000_000L == 0 ? 0 : 1);
  }

  public long asNanos() {
    return unit == null ? time * 50_000_000L : unit.toNanos(time);
  }

  public long asTicks() {

    if(unit == null) {
      //this is ticks since our unit is null, so we just return it
      return time;
    }
    final long nanos = asNanos();
    final long tickNanos = 50_000_000L;
    return nanos / tickNanos + (nanos % tickNanos == 0 ? 0 : 1);
  }

  public int getTime() {

    return time;
  }
}
