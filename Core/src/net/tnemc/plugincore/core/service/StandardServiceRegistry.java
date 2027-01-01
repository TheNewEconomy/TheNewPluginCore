package net.tnemc.plugincore.core.service;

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

import net.tnemc.plugincore.api.service.ServiceRegistry;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * StandardServiceRegistry
 *
 * @author creatorfromhell
 * @since 2.0.0.0
 */
public final class StandardServiceRegistry implements ServiceRegistry {

  private final Map<Class<?>, Map<String, Object>> services = new ConcurrentHashMap<>();

  @Override
  public <T> void register(final Class<T> type, final String name, final T service) {

    final Class<T> serviceType = Objects.requireNonNull(type, "type");
    final T instance = Objects.requireNonNull(service, "service");
    if(!serviceType.isInstance(instance)) {
      throw new IllegalArgumentException("Service does not implement " + serviceType.getName());
    }

    final String serviceName = normalize(name);
    final boolean[] added = { false };
    services.compute(serviceType, (key, registered)->{
      final Map<String, Object> values = registered == null ? new ConcurrentHashMap<>() : registered;
      added[0] = values.putIfAbsent(serviceName, instance) == null;
      return values;
    });
    if(!added[0]) {
      throw new IllegalStateException(
          "Service already registered: " + serviceType.getName() + " (" + name + ")");
    }
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> Optional<T> service(final Class<T> type, final String name) {

    final Class<T> serviceType = Objects.requireNonNull(type, "type");
    final Map<String, Object> registered = services.get(serviceType);
    if(registered == null) {

      return Optional.empty();
    }

    return Optional.ofNullable((T)registered.get(normalize(name)));
  }

  @Override
  @SuppressWarnings("unchecked")
  public <T> Collection<T> services(final Class<T> type) {

    final Class<T> serviceType = Objects.requireNonNull(type, "type");
    final Map<String, Object> registered = services.get(serviceType);
    if(registered == null) {

      return List.of();
    }

    return registered.values().stream().map(serviceType::cast).toList();
  }

  @Override
  public boolean registered(final Class<?> type, final String name) {

    final Class<?> serviceType = Objects.requireNonNull(type, "type");
    final Map<String, Object> registered = services.get(serviceType);

    return registered != null && registered.containsKey(normalize(name));
  }

  @Override
  public <T> void unregister(final Class<T> type, final String name) {

    final Class<T> serviceType = Objects.requireNonNull(type, "type");
    final String serviceName = normalize(name);
    services.computeIfPresent(serviceType, (key, registered)->{
      registered.remove(serviceName);
      return registered.isEmpty() ? null : registered;
    });
  }

  private String normalize(final String name) {

    final String serviceName = Objects.requireNonNull(name, "name").trim();
    if(serviceName.isEmpty()) {
      throw new IllegalArgumentException("Service name cannot be blank.");
    }
    return serviceName.toLowerCase(Locale.ROOT);
  }
}
