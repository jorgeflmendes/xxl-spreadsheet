package xxl.app.main;

import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import xxl.core.Calculator;
import xxl.core.exception.MissingFileAssociationException;
import xxl.core.exception.UnavailableFileException;

/** Creates a new spreadsheet. */
class DoNew extends Command<Calculator> {

    /** New Command Constructor. */
    DoNew(Calculator receiver) {
        super(Label.NEW, receiver);
    }

    /** Executes the New command. */
    @Override
    protected final void execute() throws CommandException {
        Form dimensionsForm = new Form(); // create a form to read the number of rows and columns

        // if exists a current spreadsheet and it was modified, ask if the user wants to save it:
        if (_receiver.getSpreadsheet() != null
                && _receiver.isModified()
                && Form.confirm(Message.saveBeforeExit())) {
            try {
                try { // try to save the current application state
                    _receiver.save();
                } catch (
                        MissingFileAssociationException
                                e) { // if the calculator have no file associated, ask for a file
                    // name
                    _receiver.saveAs(Form.requestString(Message.newSaveAs()));
                }
            } catch (
                    UnavailableFileException
                            e) { // if an error occurs while saving, show an error message
                System.err.println("Erro ao guardar ficheiro.");
            }
        }

        // ask for the number of rows and columns:
        dimensionsForm.addIntegerField("rows", Message.lines());
        dimensionsForm.addIntegerField("columns", Message.columns());
        dimensionsForm.parse();
        _receiver.createSpreadsheet(
                dimensionsForm.integerField("rows"), dimensionsForm.integerField("columns"));
    }
}
