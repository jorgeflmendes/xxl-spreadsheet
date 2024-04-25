package xxl.app.edit;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

import xxl.app.exception.InvalidCellRangeException;
import xxl.core.Spreadsheet;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.FailedCellRangeCreationException;

/** Cut command. */
class DoCut extends Command<Spreadsheet> {

    /**
     * Cut Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoCut(Spreadsheet receiver) {
        super(Label.CUT, receiver);
        addStringField("Specified Range", Message.address());
    }

    /** Executes the cut command. */
    @Override
    protected final void execute() throws CommandException {
        try {
            CellRange specCellRange = _receiver.createRange(stringField("Specified Range"));
            _receiver.cut(specCellRange);
        } catch (FailedCellRangeCreationException e) {
            throw new InvalidCellRangeException(stringField("Specified Range"));
        }
    }
}
