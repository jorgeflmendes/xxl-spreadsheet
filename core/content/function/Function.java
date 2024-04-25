package xxl.core.content.function;

import xxl.core.content.Content;
import xxl.core.content.literal.Literal;
import xxl.core.exception.IncompatibleTypeException;
import xxl.core.visitor.ContentVisitor;

import java.io.Serial;

/** This class represents a function. */
public abstract class Function extends Content {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The name of the function. */
    private String _name;

    /**
     * Creates a new Function with the given name.
     *
     * @param name the name of the function.
     */
    public Function(String name) {
        _name = name;
    }

    /**
     * Returns the name of the function.
     *
     * @return a string with the name of the function
     */
    public String getName() {
        return _name;
    }

    /**
     * Computes the result of the function and returns it. If the arguments are not compatible, the
     * result is an ErrorLiteral.
     *
     * @return the Literal result of the function or an ErrorLiteral if the arguments are not
     *     compatible.
     */
    public abstract Literal computeResult();

    /**
     * Returns the value of the function that is the result of its computation.
     *
     * @return the value of the function.
     */
    public abstract Literal getValue(); // this method differs depending on the type of the function (the range type needs to check if the arguments changed)

    /**
     * Returns the value of the function as an int if possible. Otherwise throws an
     * IncompatibleTypeException.
     *
     * @return the value of the function as an int.
     * @throws IncompatibleTypeException if the value of the function cannot be represented as an
     *         int.
     */
    @Override
    public int asInt() throws IncompatibleTypeException {
        return getValue().asInt();
    }

    /**
     * Returns the value of the function as a String if possible. Otherwise throws an
     * IncompatibleTypeException.
     *
     * @return the value of the function as a String.
     * @throws IncompatibleTypeException if the value of the function cannot be represented as a
     *     String.
     */
    @Override
    public String asString() throws IncompatibleTypeException {
        return getValue().asString();
    }

    /**
     * Accepts a ContentVisitor.
     * 
     * @param visitor The ContentVisitor to accept.
     */
    public void accept(ContentVisitor visitor) {
        visitor.visit(this);
    }
}
