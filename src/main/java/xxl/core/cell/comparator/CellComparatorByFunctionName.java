package xxl.core.cell.comparator;

import java.util.Comparator;
import xxl.core.cell.Cell;
import xxl.core.visitor.FunctionNameGetterVisitor;

/** This class compares two cells by their function name, row and column by this order. */
public class CellComparatorByFunctionName implements Comparator<Cell> {

    /**
     * Compares two cells by their function name, row and column by this order.
     *
     * @param cell1 the first cell to compare.
     * @param cell2 the second cell to compare.
     */
    @Override
    public int compare(Cell cell1, Cell cell2) {
        FunctionNameGetterVisitor visitor =
                new FunctionNameGetterVisitor(); // creates a visitor to get the function name of a
        // cell content
        String functionName1;
        String functionName2;

        cell1.getContent().accept(visitor); // makes the visitor visit the first cell content
        functionName1 =
                visitor.getName(); // gets the function name of the first cell content (or "" if it
        // is not a function)

        cell2.getContent().accept(visitor); // makes the visitor visit the second cell content
        functionName2 =
                visitor.getName(); // gets the function name of the second cell content (or "" if
        // it is not a function)

        // Compares by function name:
        int nameCompare = functionName1.compareTo(functionName2);
        if (nameCompare != 0) {
            return nameCompare;
        }

        // If function names are equal, compares by row:
        int rowCompare = Integer.compare(cell1.getRow(), cell2.getRow());
        if (rowCompare != 0) {
            return rowCompare;
        }

        // If function names and rows are equal, compares by column
        return Integer.compare(cell1.getColumn(), cell2.getColumn());
    }
}
