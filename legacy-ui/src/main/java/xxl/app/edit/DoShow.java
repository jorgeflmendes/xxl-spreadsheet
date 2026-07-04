package xxl.app.edit;

import java.util.List;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import xxl.app.exception.InvalidCellRangeException;
import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;
import xxl.core.exception.FailedCellRangeCreationException;

/** Class for searching functions. */
class DoShow extends Command<Spreadsheet> {

    /**
     * Show Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoShow(Spreadsheet receiver) {
        super(Label.SHOW, receiver);
        addStringField("Specified Range", Message.address());
    }

    /** Executes the show command. */
    @Override
    protected final void execute() throws CommandException {
        try {
            List<Cell> cells =
                    _receiver
                            .createRange(stringField("Specified Range"))
                            .getCells(); // get the cells from the specified range
            for (Cell cell : cells) {
                _display.addLine(cell);
            }
        } catch (FailedCellRangeCreationException e) { // if the specified range is invalid
            throw new InvalidCellRangeException(stringField("Specified Range"));
        }
    }
}
