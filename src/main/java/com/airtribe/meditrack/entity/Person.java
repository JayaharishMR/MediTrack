package com.airtribe.meditrack.entity;

import com.airtribe.meditrack.interfaces.Searchable;
import com.airtribe.meditrack.util.Validator;

import java.io.Serializable;
import java.util.Objects;

/**
 * Abstract base class for person entities in the MediTrack system (Doctor, Patient).
 *
 * <p>This class provides common fields and validation logic for all person-related entities,
 * eliminating code duplication and enforcing consistency across the application.</p>
 *
 * <p><strong>Design Decision:</strong> This abstraction follows the DRY (Don't Repeat Yourself)
 * principle, centralizing person-related attributes and behavior. Both Doctor and Patient
 * share common fields (name, contact, email) and validation rules, making this inheritance
 * hierarchy a natural fit.</p>
 *
 * <p><strong>Key Features:</strong></p>
 * <ul>
 *   <li>Implements Searchable interface - supports search by name, contact, email</li>
 *   <li>Implements Serializable - supports object persistence</li>
 *   <li>Implements Cloneable - supports defensive copying</li>
 *   <li>Centralized validation using Validator utility</li>
 *   <li>Immutable ID field prevents identity changes</li>
 *   <li>equals/hashCode based on ID for proper collection behavior</li>
 * </ul>
 *
 * @author MediTrack Team
 * @version 2.0
 * @see Doctor
 * @see Patient
 * @see Searchable
 */
public abstract class Person implements Serializable, Cloneable, Searchable {

    /**
     * Serial version UID for serialization compatibility.
     */
    private static final long serialVersionUID = 1L;

    /**
     * Unique identifier for this person.
     *
     * <p>This field is final (immutable) to prevent identity changes after creation.
     * Subclasses are responsible for setting this via the constructor.</p>
     */
    protected final String id;

    /**
     * Person's full name.
     *
     * <p>Validated to ensure it's not null, not empty, and within length constraints.</p>
     */
    protected String name;

    /**
     * Person's contact number.
     *
     * <p>Must be exactly 10 digits (Indian mobile number format).</p>
     */
    protected String contactNumber;

    /**
     * Person's email address.
     *
     * <p>Validated to match basic email format (user@domain).</p>
     */
    protected String email;

    /**
     * Protected constructor for use by subclasses.
     *
     * <p>This constructor enforces validation of all fields using the centralized
     * Validator utility, ensuring data integrity at creation time.</p>
     *
     * <p><strong>Design Note:</strong> Constructor is protected to allow only subclass
     * instantiation, preventing direct creation of Person objects.</p>
     *
     * @param id the unique identifier (set by subclass, typically from IdGenerator)
     * @param name the person's name
     * @param contactNumber the person's contact number (10 digits)
     * @param email the person's email address
     * @throws com.airtribe.meditrack.exception.InvalidDataException if any validation fails
     */
    protected Person(String id, String name, String contactNumber, String email) {
        this.id = id;
        this.name = Validator.validateName(name, "Name");
        this.contactNumber = Validator.validateContact(contactNumber);
        this.email = Validator.validateEmail(email);
    }

    // ==================== SEARCHABLE INTERFACE IMPLEMENTATION ====================

    /**
     * Gets the unique identifier for this person.
     *
     * <p>Implementation of Searchable interface method.</p>
     *
     * @return the person ID
     */
    @Override
    public String getId() {
        return id;
    }

    /**
     * Gets the person's name.
     *
     * <p>Implementation of Searchable interface method.</p>
     *
     * @return the person's name
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * Gets the person's contact number.
     *
     * <p>Implementation of Searchable interface method.</p>
     *
     * @return the person's contact number
     */
    @Override
    public String getContactNumber() {
        return contactNumber;
    }

    /**
     * Gets the person's email address.
     *
     * <p>Implementation of Searchable interface method.</p>
     *
     * @return the person's email address
     */
    @Override
    public String getEmail() {
        return email;
    }

    // ==================== SETTERS WITH VALIDATION ====================

    /**
     * Sets the person's name.
     *
     * <p>The name is validated before being set to ensure data integrity.</p>
     *
     * @param name the new name
     * @throws com.airtribe.meditrack.exception.InvalidDataException if name is invalid
     */
    public void setName(String name) {
        this.name = Validator.validateName(name, "Name");
    }

