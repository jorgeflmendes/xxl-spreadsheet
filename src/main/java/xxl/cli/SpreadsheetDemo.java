package xxl.cli;

import xxl.core.Spreadsheet;
import xxl.core.exception.InvalidContentSpecificationException;
import xxl.core.exception.InvalidFunctionException;

/** Small dependency-free demonstration of the spreadsheet engine. */
public final class SpreadsheetDemo {
    private SpreadsheetDemo() {}

    public static void main(String[] args)
            throws InvalidContentSpecificationException, InvalidFunctionException {
        Spreadsheet sheet = new Spreadsheet(4, 4);
        sheet.insertContent(1, 1, sheet.createContent("12"));
        sheet.insertContent(1, 2, sheet.createContent("8"));
        sheet.insertContent(1, 3, sheet.createContent("=ADD(1;1,1;2)"));
        sheet.insertContent(2, 1, sheet.createContent("=AVERAGE(1;1:1;3)"));

        System.out.println("XXL Spreadsheet");
        System.out.println("----------------");
        System.out.println(sheet.getCell(1, 1));
        System.out.println(sheet.getCell(1, 2));
        System.out.println(sheet.getCell(1, 3));
        System.out.println(sheet.getCell(2, 1));
    }
}
