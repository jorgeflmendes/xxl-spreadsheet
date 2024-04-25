package xxl.core.content.function.binaryfunction;

import xxl.core.content.Content;
import xxl.core.content.function.Function;
import xxl.core.content.literal.Literal;
import xxl.core.observer.Observer;

import java.io.Serial;

/** This class represents a binary function (a function that takes two Literal arguments). */
public abstract class BinaryFunction extends Function {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** The binary function arguments. */
    private Content _args[] = new Content[2];

    /**
     * Creates a new BinaryFunction with the given arguments.
     *
     * @param firstArg the first Literal argument.
     * @param secoundArg the secound Literal argument.
     * @param name the name of the function.
     */
    public BinaryFunction(Content firstArg, Content secoundArg, String name) {
        super(name);
        _args[0] = firstArg;
        _args[1] = secoundArg;
    }

    /**
     * Adds/Redirects an observer to the arguments so that if anything 
     * uses this interval function will be notified of changes.
     *
     * @param observer The observer to be added/redirect.
     */
    @Override
    public void redirectObservers(Observer observer) {
        // redirects the observer to the arguments content:
        _args[0].redirectObservers(observer); 
        _args[1].redirectObservers(observer);
    }

    /**
     * Returns the String representation of the function.
     *
     * @return the String representation of the function.
     */
    @Override
    public String toString() {
        return String.format("%s=%s(%s, %s)", getValue(), getName(), _args[0].argToString(), _args[1].argToString());
    }

    /**
     * Returns the argument of the function at the given index.
     *
     * @param index the index of the argument.
     * @return the argument of the function at the given index.
     */
    public Content getArg(int index) {
        return _args[index];
    }

    public Literal getValue() {
        return computeResult(); // this type of function does not need to check if the arguments changed
    }
}
