package xxl.core.content;

import xxl.core.content.literal.Literal;
import xxl.core.exception.IncompatibleTypeException;
import xxl.core.observer.Observer;
import xxl.core.visitor.ContentVisitor;

import java.io.Serial;
import java.io.Serializable;

/**
 * The abstract class "Content" is the superclass of all classes that represent the content of a
 * cell in a spreadsheet. It defines the methods that are common to all subclasses. 
 */
public abstract class Content implements Serializable {
    @Serial private static final long serialVersionUID = 202310131953L;

    /**
     * Returns the String representation of the content.
     *
     * @return the String representation of the content.
     */
    @Override
    public abstract String toString();

    /**
     * Returns the Literal value of the content.
     *
     * @return the Literal value of the content.
     */
    public abstract Literal getValue();

    /**
     * Returns the representation of the content to be used as a function argument. This method
     * should be overridden in subclasses where the return value of their "toString" method differs
     * from the expression they need to display when used as an argument.
     *
     * @return the expression of the content to be used as a function argument.
     */
    public String argToString() {
        return toString();
    }

    /**
     * Returns the String representation of the content despite this method is implemented in this
     * class, it should be overridden by its subclasses who accept a String representation.
     * Subclasses that are not supposed to have a tring representation should use this method and
     * throw an "IncompatibleTypeException".
     *
     * @return a String representation of the content.
     * @throws IncompatibleTypeException when the content does not have a String representation.
     */
    public String asString() throws IncompatibleTypeException {
        throw new IncompatibleTypeException();
    }

    /**
     * Returns the int representation of the content. Despite this method is implemented in this
     * class, it should be overridden by its subclasses who accept a int representation. Subclasses
     * that are not supposed to have a int representation should use this method and throw an
     * "IncompatibleTypeException".
     *
     * @return a int representation of the content.
     * @throws IncompatibleTypeException when the content does not have a int representation.
     */
    public int asInt() throws IncompatibleTypeException {
        throw new IncompatibleTypeException();
    }

    /**
     * Redirects the observers of the content to the given observer. This method should be
     * overridden in subclasses where the content needs to redirect its observers (e.g. a reference
     * where the referenced cell can change).
     * 
     * @param observer The observer to be added.
     */
    public void redirectObservers(Observer observer) {
        // do nothing
    }

    /**
     * Prepares the content for removal. This method should be overridden in subclasses where the
     * content needs to be prepared for removal (e.g. removing a range function where the arguments
     * contains observers).
     * 
     * @
     */
    public void prepareForRemove() {
        // do nothing
    }

    /**
     * Accepts a ContentVisitor.
     * 
     * @param visitor The ContentVisitor to accept.
     */
    public abstract void accept(ContentVisitor visitor);
}
