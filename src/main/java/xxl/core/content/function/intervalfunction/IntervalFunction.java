package xxl.core.content.function.intervalfunction;

import java.io.Serial;
import xxl.core.cell.ranges.CellRange;
import xxl.core.content.function.Function;
import xxl.core.content.literal.Literal;
import xxl.core.observer.IntervalFunctionArgObserver;
import xxl.core.observer.Observer;

/** This class represents a interval function that takes a range of cells as argument. */
public abstract class IntervalFunction extends Function {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The argument of the function. */
    private CellRange _arg;

    /** The result of the function (null if the function never computed a result). */
    private Literal _result;

    /** The observer of the argument (a cell range) cells. */
    private Observer _argCellsObserver;

    /**
     * Whether the argument of the function has been modified since the last time the function was
     * computed.
     */
    private boolean _argIsModified;

    /**
     * Creates a new IntervalFunction with the given argument and name.
     *
     * @param arg the argument of the function.
     * @param functionName the name of the function.
     */
    public IntervalFunction(CellRange arg, String functionName) {
        super(functionName);
        _arg = arg;
        _argIsModified = true; // The argument is modified cause the result has never been computed.
        _argCellsObserver =
                new IntervalFunctionArgObserver(
                        this); // Creates the observer of the cells of the range.
        _arg.addObserver(_argCellsObserver); // Adds the observer to the cells of the range.
    }

    /**
     * Returns a String representation of the function.
     *
     * @return a String representation of the function.
     */
    @Override
    public String toString() {
        return String.format("%s=%s(%s)", getValue(), getName(), _arg.argToString());
    }

    /**
     * Returns the argument of the function.
     *
     * @return the argument of the function (a cell range).
     */
    public CellRange getArg() {
        return _arg;
    }

    /**
     * Returns true if the argument of the function has been modified since the last time the
     * function was computed.
     *
     * @return true if the argument of the function has been modified since the last time the
     */
    public boolean isModified() {
        return _argIsModified;
    }

    /**
     * Sets the modified state of the argument of the function.
     *
     * @param isModified the new modified state of the argument of the function.
     */
    public void setModifiedState(boolean isModified) {
        _argIsModified = isModified;
    }

    /**
     * Prepares the function for removal by removing the observers from the cells of the range. This
     * method should be called before removing a interval function from the cells content.
     */
    @Override
    public void prepareForRemove() {
        _arg.removeObserver(
                _argCellsObserver); // Removes the observers from the cells of the range.
    }

    /**
     * Sets the new result of the function.
     *
     * @param result the new result of the function.
     */
    public void setResult(Literal result) {
        _result = result;
        _argIsModified =
                false; // The result has been computed so the argument is not modified since the
        // last time the function was computed.
    }

    /**
     * Returns the result of the function. If the argument of the function has been modified since
     * the last time the function was computed, computes the result of the function and returns it.
     * Otherwise, returns the last computed result.
     */
    @Override
    public Literal getValue() {
        if (_argIsModified) {
            return computeResult();
        } else {
            return _result;
        }
    }

    /**
     * Adds/Redirects an observer to the argument ranged cells so that if anything uses this
     * interval function will be notified of changes.
     *
     * @param observer The observer to be added/redirect.
     */
    @Override
    public void redirectObservers(Observer observer) {
        _arg.addObserver(observer); // Adds the observer to the referenced cell.
    }
}
