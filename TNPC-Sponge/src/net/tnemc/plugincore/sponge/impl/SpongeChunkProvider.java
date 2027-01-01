package net.tnemc.plugincore.sponge.impl;
/*
 * The New Plugin Core
 * Copyright (C) 2022 - 2025 Daniel "creatorfromhell" Vidmar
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

import net.tnemc.plugincore.api.server.world.ChunkProvider;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.api.world.chunk.WorldChunk;

/**
 * SpongeChunkProvider
 *
 * @author creatorfromhell
 * @since 1.1.0.1
 */
public class SpongeChunkProvider implements ChunkProvider {

  protected final WorldChunk chunk;

  public SpongeChunkProvider(final WorldChunk chunk) {
    this.chunk = chunk;
  }

  /**
   * This method is used to get the chunk's x coordinate.
   *
   * @return The chunk's x coordinate.
   */
  @Override
  public int x() {

    return chunk.chunkPosition().x();
  }

  /**
   * This method is used to get the chunk's y coordinate.
   *
   * @return The chunk's y coordinate.
   */
  public int y() {

    return chunk.chunkPosition().y();
  }

  /**
   * This method is used to get the chunk's z coordinate.
   *
   * @return The chunk's z coordinate.
   */
  @Override
  public int z() {

    return chunk.chunkPosition().z();
  }

  /**
   * Checks if the ChunkProvider represents a slime chunk.
   *
   * @return True if the ChunkProvider is a slime chunk, false otherwise.
   */
  @Override
  public boolean isSlime() {
    final long seed = chunk.world().properties().seed();
    final int chunkX = x();
    final int chunkZ = z();
    final java.util.Random random = new java.util.Random(
        seed + (long)(chunkX * chunkX * 4_987_142)
            + (long)(chunkX * 5_947_611)
            + (long)(chunkZ * chunkZ) * 4_392_871L
            + (long)(chunkZ * 389_711) ^ 987_234L);
    return random.nextInt(10) == 0;
  }

  /**
   * Checks if the specified biome is contained within the chunk provider.
   *
   * @param biome The biome to check for.
   *
   * @return True if the specified biome is contained, false otherwise.
   */
  @Override
  public boolean containsBiome(final @NotNull String biome) {
    final String expected = biome.toLowerCase(java.util.Locale.ROOT);
    final org.spongepowered.math.vector.Vector3i min = chunk.min();
    final org.spongepowered.math.vector.Vector3i max = chunk.max();

    for(int x = min.x(); x <= max.x(); x++) {
      for(int y = min.y(); y <= max.y(); y++) {
        for(int z = min.z(); z <= max.z(); z++) {
          final String actual = chunk.biome(x, y, z).toString().toLowerCase(java.util.Locale.ROOT);
          if(actual.equals(expected) || actual.endsWith(":" + expected)) {
            return true;
          }
        }
      }
    }
    return false;
  }

  /**
   * Checks if the provided structure is contained.
   *
   * @param structure The structure to check if contained.
   *
   * @return True if the structure is contained, false otherwise.
   * @throws UnsupportedOperationException because SpongeAPI 14 does not expose structure queries
   *     for existing chunks.
   */
  @Override
  public boolean containsStructure(final @NotNull String structure) {
    throw new UnsupportedOperationException(
        "SpongeAPI 14 does not expose structure queries for existing chunks.");
  }
}
