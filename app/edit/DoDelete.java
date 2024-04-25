package xxl.app.edit;

import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

import xxl.app.exception.InvalidCellRangeException;
import xxl.core.Spreadsheet;
import xxl.core.exception.FailedCellRangeCreationException;

/** Delete command. */
class DoDelete extends Command<Spreadsheet> {

    /**
     * Delete Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoDelete(Spreadsheet receiver) {
        super(Label.DELETE, receiver);
        addStringField("Specified Range", Message.address());
    }

    /** Executes the delete command. */
    @Override
    protected final void execute() throws CommandException {
        try {
            _receiver.createRange(stringField("Specified Range")).clearCells();
        } catch (FailedCellRangeCreationException e) {
            throw new InvalidCellRangeException(stringField("Specified Range"));
        }
    }
}
