package xxl.core.cell;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import xxl.core.content.Content;
import xxl.core.observer.Observer;

/** This class represents a spreadsheet cell. */
public class Cell implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The row of the cell. */
    private int _row;

    /** The column of the cell. */
    private int _column;

    /** The content of the cell. */
    private Content _content;

    /** The observers of the cell. */
    private final ArrayList<Observer> _observers;

    /**
     * Creates a new Cell with the given row and column but without content.
     *
     * @param row the cell's row.
     * @param column the cell's column.
     */
    public Cell(int row, int column) {
        _row = row;
        _column = column;
        _observers = new ArrayList<>();
    }

    /**
     * Creates a new Cell with the given row, column and content.
     *
     * @param row the cell's row.
     * @param column the cell's column.
     * @param content the cell's content.
     */
    public Cell(int row, int column, Content content) {
        this(row, column);
        _content = content;
    }

    /**
     * Returns the row of the cell.
     *
     * @return the row of the cell.
     */
    public int getRow() {
        return _row;
    }

    /**
     * Returns the column of the cell.
     *
     * @return the column of the cell.
     */
    public int getColumn() {
        return _column;
    }

    /**
     * Returns the content of the cell.
     *
     * @return the content of the cell. Can be a null reference.
     */
    public Content getContent() {
        return _content;
    }

    /**
     * Sets the content of the cell.
     *
     * @param content the content of the cell.
     */
    public void setContent(Content content) {
        if (_content != null && _content != content) {
            _content.prepareForRemove();
        }
        _content = content;
        notifyObservers();
    }

    /**
     * Clears the content of the cell.
     *
     * @return true if the content was cleared (i.e. the cell had content), false otherwise.
     */
    public boolean clear() {
        if (_content != null) {
            _content.prepareForRemove(); // removes the observers related to the content (e.g. if
            // the content is a range function who observes other
            // cells)
            _content = null;
            notifyObservers();
            return true;
        }
        return false;
    }

    /**
     * Adds an observer to the cell.
     *
     * @param observer the observer to be added.
     */
    public void addObserver(Observer observer) {
        if (!_observers.contains(observer)) {
            _observers.add(observer);
        }

        if (_content != null) {
            _content.redirectObservers(
                    observer); // some types of content (e.g. references) need to redirect the
            // observers to the referenced cell
        }
    }

    /**
     * Removes an observer from the cell.
     *
     * @param observer the observer to be removed.
     */
    public void removeObserver(Observer observer) {
        _observers.remove(observer);
    }

    /** Notifies the observers of the cell. */
    public void notifyObservers() {
        for (Observer observer : _observers) {
            observer.update();
        }
    }

    /**
     * Returns a String representation of the cell.
     *
     * @return a String representation of the cell.
     */
    @Override
    public String toString() {
        if (_content != null) {
            return String.format("%d;%d|%s", _row, _column, _content);
        } else {
            return String.format(
                    "%d;%d|", _row, _column); // if the cell was initialized but have no content yet
        }
    }
}
