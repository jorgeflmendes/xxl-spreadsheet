package xxl.core.observer;

import xxl.core.content.function.intervalfunction.IntervalFunction;

import java.io.Serial;

/** Observer that observes a range of cells. */
public class IntervalFunctionArgObserver implements Observer {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The range of cells. */
    private IntervalFunction _refFunction;

    /**
     * Creates a new IntervalFunctionArgObserver object.
     *
     * @param refRange The range of cells.
     */
    public IntervalFunctionArgObserver(IntervalFunction refFunction) {
        _refFunction = refFunction;
    }

    /**
     * Updates the modified state of the interval function.
     */
    public void update() {
        _refFunction.setModifiedState(true);
    }
}
