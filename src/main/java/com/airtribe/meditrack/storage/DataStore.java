package com.airtribe.meditrack.storage;

import com.airtribe.meditrack.exception.InvalidDataException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Generic, thread-safe in-memory data store for any entity type.
 *
 * Features:
 * - Generic type parameter <T> for type safety
 * - ConcurrentHashMap for thread-safe operations
 * - CRUD operations: save, findById, findAll, update, delete
 * - Stream support for functional-style querying
 * - Serializable for persistence
 *
 * @param <T> the type of entities stored
 * @author MediTrack Team
 * @version 1.0
 */
public class DataStore<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * Thread-safe map for storing entities.
     * Key: entity ID (String)
     * Value: entity object (T)
     */
    private final ConcurrentHashMap<String, T> data;

    /**
     * Function to extract the ID from an entity.
     * This allows the DataStore to work with any entity type that has an ID field.
     * Marked transient because lambdas are not serializable.
     */
    private final transient Function<T, String> keyExtractor;

    /**
     * Constructs a new DataStore with the specified key extractor.
     *
     * @param keyExtractor function that extracts the ID from an entity
     *                    (e.g., Doctor::getDoctorId, Patient::getPatientId)
     */
    public DataStore(Function<T, String> keyExtractor) {
        this.data = new ConcurrentHashMap<>();
        this.keyExtractor = keyExtractor;
    }

    /**
     * Saves an entity to the store.
     * If an entity with the same ID exists, it will be replaced.
     *
     * @param entity the entity to save (cannot be null)
     * @throws InvalidDataException if entity is null
     */
    public void save(T entity) {
        if (entity == null) {
            throw new InvalidDataException("Cannot save null entity");
        }

        String key = keyExtractor.apply(entity);
        if (key == null || key.trim().isEmpty()) {
            throw new InvalidDataException("Entity ID cannot be null or empty");
        }

        data.put(key, entity);
    }

    /**
     * Finds an entity by its ID.
     *
     * @param id the entity ID
     * @return an Optional containing the entity if found, empty otherwise
     */
    public Optional<T> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(data.get(id));
    }

    /**
     * Returns all entities in the store.
     *
     * @return a new list containing all entities
     */
    public List<T> findAll() {
        return new ArrayList<>(data.values());
    }

    /**
     * Updates an existing entity.
     * The entity must already exist in the store.
     *
     * @param id the ID of the entity to update
     * @param entity the updated entity
     * @throws InvalidDataException if entity doesn't exist
     */
    public void update(String id, T entity) {
        if (!data.containsKey(id)) {
            throw new InvalidDataException("Entity not found: " + id);
        }

        if (entity == null) {
            throw new InvalidDataException("Cannot update with null entity");
        }

        data.put(id, entity);
    }

    /**
     * Deletes an entity by its ID.
     *
     * @param id the ID of the entity to delete
     * @throws InvalidDataException if entity doesn't exist
     */
    public void delete(String id) {
        if (data.remove(id) == null) {
            throw new InvalidDataException("Entity not found: " + id);
        }
    }

    /**
     * Checks if an entity with the given ID exists.
     *
     * @param id the ID to check
     * @return true if entity exists, false otherwise
     */
    public boolean exists(String id) {
        return id != null && data.containsKey(id);
    }

    /**
     * Returns the number of entities in the store.
     *
     * @return the count of entities
     */
    public int size() {
        return data.size();
    }

    /**
     * Checks if the store is empty.
     *
     * @return true if store is empty, false otherwise
     */
    public boolean isEmpty() {
        return data.isEmpty();
    }

    /**
     * Clears all entities from the store.
     */
    public void clear() {
        data.clear();
    }

    /**
     * Returns a stream of all entities for functional-style operations.
     * This enables filtering, mapping, and other stream operations.
     *
     * @return a stream of all entities
     */
    public Stream<T> stream() {
        return data.values().stream();
    }

    /**
     * Finds all entities matching the given predicate.
     * Uses streams for efficient filtering.
     *
     * @param predicate the condition to match
     * @return a list of matching entities
     */
    public List<T> findByPredicate(Predicate<T> predicate) {
        if (predicate == null) {
            return new ArrayList<>();
        }

        return data.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /**
     * Returns a list of all entity IDs.
     *
     * @return a list of all IDs
     */
    public List<String> getAllIds() {
        return new ArrayList<>(data.keySet());
    }

    /**
     * Counts entities matching the given predicate.
     *
     * @param predicate the condition to match
     * @return the count of matching entities
     */
    public long count(Predicate<T> predicate) {
        if (predicate == null) {
            return 0;
        }

        return data.values().stream()
                .filter(predicate)
                .count();
    }

    /**
     * Returns a string representation of the store.
     *
     * @return a formatted string with store size
     */
    @Override
    public String toString() {
        return "DataStore{" +
                "size=" + data.size() +
                ", type=" + (data.isEmpty() ? "empty" : data.values().iterator().next().getClass().getSimpleName()) +
                '}';
    }
}
