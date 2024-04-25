package xxl.core.content.literal;

import xxl.core.content.Content;
import xxl.core.visitor.ContentVisitor;

import java.io.Serial;

/**
 * This class represents a literal value. A literal value is a value that can be numeric or
 * alphanumeric.
 */
public abstract class Literal extends Content {
    @Serial private static final long serialVersionUID = 202310131953L;

    /** Returns the Literal value. */
    @Override
    public Literal getValue() {
        return this;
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
