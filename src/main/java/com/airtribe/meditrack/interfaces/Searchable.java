package com.airtribe.meditrack.interfaces;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Interface for entities that support search functionality.
 *
 * <p>This interface provides a contract for searchable entities (Doctor, Patient)
 * and includes default methods for common search operations.</p>
 *
 * <p><strong>Design Decision:</strong> Uses default methods (Java 8+) to provide
 * standard search behavior while allowing implementations to override if needed.</p>
 *
 * @author MediTrack Team
 * @version 2.0
 */
public interface Searchable {

    /**
     * Gets the unique identifier for this entity.
     *
     * @return the entity ID
     */
    String getId();

    /**
     * Gets the name of this entity.
     *
     * @return the entity name
     */
    String getName();

    /**
     * Gets the contact number of this entity.
     *
     * @return the contact number
     */
    String getContactNumber();

    /**
     * Gets the email address of this entity.
     *
     * @return the email address
     */
    String getEmail();

    /**
     * Default method to check if this entity matches a search query.
     *
     * <p>Searches across name, contact number, and email fields (case-insensitive).
     * Returns true if the query is found in any of these fields.</p>
     *
     * <p><strong>Implementation note:</strong> Implementations can override this
     * method to provide custom search logic (e.g., search in additional fields).</p>
     *
     * @param query the search query (case-insensitive)
     * @return true if any field contains the query, false otherwise
     */
    default boolean matches(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }

        String lowerQuery = query.toLowerCase();

        // Search in name
        if (getName() != null && getName().toLowerCase().contains(lowerQuery)) {
            return true;
        }

        // Search in contact number
        if (getContactNumber() != null && getContactNumber().contains(query)) {
            return true;
        }

        // Search in email
        if (getEmail() != null && getEmail().toLowerCase().contains(lowerQuery)) {
            return true;
        }

        return false;
    }

    /**
     * Default method to check if this entity matches an exact ID.
     *
     * @param id the ID to match
     * @return true if the entity's ID matches the given ID
     */
    default boolean matchesId(String id) {
        return getId() != null && getId().equals(id);
    }

    /**
     * Default method to check if this entity's name matches (case-insensitive).
     *
     * @param name the name to match
     * @return true if the entity's name matches the given name (case-insensitive)
     */
    default boolean matchesName(String name) {
        return getName() != null && name != null &&
               getName().equalsIgnoreCase(name.trim());
    }

    /**
     * Default method to check if this entity's contact matches.
     *
     * @param contact the contact number to match
     * @return true if the entity's contact matches the given contact
     */
    default boolean matchesContact(String contact) {
        return getContactNumber() != null && contact != null &&
               getContactNumber().equals(contact.trim());
    }

    /**
     * Default method to check if this entity's email matches (case-insensitive).
     *
     * @param email the email to match
     * @return true if the entity's email matches the given email (case-insensitive)
     */
    default boolean matchesEmail(String email) {
        return getEmail() != null && email != null &&
               getEmail().equalsIgnoreCase(email.trim());
    }

    /**
     * Static utility method to filter a list of Searchable entities by a query.
     *
     * <p>This method uses the {@link #matches(String)} method of each entity
     * to determine if it should be included in the results.</p>
     *
     * @param entities the list of entities to search
     * @param query the search query
     * @param <T> the type of Searchable entity
     * @return filtered list containing only matching entities
     */
    static <T extends Searchable> List<T> search(List<T> entities, String query) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }

        if (query == null || query.trim().isEmpty()) {
            return entities; // Return all if no query
        }

        return entities.stream()
                      .filter(entity -> entity.matches(query))
                      .collect(Collectors.toList());
    }

    /**
     * Static utility method to find an entity by exact ID.
     *
     * @param entities the list of entities to search
     * @param id the ID to find
     * @param <T> the type of Searchable entity
     * @return the entity with matching ID, or null if not found
     */
    static <T extends Searchable> T findById(List<T> entities, String id) {
        if (entities == null || entities.isEmpty() || id == null) {
            return null;
        }

        return entities.stream()
                      .filter(entity -> entity.matchesId(id))
                      .findFirst()
                      .orElse(null);
    }

    /**
     * Static utility method to find an entity by exact name (case-insensitive).
     *
     * @param entities the list of entities to search
     * @param name the name to find
     * @param <T> the type of Searchable entity
     * @return the entity with matching name, or null if not found
     */
    static <T extends Searchable> T findByName(List<T> entities, String name) {
        if (entities == null || entities.isEmpty() || name == null) {
            return null;
        }

        return entities.stream()
                      .filter(entity -> entity.matchesName(name))
                      .findFirst()
                      .orElse(null);
    }

    /**
     * Static utility method to find an entity by contact number.
     *
     * @param entities the list of entities to search
     * @param contact the contact number to find
     * @param <T> the type of Searchable entity
     * @return the entity with matching contact, or null if not found
     */
    static <T extends Searchable> T findByContact(List<T> entities, String contact) {
        if (entities == null || entities.isEmpty() || contact == null) {
            return null;
        }

        return entities.stream()
                      .filter(entity -> entity.matchesContact(contact))
                      .findFirst()
                      .orElse(null);
    }

    /**
     * Static utility method to find an entity by email (case-insensitive).
     *
     * @param entities the list of entities to search
     * @param email the email to find
     * @param <T> the type of Searchable entity
     * @return the entity with matching email, or null if not found
     */
    static <T extends Searchable> T findByEmail(List<T> entities, String email) {
        if (entities == null || entities.isEmpty() || email == null) {
            return null;
        }

        return entities.stream()
                      .filter(entity -> entity.matchesEmail(email))
                      .findFirst()
                      .orElse(null);
    }

    /**
     * Static utility method to count entities matching a query.
     *
     * @param entities the list of entities to search
     * @param query the search query
     * @param <T> the type of Searchable entity
     * @return count of matching entities
     */
    static <T extends Searchable> long count(List<T> entities, String query) {
        return search(entities, query).size();
    }

    /**
     * Static utility method to check if any entity matches a query.
     *
     * @param entities the list of entities to search
     * @param query the search query
     * @param <T> the type of Searchable entity
     * @return true if at least one entity matches
     */
    static <T extends Searchable> boolean anyMatch(List<T> entities, String query) {
        if (entities == null || entities.isEmpty() || query == null || query.trim().isEmpty()) {
            return false;
        }

        return entities.stream()
                      .anyMatch(entity -> entity.matches(query));
    }
}
