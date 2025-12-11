package com.cvc.batalla_naval.persistence;

import com.cvc.batalla_naval.exceptions.GameException;
import java.io.*;

/**
 * Implementation for handling serializable objects.
 */
public class SerializableFileHandler implements ISerializableFileHandler {

    @Override
    public void serialize(String fileName, Object element) throws GameException {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(fileName))) {
            oos.writeObject(element);
            oos.flush();
        } catch (IOException e) {
            throw new GameException("Error serializing object to file: " + fileName, e);
        }
    }

    @Override
    public Object deserialize(String fileName) throws GameException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(fileName))) {
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new GameException("Error deserializing object from file: " + fileName, e);
        }
    }
}