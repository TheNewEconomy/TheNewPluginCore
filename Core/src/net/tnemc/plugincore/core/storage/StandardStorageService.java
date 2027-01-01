package net.tnemc.plugincore.core.storage;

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

import net.tnemc.plugincore.api.service.StorageService;
import net.tnemc.plugincore.api.storage.StorageProvider;
import net.tnemc.plugincore.api.storage.StorageRepository;
import net.tnemc.plugincore.api.storage.schema.Schema;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * StandardStorageService
 *
 * @author creatorfromhell
 * @since 2.0.0.0
 */
public final class StandardStorageService implements StorageService, AutoCloseable {

  private final Map<String, StorageProvider> providers = new ConcurrentHashMap<>();
  private final Map<Class<?>, StorageRepository<?, ?>> repositories = new ConcurrentHashMap<>();
  private final Map<String, Schema> schemas = new ConcurrentHashMap<>();

  @Override
  public void registerProvider(final StorageProvider provider) {

    final StorageProvider storageProvider = Objects.requireNonNull(provider, "provider");
    final String identifier = normalize(storageProvider.type());

    if(providers.putIfAbsent(identifier, storageProvider) != null) {

      throw new IllegalStateException("Storage provider already registered: " + storageProvider.type());
    }
  }

  @Override
  public void unregisterProvider(final String identifier) {

    final StorageProvider provider = providers.remove(normalize(identifier));

    if(provider != null) {

      provider.close();
    }
  }

  @Override
  public Optional<StorageProvider> provider(final String identifier) {

    return Optional.ofNullable(providers.get(normalize(identifier)));
  }

  @Override
  public Collection<StorageProvider> providers() {

    return List.copyOf(providers.values());
  }

  @Override
  public <I, T> void registerRepository(final StorageRepository<I, T> repository) {

    final StorageRepository<I, T> storageRepository = Objects.requireNonNull(repository, "repository");
    final Class<T> type = Objects.requireNonNull(storageRepository.type(), "repository type");
    if(repositories.putIfAbsent(type, storageRepository) != null) {

      throw new IllegalStateException("Storage repository already registered for: " + type.getName());
    }
  }

  @Override
  @SuppressWarnings("unchecked")
  public <I, T> Optional<StorageRepository<I, T>> repository(final Class<T> type) {

    return Optional.ofNullable((StorageRepository<I, T>)repositories.get(Objects.requireNonNull(type, "type")));
  }

  @Override
  public Collection<StorageRepository<?, ?>> repositories() {

    return List.copyOf(repositories.values());
  }

  @Override
  public void registerSchema(final Schema schema) {

    final Schema registeredSchema = Objects.requireNonNull(schema, "schema");
    final String identifier = normalize(registeredSchema.name());

    if(schemas.putIfAbsent(identifier, registeredSchema) != null) {

      throw new IllegalStateException("Schema already registered: " + registeredSchema.name());
    }
  }

  @Override
  public Collection<Schema> schemas() {

    return List.copyOf(schemas.values());
  }

  @Override
  public void close() {

    for(final StorageProvider provider : List.copyOf(providers.values())) {

      try {

        provider.close();
      } catch(final Exception ignored) {
      }
    }

    providers.clear();
    repositories.clear();
    schemas.clear();
  }

  private String normalize(final String identifier) {

    final String normalized = Objects.requireNonNull(identifier, "identifier").trim();
    if(normalized.isEmpty()) {
      throw new IllegalArgumentException("Storage identifier cannot be blank.");
    }
    return normalized.toLowerCase(Locale.ROOT);
  }
}
