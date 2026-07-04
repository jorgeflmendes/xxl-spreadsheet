package xxl.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import xxl.core.exception.InvalidContentSpecificationException;
import xxl.core.exception.InvalidFunctionException;

class FormulaTest {
    private Spreadsheet sheet;

    @BeforeEach
    void setUp() {
        sheet = new Spreadsheet(5, 5);
    }

    @Test
    void evaluatesBinaryFunctionsAndReferences() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("10"));
        sheet.insertContent(1, 2, sheet.createContent("3"));

        assertEquals(13, sheet.createContent("=ADD(1;1,1;2)").asInt());
        assertEquals(7, sheet.createContent("=SUB(1;1,1;2)").asInt());
        assertEquals(30, sheet.createContent("=MUL(1;1,1;2)").asInt());
        assertEquals(3, sheet.createContent("=DIV(1;1,1;2)").asInt());
        assertEquals(10, sheet.createContent("=1;1").asInt());
    }

    @Test
    void evaluatesAndInvalidatesRangeFunctions() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("2"));
        sheet.insertContent(1, 2, sheet.createContent("4"));
        sheet.insertContent(1, 3, sheet.createContent("6"));
        var average = sheet.createContent("=AVERAGE(1;1:1;3)");

        assertEquals(4, average.asInt());

        sheet.insertContent(1, 3, sheet.createContent("12"));
        assertEquals(6, average.asInt());
    }

    @Test
    void supportsStringFunctions() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("'hello"));
        sheet.insertContent(1, 2, sheet.createContent("'world"));

        assertEquals("helloworld", sheet.createContent("=CONCAT(1;1:1;2)").asString());
        assertEquals("hello", sheet.createContent("=COALESCE(1;1:1;2)").asString());
    }

    @Test
    void rejectsMalformedAndUnknownFunctions() {
        assertThrows(InvalidFunctionException.class, () -> sheet.createContent("=POWER(1,2)"));
        assertThrows(
                InvalidContentSpecificationException.class, () -> sheet.createContent("=ADD(1)"));
        assertThrows(InvalidContentSpecificationException.class, () -> sheet.createContent("=1;"));
    }

    @Test
    void replacingObservedFormulaDoesNotKeepStaleDependencies() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("2"));
        sheet.insertContent(1, 2, sheet.createContent("=AVERAGE(1;1:1;1)"));
        assertEquals(2, sheet.getCellContent(1, 2).asInt());

        sheet.insertContent(1, 2, sheet.createContent("9"));
        sheet.insertContent(1, 1, sheet.createContent("4"));

        assertEquals(9, sheet.getCellContent(1, 2).asInt());
    }
}
