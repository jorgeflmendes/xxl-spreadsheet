package xxl.app.edit;

import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;

import xxl.app.exception.InvalidCellRangeException;
import xxl.app.exception.UnknownFunctionException;
import xxl.core.Spreadsheet;
import xxl.core.cell.ranges.CellRange;
import xxl.core.exception.FailedCellRangeCreationException;
import xxl.core.exception.InvalidContentSpecificationException;
import xxl.core.exception.InvalidFunctionException;

/** Class for inserting data. */
class DoInsert extends Command<Spreadsheet> {

    /**
     * Insert Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoInsert(Spreadsheet receiver) {
        super(Label.INSERT, receiver);
    }

    /** Executes the insert command. */
    @Override
    protected final void execute() throws CommandException {
        String rangeSpecification = Form.requestString(Message.address());
        String contentSpecification = null;
        CellRange specCellRange = null;

        try {
            specCellRange = _receiver.createRange(rangeSpecification);
            contentSpecification = Form.requestString(Message.contents());
            specCellRange.setCellsContent(_receiver.createContent(contentSpecification));
        } catch (FailedCellRangeCreationException e) {
            throw new InvalidCellRangeException(rangeSpecification);
        } catch (InvalidFunctionException e) {
            throw new UnknownFunctionException(e.getFunctionSpecification());
        } catch (InvalidContentSpecificationException e) {
            System.err.println("Conteúdo Inválido.");
        }
    }
}
