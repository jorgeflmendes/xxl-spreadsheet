package xxl.core;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Represents a user of the program. */
public class User implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The username of the user. */
    private String _username;

    /** The spreadsheets that the user has access to. */
    private List<Spreadsheet> _userSpreadsheets = new ArrayList<Spreadsheet>();

    /**
     * Creates a new user with the given username.
     *
     * @param username the username of the user.
     */
    public User(String username) {
        _username = username;
    }

    /**
     * Gets the username of the user.
     *
     * @return the username of the user.
     */
    public String getUsername() {
        return _username;
    }

    /**
     * Adds a spreadsheet to the user's list of spreadsheets.
     *
     * @param spreadsheet the spreadsheet to add.
     */
    public void attachSpreadsheet(Spreadsheet spreadsheet) {
        _userSpreadsheets.add(spreadsheet);
    }

    /**
     * Removes a spreadsheet from the user's list of spreadsheets.
     *
     * @param spreadsheet the spreadsheet to remove.
     */
    public void detachSpreadsheet(Spreadsheet spreadsheet) {
        _userSpreadsheets.remove(spreadsheet);
    }

    /**
     * Gets the spreadsheets that the user has access to.
     *
     * @return the spreadsheets that the user has access to.
     */
    public List<Spreadsheet> getSpreadsheets() {
        return Collections.unmodifiableList(_userSpreadsheets);
    }

    /**
     * Checks if this user is equal to an object.
     *
     * @param anObject The object to compare to.
     * @return true if the objects are equal, false otherwise.
     */
    @Override
    public boolean equals(Object anObject) {
        return anObject instanceof User otherUser && _username.equals(otherUser.getUsername());
    }

    /**
     * Gets the hash code of the user.
     *
     * @return the hash code of the user.
     */
    @Override
    public int hashCode() {
        return _username.hashCode();
    }
}
