package xxl.core.content.literal;

import java.io.Serial;

/** A literal representing an integer value. */
public class IntegerLiteral extends Literal {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The value of the literal. */
    private int _value;

    /** Creates a new literal with the given int value. */
    public IntegerLiteral(int value) {
        _value = value;
    }

    /**
     * Returns the value of the Integerliteral as an string.
     *
     * @return the value of the Integerliteral as an string.
     */
    @Override
    public String toString() {
        return "" + _value;
    }

    /**
     * Returns the value of the Integerliteral as an int.
     *
     * @return the value of the Integerliteral as an int.
     */
    @Override
    public int asInt() {
        return _value;
    }
}
