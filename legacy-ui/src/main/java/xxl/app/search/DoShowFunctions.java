package xxl.app.search;

import java.util.List;
import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.cell.comparator.CellComparatorByFunctionName;

/** Command for searching function names. */
class DoShowFunctions extends Command<Spreadsheet> {

    /**
     * Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoShowFunctions(Spreadsheet receiver) {
        super(Label.SEARCH_FUNCTIONS, receiver);
    }

    /** Executes the show functions command. */
    @Override
    protected final void execute() {
        String functionName =
                Form.requestString(
                        Message.searchFunction()); // asks for the function name to search
        List<Cell> cells =
                _receiver.searchFunction(
                        functionName); // gets the cells that have the function with the given name

        cells.sort(new CellComparatorByFunctionName()); // sorts the cells by function name, row and
        // column

        for (Cell cell : cells) {
            _display.addLine(cell); // adds the cell to the display
        }
    }
}
