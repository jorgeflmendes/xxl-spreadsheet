package xxl.app.edit;

import pt.tecnico.uilib.menus.Command;

import xxl.core.Spreadsheet;
import xxl.core.cell.Cell;

import java.util.List;

/** Show cut buffer command. */
class DoShowCutBuffer extends Command<Spreadsheet> {

    /**
     * Show Cut Buffer Command Constructor.
     *
     * @param receiver a spreadsheet.
     */
    DoShowCutBuffer(Spreadsheet receiver) {
        super(Label.SHOW_CUT_BUFFER, receiver);
    }

    /** Executes the Show Cut Buffer command. */
    @Override
    protected final void execute() {
        List<Cell> cutBufferCells = _receiver.getAssignedClipboard().getCutBufferCells();

        for (Cell cell : cutBufferCells) {
            _display.addLine(cell);
        }
    }
}
