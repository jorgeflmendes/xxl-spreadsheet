package xxl.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ClipboardTest {
    private Spreadsheet sheet;

    @BeforeEach
    void setUp() throws Exception {
        sheet = new Spreadsheet(5, 5);
        sheet.insertContent(1, 1, sheet.createContent("1"));
        sheet.insertContent(1, 2, sheet.createContent("2"));
        sheet.insertContent(1, 3, sheet.createContent("3"));
    }

    @Test
    void copiesHorizontalRangeFromSingularDestination() throws Exception {
        sheet.copy(sheet.createRange("1;1:1;3"));
        sheet.paste(sheet.createRange("3;2"));

        assertEquals(1, sheet.getCellContent(3, 2).asInt());
        assertEquals(2, sheet.getCellContent(3, 3).asInt());
        assertEquals(3, sheet.getCellContent(3, 4).asInt());
    }

    @Test
    void cutsAndClearsOrigin() throws Exception {
        sheet.cut(sheet.createRange("1;1:1;2"));
        sheet.paste(sheet.createRange("4;1"));

        assertEquals(null, sheet.getCellContent(1, 1));
        assertEquals(null, sheet.getCellContent(1, 2));
        assertEquals(1, sheet.getCellContent(4, 1).asInt());
        assertEquals(2, sheet.getCellContent(4, 2).asInt());
    }
}
