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

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * SchedulerProvider represents a bridge between the core and the implementation's scheduling
 * system.
 *
 * @param <C> Represents the implementation's {@link Chore} object.
 *
 * @author creatorfromhell
 * @since 0.1.2.0
 */
public abstract class SchedulerProvider<C extends Chore<?>> implements AutoCloseable {

  protected final ConcurrentHashMap<Integer, C> chores = new ConcurrentHashMap<>();
  private final AtomicInteger nextId = new AtomicInteger();
  private boolean closed;

  /**
   * Used to create a task, which will execute after the specified delay.
   *
   * @param task        The task to run.
   * @param delay       The delay, in ticks.
   * @param environment The execution environment for the task.
   */
  public final synchronized C createDelayedTask(
      final Runnable task, final ChoreTime delay, final ChoreExecution environment) {
    ensureOpen();
    final Runnable scheduledTask = java.util.Objects.requireNonNull(task, "task");
    final ChoreTime scheduledDelay = java.util.Objects.requireNonNull(delay, "delay");
    final ChoreExecution execution = java.util.Objects.requireNonNull(environment, "environment");
    final AtomicBoolean completed = new AtomicBoolean();
    final AtomicReference<C> choreReference = new AtomicReference<>();
    final Runnable wrappedTask = ()->{
      try {
        scheduledTask.run();
      } finally {
        completed.set(true);
        final C chore = choreReference.get();
        if(chore != null) {
          chores.remove(chore.id(), chore);
        }
      }
    };

    final C chore = track(scheduleDelayedTask(wrappedTask, scheduledDelay, execution));
    choreReference.set(chore);
    if(completed.get()) {
      chores.remove(chore.id(), chore);
    }
    return chore;
  }

  protected abstract C scheduleDelayedTask(
      Runnable task, ChoreTime delay, ChoreExecution environment);

  /**
   * Used to create a task, which repeats after a specified period.
   *
   * @param task        The task to run.
   * @param delay       The delay to run the task, in ticks.
   * @param period      The period to run the task.
   * @param environment The execution environment for the task.
   *
   * @return The associated {@link Chore} with this task.
   */
  public final synchronized C createRepeatingTask(
      final Runnable task,
      final ChoreTime delay,
      final ChoreTime period,
      final ChoreExecution environment) {
    ensureOpen();
    final Runnable scheduledTask = java.util.Objects.requireNonNull(task, "task");
    final ChoreTime scheduledDelay = java.util.Objects.requireNonNull(delay, "delay");
    final ChoreTime scheduledPeriod = java.util.Objects.requireNonNull(period, "period");
    final ChoreExecution execution = java.util.Objects.requireNonNull(environment, "environment");
    if(scheduledPeriod.asNanos() <= 0) {
      throw new IllegalArgumentException("Repeating task period must be greater than zero.");
    }
    return track(scheduleRepeatingTask(scheduledTask, scheduledDelay, scheduledPeriod, execution));
  }

  protected abstract C scheduleRepeatingTask(
      Runnable task, ChoreTime delay, ChoreTime period, ChoreExecution environment);

  /**
   * Used to create a task, which repeats after a specified period.
   *
   * @param task   The task to run.
   * @param delay  The delay to run the task, in ticks.
   * @param period The period to run the task.
   *
   * @return The id, or -1 if no id can be returned.
   */
  public int createRepeatingTaskID(final Runnable task, final ChoreTime delay, final ChoreTime period, final ChoreExecution environment) {

    return createRepeatingTask(task, delay, period, environment).id();
  }

  protected final synchronized C track(final C chore) {
    if(chore == null) {
      throw new IllegalStateException("The platform scheduler returned a null chore.");
    }

    int id = chore.id();
    final C current = chores.get(id);
    if(current == chore) {
      return chore;
    }
    if(id <= 0 || current != null) {
      do {
        id = nextId.incrementAndGet();
      } while(chores.containsKey(id));
      chore.assignId(id);
    }

    final C previous = chores.putIfAbsent(id, chore);
    if(previous != null) {
      throw new IllegalStateException("Unable to register scheduled chore: " + id);
    }
    return chore;
  }

  /**
   * Used to cancel a task.
   *
   * @param id The id of the task to cancel.
   */
  public void cancelTask(final int id) {
    final C chore = chores.remove(id);
    if(chore != null) {
      chore.cancel();
    }
  }

  public void cancelAll() {
    chores.keySet().forEach(this::cancelTask);
  }

  @Override
  public final synchronized void close() {
    if(closed) {
      return;
    }
    closed = true;
    cancelAll();
  }

  private void ensureOpen() {
    if(closed) {
      throw new IllegalStateException("Scheduler has been closed.");
    }
  }
}
