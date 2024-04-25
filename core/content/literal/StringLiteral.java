package xxl.core.content.literal;

import java.io.Serial;

/** This class represents a literal value that is a string. */
public class StringLiteral extends Literal {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The value of the literal. */
    private String _value;

    /**
     * Creates a new StringLiteral with the given String.
     *
     * @param value the string that will be the value of the literal.
     */
    public StringLiteral(String value) {
        _value = value;
    }

    /**
     * Returns the representation of the StringLiteral as a String.
     *
     * @return the representation of the StringLiteral.
     */
    @Override
    public String toString() {
        return String.format("\'%s", _value);
    }

    /**
     * Returns the value of the Stringliteral as a String.
     *
     * @return the value of the StringLiteral.
     */
    @Override
    public String asString() {
        return _value;
    }
}
