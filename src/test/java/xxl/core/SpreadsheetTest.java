package xxl.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import xxl.core.cell.ranges.HorizontalCellRange;
import xxl.core.cell.ranges.SingularCellRange;
import xxl.core.cell.ranges.VerticalCellRange;
import xxl.core.exception.FailedCellRangeCreationException;
import xxl.core.exception.InvalidContentSpecificationException;

class SpreadsheetTest {
    private Spreadsheet sheet;

    @BeforeEach
    void setUp() {
        sheet = new Spreadsheet(4, 5);
    }

    @Test
    void createsAndNormalizesRanges() throws Exception {
        assertTrue(sheet.createRange("2;2") instanceof SingularCellRange);
        assertTrue(sheet.createRange("2;4:2;2") instanceof HorizontalCellRange);
        assertTrue(sheet.createRange("4;3:1;3") instanceof VerticalCellRange);
    }

    @Test
    void rejectsRectangularMalformedAndOutOfBoundsRanges() {
        assertThrows(FailedCellRangeCreationException.class, () -> sheet.createRange("1;1:2;2"));
        assertThrows(FailedCellRangeCreationException.class, () -> sheet.createRange("1"));
        assertThrows(FailedCellRangeCreationException.class, () -> sheet.createRange("0;1"));
        assertThrows(FailedCellRangeCreationException.class, () -> sheet.createRange("1;6"));
    }

    @Test
    void copyDoesNotModifySheetButPasteDoes() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("7"));
        sheet.setModifiedState(false);

        sheet.copy(sheet.createRange("1;1"));
        assertFalse(sheet.isModified());

        sheet.paste(sheet.createRange("2;2"));
        assertTrue(sheet.isModified());
        assertEquals(7, sheet.getCellContent(2, 2).asInt());
    }

    @Test
    void searchesValuesAndFunctions() throws Exception {
        sheet.insertContent(1, 1, sheet.createContent("4"));
        sheet.insertContent(1, 2, sheet.createContent("=ADD(1;1,2)"));

        assertEquals(1, sheet.searchValue("4").size());
        assertEquals(1, sheet.searchFunction("ADD").size());
        assertTrue(sheet.searchFunction("AVERAGE").isEmpty());
    }

    @Test
    void rejectsEmptyContent() {
        assertThrows(InvalidContentSpecificationException.class, () -> sheet.createContent(""));
    }

    @Test
    void validatesDimensions() {
        assertThrows(IllegalArgumentException.class, () -> new Spreadsheet(0, 2));
        assertThrows(IllegalArgumentException.class, () -> new Spreadsheet(2, -1));
    }
}
