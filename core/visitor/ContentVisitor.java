package xxl.core.visitor;

import xxl.core.content.Reference;
import xxl.core.content.function.Function;
import xxl.core.content.literal.Literal;

/** Interface for visitors of content objects. */
public interface ContentVisitor { 
    /**
     * Visits a literal.
     * 
     * @param literal the literal to visit
     */
    void visit(Literal literal);

    /**
     * Visits a function.
     * 
     * @param function the function to visit
     */
    void visit(Function function);

    /**
     * Visits a reference.
     * 
     * @param reference the reference to visit
     */
    void visit(Reference reference);
}
