package xxl.core;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.*;
import xxl.core.exception.FailedCellRangeCreationException;
import xxl.core.exception.ImportFileException;
import xxl.core.exception.InvalidFunctionException;
import xxl.core.exception.MissingFileAssociationException;
import xxl.core.exception.UnavailableFileException;
import xxl.core.exception.UnrecognizedEntryException;

/** Class representing a spreadsheet application. */
public final class Calculator {
    /** The current user. */
    private User _currentUser;

    /** The current spreadsheet. */
    private Spreadsheet _currentSpreadsheet;

    /** Application users. */
    private Set<User> _users = new HashSet<User>();

    /** The name of the file currently associated to the application */
    private String _linkedFilename;

    /**
     * Constructs a new Calculator object with the default user "root". It also creates a default
     * user named 'root' who will initially be the active user.
     */
    public Calculator() {
        _currentUser =
                createUser("root"); // Creates the default user (the root user) and makes it the
        // current user
    }

    /**
     * Creates a new user (a {@link xxl.core.User} object) on the calculator with the specified
     * username.
     *
     * @param username the name of the user.
     * @return the created user (a {@link xxl.core.User} object) if sucessful, null if unsuccessful.
     */
    public User createUser(String username) {
        User existing = getUserByName(username);
        if (existing != null) {
            return existing;
        }
        User user = new User(username);
        _users.add(user);
        return user;
    }

    /**
     * Sets the application's current user (a {@link xxl.core.User} object) based on the specified
     * username.
     *
     * @param user the username of the user.
     * @return true if the user was found, false otherwise.
     */
    public boolean setCurrentUser(String username) {
        User user = getUserByName(username);

        if (user != null) {
            _currentUser = user;
            return true;
        }

        return false;
    }

