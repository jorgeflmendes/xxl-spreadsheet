package xxl.core.visitor;

import xxl.core.content.Reference;
import xxl.core.content.function.Function;
import xxl.core.content.literal.Literal;

/** Visitor that gets the name of a content object. */
public class FunctionNameGetterVisitor implements ContentVisitor {
    /** The name of the content. */
    String _name;

    /** 
     * Visits a literal and gets his name. A literal has no name.
     * 
     * @param literal the literal to visit.
     */
    public void visit(Literal literal) {
        _name = "";
    }

    /** 
     * Visits a function and gets his name.
     * 
     * @param function the function to visit.
     */
    public void visit(Function function) {
        _name = function.getName();
    }

    /** 
     * Visits a reference and gets his name. A reference has no name.
     * 
     * 
     * @param reference the reference to visit.
     */
    public void visit(Reference reference) {
        _name = "";
    }
    
    /**
     * Returns the name of the content object.
     * 
     * @return the name of the content object.
     */
    public String getName() {
        return _name;
    }
}
