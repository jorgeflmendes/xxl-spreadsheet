package xxl.app.main;

import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import pt.tecnico.uilib.menus.CommandException;
import xxl.app.exception.FileOpenFailedException;
import xxl.core.Calculator;
import xxl.core.exception.MissingFileAssociationException;
import xxl.core.exception.UnavailableFileException;

/** Open existing file. */
class DoOpen extends Command<Calculator> {

    /** Open Command Constructor. */
    DoOpen(Calculator receiver) {
        super(Label.OPEN, receiver);
    }

    /** Executes the Open command. */
    @Override
    protected final void execute() throws CommandException {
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

        try {
            _receiver.load(
                    Form.requestString(
                            Message.openFile())); // ask for a filename and load the serialized file
        } catch (
                UnavailableFileException
                        e) { // if the file is unavailable, throw an FileOpenFailedException
            throw new FileOpenFailedException(e);
        }
    }
}
