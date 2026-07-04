package xxl.app.main;

import pt.tecnico.uilib.forms.Form;
import pt.tecnico.uilib.menus.Command;
import xxl.core.Calculator;
import xxl.core.exception.MissingFileAssociationException;
import xxl.core.exception.UnavailableFileException;

/** Save to file under current name (if unnamed, query for name). */
class DoSave extends Command<Calculator> {

    /** Constructor. */
    DoSave(Calculator receiver) {
        super(Label.SAVE, receiver, xxl -> xxl.getSpreadsheet() != null);
    }

    /** Executes the save command. */
    @Override
    protected final void execute() {
        if (_receiver.isModified()) {
            try {
                try { // try to save the current application state
                    _receiver.save();
                } catch (
                        MissingFileAssociationException
                                e) { // if the calculator have no file associated, ask for a file
                    // name
                    _receiver.saveAs(Form.requestString(Message.newSaveAs()));
                }
            } catch (UnavailableFileException e) {
                System.err.println("Erro ao guardar ficheiro.");
            }
        }
    }
}
