package xxl.app.edit;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

import xxl.app.exception.InvalidCellRangeException;
import xxl.core.Spreadsheet;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.FailedCellRangeCreationException;

/** Copy command. */
class DoCopy extends Command<Spreadsheet> {

    /**
     * Copy Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoCopy(Spreadsheet receiver) {
        super(Label.COPY, receiver);
        addStringField("Specified Range", Message.address());
    }

    /** Executes the copy command. */
    @Override
    protected final void execute() throws CommandException {
        try {
            CellRange specCellRange = _receiver.createRange(stringField("Specified Range"));
            _receiver.copy(specCellRange);
        } catch (FailedCellRangeCreationException e) {
            throw new InvalidCellRangeException(stringField("Specified Range"));
        }
    }
}
