package com.cvc.batalla_naval.persistence;

/**
 * Interface for handling serializable objects.
 * Follows Interface Segregation Principle.
 */
public interface ISerializableFileHandler {
    void serialize(String fileName, Object element);
    Object deserialize(String fileName);
}