    /**
     * Searches for a user (a {@link xxl.core.User} object) with the specified username.
     *
     * @param username the username of the user.
     * @return the user (a {@link xxl.core.User} object) if found, null otherwise.
     */
    public User getUserByName(String username) {
        for (User user : _users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Creates a new spreadsheet (a {@link xxl.core.Spreadsheet} object) with the specified number
     * of rows and columns, linking it to the current user (a {@link xxl.core.User} object).
     *
     * @param rows the number of rows.
     * @param columns the number of columns.
     * @return the created spreadsheet (a {@link xxl.core.Spreadsheet} object).
     */
    public Spreadsheet createSpreadsheet(int rows, int columns) {
        _currentSpreadsheet = new Spreadsheet(rows, columns);
        _currentSpreadsheet.attachUser(
                _currentUser); // Links the current spreadsheet to the current user
        return _currentSpreadsheet;
    }

    /**
     * Returns the current spreadsheet (a {@link xxl.core.Spreadsheet} object).
     *
     * @returns the current spreadsheet (a {@link xxl.core.Spreadsheet} object) of this application.
     *     This reference can be null.
     */
    public final Spreadsheet getSpreadsheet() {
        return _currentSpreadsheet;
    }

    /**
     * Attaches the specified spreadsheet (a {@link xxl.core.Spreadsheet} object) to the specified
     * user (a {@link xxl.core.User} object).
     *
     * @param user the user (a {@link xxl.core.User} object).
     * @param spreadsheet the spreadsheet (a {@link xxl.core.Spreadsheet} object).
     */
    public void attachSpreadsheetToUser(User user, Spreadsheet spreadsheet) {
        user.attachSpreadsheet(spreadsheet);
        spreadsheet.attachUser(user);
    }

    /**
     * Detaches the specified spreadsheet (a {@link xxl.core.Spreadsheet} object) from the specified
     * user (a {@link xxl.core.User} object).
     *
     * @param user the user (a {@link xxl.core.User} object).
     * @param spreadsheet the spreadsheet (a {@link xxl.core.Spreadsheet} object).
     */
    public void detachSpreadsheetFromUser(User user, Spreadsheet spreadsheet) {
        user.detachSpreadsheet(spreadsheet);
        spreadsheet.detachUser(user);
    }

    /**
     * Returns a boolean value indicating whether the current spreadsheet has been modified.
     *
     * @return true if the current spreadsheet has been modified, false otherwise.
     */
    public boolean isModified() {
        return _currentSpreadsheet != null && _currentSpreadsheet.isModified();
    }

    /**
     * Returns the application's currently linked filename.
     *
     * @return the currently linked filename. This String can be null.
     */
    public String getLinkedFilename() {
        return _linkedFilename;
    }

    /**
     * Saves the serialized application's state into the file associated to the current spreadsheet.
     *
     * @throws UnavailableFileException if there is some error while serializing the state of the
     *     application.
     * @throws MissingFileAssociationException if there is no file associated to the current
     *     spreadsheet.
     */
    public void save() throws UnavailableFileException, MissingFileAssociationException {
        if (_linkedFilename != null) {
            saveAs(_linkedFilename); // Saves the current spreadsheet into the file associated to it
        } else { // If there is no file associated to the current spreadsheet
            throw new MissingFileAssociationException();
        }
    }

    /**
     * Saves the serialized application's state into the specified file. After this, the current
     * spreadsheet becomes associated to the file.
     *
     * @param filename the name of the file.
     * @throws UnavailableFileException if there is some error while serializing the state of the
     *     application.
     */
    public void saveAs(String filename) throws UnavailableFileException {
        boolean oldModifiedState = _currentSpreadsheet.isModified();

        try (FileOutputStream fileOutputStream = new FileOutputStream(filename);
                DeflaterOutputStream deflaterOutputStream =
                        new DeflaterOutputStream(fileOutputStream);
                ObjectOutputStream objOutputStream = new ObjectOutputStream(deflaterOutputStream)) {
            _currentSpreadsheet.setModifiedState(
                    false); // So that when it is deserialized, it doesn't have the modified state
            // true
            objOutputStream.writeObject(_users); // Serializes the users
            objOutputStream.writeObject(_currentSpreadsheet); // Serializes the current spreadsheet
            objOutputStream.writeObject(_currentUser); // Serializes the current user
            _linkedFilename = filename;
        } catch (IOException e) { // If there was an error while serializing it
            _currentSpreadsheet.setModifiedState(
                    oldModifiedState); // undo the setModifiedState(false) above cause the save
            // failed
            throw new UnavailableFileException(filename, e);
        }
    }

    /**
     * Loads the serialized application's state from the specified file.
     *
     * @param filename the name of the specified file.
     * @throws UnavailableFileException if there is some error while deserializing the state of the
     *     application.
     */
    @SuppressWarnings(
            "unchecked") // Suppresses the warnings about the unchecked casts of the HashSet.
    public void load(String filename) throws UnavailableFileException {
        try (FileInputStream fileInputStream = new FileInputStream(filename);
                InflaterInputStream inflaterInputStream =
                        new InflaterInputStream(fileInputStream); // For file decompression
                ObjectInputStream objInputStream = new ObjectInputStream(inflaterInputStream)) {
            objInputStream.setObjectInputFilter(Calculator::filterSerializedClass);
            _users = (HashSet<User>) objInputStream.readObject(); // Deserializes the users
            _currentSpreadsheet =
                    (Spreadsheet)
                            objInputStream.readObject(); // Deserializes the current spreadsheet
            _currentUser = (User) objInputStream.readObject(); // Deserializes the current user
            _linkedFilename = filename;
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new UnavailableFileException(filename, e);
        }
    }

    private static ObjectInputFilter.Status filterSerializedClass(
            ObjectInputFilter.FilterInfo info) {
        if (info.depth() > 64 || info.references() > 100_000 || info.streamBytes() > 10_485_760) {
            return ObjectInputFilter.Status.REJECTED;
        }
        Class<?> serializedClass = info.serialClass();
        if (serializedClass == null || serializedClass.isPrimitive()) {
            return ObjectInputFilter.Status.UNDECIDED;
        }
        while (serializedClass.isArray()) {
            serializedClass = serializedClass.getComponentType();
        }
        if (serializedClass.isPrimitive()) {
            return ObjectInputFilter.Status.ALLOWED;
        }
        String name = serializedClass.getName();
        return name.startsWith("xxl.core.")
                        || name.startsWith("java.lang.")
                        || name.startsWith("java.util.")
                ? ObjectInputFilter.Status.ALLOWED
                : ObjectInputFilter.Status.REJECTED;
    }

    /**
     * Reads a text input file and creates domain entities.
     *
     * @param filename name of the text input file.
     * @throws ImportFileException if there is some error while importing the file.
     */
    public void importFile(String filename) throws ImportFileException {
        Parser parser = new Parser(this); // Creates a new parser passing this calculator (for the
        // createSpreadsheet method)
        try {
            parser.parseFile(
                    filename); // Parses the file, creating a new (current) spreadsheet linked to
            // the current user
        } catch (IOException
                | UnrecognizedEntryException
                | InvalidFunctionException
                | FailedCellRangeCreationException e) {
            throw new ImportFileException(filename, e);
        }
    }
}
