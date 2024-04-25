package xxl.app.search;

import java.util.List;

import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;

/** Command for searching content values. */
class DoShowValues extends Command<Spreadsheet> {

    /**
     * Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoShowValues(Spreadsheet receiver) {
        super(Label.SEARCH_VALUES, receiver);
    }

    /** Executes the show values command. */
    @Override
    protected final void execute() {
        String value = Form.requestString(Message.searchValue());
        List<Cell> cells = _receiver.searchValue(value);

        for (Cell cell : cells) {
            _display.addLine(cell);
        }
    }
}