    /**
     * Sets the person's contact number.
     *
     * <p>The contact number is validated to ensure it's exactly 10 digits.</p>
     *
     * @param contactNumber the new contact number
     * @throws com.airtribe.meditrack.exception.InvalidDataException if contact is invalid
     */
    public void setContactNumber(String contactNumber) {
        this.contactNumber = Validator.validateContact(contactNumber);
    }

    /**
     * Sets the person's email address.
     *
     * <p>The email is validated to ensure proper format.</p>
     *
     * @param email the new email address
     * @throws com.airtribe.meditrack.exception.InvalidDataException if email is invalid
     */
    public void setEmail(String email) {
        this.email = Validator.validateEmail(email);
    }

    // ==================== CLONEABLE SUPPORT ====================

    /**
     * Creates a deep copy of this person.
     *
     * <p><strong>Abstract Method:</strong> Subclasses must implement this method to provide
     * proper cloning behavior specific to their type.</p>
     *
     * <p><strong>Design Note:</strong> Abstract clone ensures type-safe cloning. Each subclass
     * can return its own concrete type rather than Person.</p>
     *
     * @return a deep copy of this person
     */
    @Override
    public abstract Person clone();

    /**
     * Creates a shallow copy using Object.clone().
     *
     * <p>This method is provided as a helper for subclass clone implementations.
     * Subclasses should call this method and then perform deep copying of mutable fields.</p>
     *
     * @return shallow copy of this person
     * @throws AssertionError if cloning fails (should never happen)
     */
    protected Person shallowClone() {
        try {
            return (Person) super.clone();
        } catch (CloneNotSupportedException e) {
            // Should never happen since we implement Cloneable
            throw new AssertionError("Clone not supported", e);
        }
    }

    // ==================== EQUALITY AND HASHING ====================

    /**
     * Checks equality based on ID.
     *
     * <p><strong>Design Decision:</strong> Two persons are considered equal if they have
     * the same ID, regardless of other field values. This follows the entity identity
     * principle - an entity's identity is determined by its ID, not its attributes.</p>
     *
     * <p>This implementation ensures proper behavior in collections (HashSet, HashMap)
     * and prevents duplicate entries based on ID.</p>
     *
     * @param o the object to compare with
     * @return true if the objects have the same ID, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Person person = (Person) o;
        return Objects.equals(id, person.id);
    }

    /**
     * Generates hash code based on ID.
     *
     * <p>Consistent with equals() method - hash code is based solely on ID.
     * This ensures proper behavior in hash-based collections.</p>
     *
     * @return hash code based on ID
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // ==================== STRING REPRESENTATION ====================

    /**
     * Returns a string representation of this person.
     *
     * <p>Default implementation includes ID and name. Subclasses may override
     * to include additional information.</p>
     *
     * @return string representation
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" +
               "id='" + id + '\'' +
               ", name='" + name + '\'' +
               ", contact='" + contactNumber + '\'' +
               ", email='" + email + '\'' +
               '}';
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Gets the person type (Doctor or Patient).
     *
     * <p>Helper method for logging and debugging.</p>
     *
     * @return the simple class name (e.g., "Doctor", "Patient")
     */
    public String getType() {
        return getClass().getSimpleName();
    }

    /**
     * Checks if this person has the same basic information as another person
     * (excluding ID).
     *
     * <p>Useful for detecting potential duplicate entries with different IDs.</p>
     *
     * @param other the other person to compare with
     * @return true if name, contact, and email all match (case-insensitive)
     */
    public boolean hasSameInformation(Person other) {
        if (other == null) return false;

        return name.equalsIgnoreCase(other.name) &&
               contactNumber.equals(other.contactNumber) &&
               email.equalsIgnoreCase(other.email);
    }

    /**
     * Checks if this person matches partial information.
     *
     * <p>Useful for fuzzy searching and data validation.</p>
     *
     * @param partialName partial name to match (can be null)
     * @param partialContact partial contact to match (can be null)
     * @param partialEmail partial email to match (can be null)
     * @return true if all non-null parameters match their respective fields
     */
    public boolean matchesPartial(String partialName, String partialContact, String partialEmail) {
        boolean matches = true;

        if (partialName != null && !partialName.trim().isEmpty()) {
            matches = matches && name.toLowerCase().contains(partialName.toLowerCase());
        }

        if (partialContact != null && !partialContact.trim().isEmpty()) {
            matches = matches && contactNumber.contains(partialContact);
        }

        if (partialEmail != null && !partialEmail.trim().isEmpty()) {
            matches = matches && email.toLowerCase().contains(partialEmail.toLowerCase());
        }

        return matches;
    }
}
