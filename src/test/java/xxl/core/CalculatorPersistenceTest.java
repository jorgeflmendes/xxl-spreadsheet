package xxl.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CalculatorPersistenceTest {
    @TempDir Path tempDir;

    @Test
    void saveAndLoadRoundTrip() throws Exception {
        Path file = tempDir.resolve("sheet.xxl");
        Calculator source = new Calculator();
        Spreadsheet sheet = source.createSpreadsheet(3, 3);
        sheet.insertContent(1, 1, sheet.createContent("9"));
        sheet.insertContent(1, 2, sheet.createContent("=MUL(1;1,2)"));

        source.saveAs(file.toString());
        assertFalse(source.isModified());

        Calculator restored = new Calculator();
        restored.load(file.toString());
        assertEquals(9, restored.getSpreadsheet().getCellContent(1, 1).asInt());
        assertEquals(18, restored.getSpreadsheet().getCellContent(1, 2).asInt());
    }

    @Test
    void duplicateUsernameReturnsExistingUser() {
        Calculator calculator = new Calculator();

        assertSame(calculator.getUserByName("root"), calculator.createUser("root"));
    }

    @Test
    void importsUtf8TextFormat() throws Exception {
        Path file = tempDir.resolve("input.txt");
        Files.writeString(
                file,
                "linhas=3\ncolunas=3\n1;1|7\n1;2|=ADD(1;1,5)\n2;1|'olá\n",
                StandardCharsets.UTF_8);
        Calculator calculator = new Calculator();

        calculator.importFile(file.toString());

        assertEquals(7, calculator.getSpreadsheet().getCellContent(1, 1).asInt());
        assertEquals(12, calculator.getSpreadsheet().getCellContent(1, 2).asInt());
        assertEquals("olá", calculator.getSpreadsheet().getCellContent(2, 1).asString());
    }

    @Test
    void rejectsMalformedImport() throws Exception {
        Path file = tempDir.resolve("invalid.txt");
        Files.writeString(file, "linhas=x\ncolunas=3\n", StandardCharsets.UTF_8);
        Calculator calculator = new Calculator();

        assertThrows(
                xxl.core.exception.ImportFileException.class,
                () -> calculator.importFile(file.toString()));
    }
}
