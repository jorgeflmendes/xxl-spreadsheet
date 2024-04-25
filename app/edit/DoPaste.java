package xxl.app.edit;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

import xxl.app.exception.InvalidCellRangeException;
import xxl.core.Spreadsheet;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.FailedCellRangeCreationException;

/** Paste command. */
class DoPaste extends Command<Spreadsheet> {

    /**
     * Paste Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoPaste(Spreadsheet receiver) {
        super(Label.PASTE, receiver);
        addStringField("Specified Range", Message.address());
    }

    /** Executes the paste command. */
    @Override
    protected final void execute() throws CommandException {
        try {
            CellRange specCellRange = _receiver.createRange(stringField("Specified Range"));
            _receiver.paste(specCellRange);
        } catch (FailedCellRangeCreationException e) {
            throw new InvalidCellRangeException(stringField("Specified Range"));
        }
    }
}
