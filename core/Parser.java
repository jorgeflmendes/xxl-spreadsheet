package xxl.core;

import xxl.core.cell.ranges.CellRange;
import xxl.core.content.Content;
import xxl.core.content.Reference;
import xxl.core.content.function.binaryfunction.AddFunction;
import xxl.core.content.function.binaryfunction.DivFunction;
import xxl.core.content.function.binaryfunction.MulFunction;
import xxl.core.content.function.binaryfunction.SubFunction;
import xxl.core.content.function.intervalfunction.AverageFunction;
import xxl.core.content.function.intervalfunction.CoalesceFunction;
import xxl.core.content.function.intervalfunction.ConcatFunction;
import xxl.core.content.function.intervalfunction.ProductFunction;
import xxl.core.content.literal.IntegerLiteral;
import xxl.core.content.literal.Literal;
import xxl.core.content.literal.StringLiteral;
import xxl.core.exception.FailedCellRangeCreationException;
import xxl.core.exception.InvalidFunctionException;
import xxl.core.exception.UnrecognizedEntryException;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/** Class representing a parser. */
class Parser {
    /** The spreadsheet associated with the parser (can be null). */
    private Spreadsheet _linkedSpreadsheet;

    /** The calculator used just to call the createSpreadsheet method (can be null). */
    private Calculator _linkedCalculator;

    /**
     * Creates a new parser with a spreadsheet association (able to insert contents in the
     * spreadsheet).
     *
     * @param spreadsheet the spreadsheet to associate with the parser.
     */
    Parser(Spreadsheet spreadsheet) {
        _linkedSpreadsheet = spreadsheet;
    }

    /**
     * Creates a new parser with a calculator association (able to create news spreadsheets).
     *
     * @param calculator the calculator to associate with the parser.
     */
    Parser(Calculator calculator) {
        _linkedCalculator = calculator;
    }

    /**
     * Parses the file with the given filename and returns the created spreadsheet.
     *
     * @param filename the name of the file to parse.
     * @return the created spreadsheet.
     * @throws IOException if an IO error occurs during the file reading.
     * @throws UnrecognizedEntryException if an unrecognized entry is found in the file.
     * @throws InvalidFunctionException if an invalid function is found in the file.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the file.
     */
    Spreadsheet parseFile(String filename) throws IOException, UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException {
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            parseDimensions(reader);
            
            while ((line = reader.readLine()) != null) {
                parseLine(line);
            }
        }

        return _linkedSpreadsheet;
    }

    /**
     * Parses the dimensions of the spreadsheet.
     *
     * @param reader the reader to read the dimensions from.
     * @throws UnrecognizedEntryException if an unrecognized entry is found in the dimensions.
     * @throws IOException if an IO error occurs during the file reading.
     */
    private void parseDimensions(BufferedReader reader) throws UnrecognizedEntryException, IOException {
        String line;
        int rows = -1;
        int columns = -1;

        for (int i = 0; i < 2; i++) {
            line = reader.readLine();
            String[] dimension = line.split("=");

            if ("linhas".equals(dimension[0])) {
                rows = Integer.parseInt(dimension[1]); // Get the number of rows
            } else if ("colunas".equals(dimension[0])) {
                columns = Integer.parseInt(dimension[1]); // Get the number of columns
            } else {
                throw new UnrecognizedEntryException(line); // If the dimensions are invalid, throw an exception
            }
        }

        if (rows <= 0 || columns <= 0) {
            throw new UnrecognizedEntryException("Dimensões inválidas para a folha"); // if the dimensions are invalid, throw an exception
        }

        _linkedSpreadsheet = _linkedCalculator.createSpreadsheet(rows, columns); // create the spreadsheet
    }

    /**
     * Parses a line of the file.
     *
     * @param line the line to parse.
     * @throws UnrecognizedEntryException if an unrecognized entry is found in the line.
     * @throws InvalidFunctionException if an invalid function is found in the line.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the line.
     */
    private void parseLine(String line) throws UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException {
        String[] components = line.split("\\|");

        if (components.length == 1) {
            return; // Do nothing
        }

        if (components.length == 2) {
            String[] address = components[0].split(";");
            Content content = parseContent(components[1]);
            _linkedSpreadsheet.insertContent(Integer.parseInt(address[0]), Integer.parseInt(address[1]), content);
        } else {
            throw new UnrecognizedEntryException("Wrong format in line: " + line);
        }
    }

    /**
     * Parses the content in the given String.
     *
     * @param contentSpecification the String to parse.
     * @return the content parsed from the String.
     * @throws UnrecognizedEntryException if the content specification is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the content specification.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the content.
     */
    Content parseContent(String contentSpecification) throws UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException {
        char c = contentSpecification.charAt(0);
        if (c == '=') { // If it is a function or a reference
            return parseContentExpression(contentSpecification.substring(1));
        } else {
            return parseLiteral(contentSpecification);
        }
    }

    /**
     * Parses a literal expression.
     *
     * @param literalExpression the literal expression to parse.
     * @return the literal content parsed from the expression.
     * @throws UnrecognizedEntryException if the literal expression is not recognized.
     */
    private Literal parseLiteral(String literalExpression) throws UnrecognizedEntryException {
        if (literalExpression.charAt(0) == '\'') { // If it is a String Literal
            return new StringLiteral(literalExpression.substring(1));
        } else { // If it is an Integer Literal
            try {
                int val = Integer.parseInt(literalExpression);
                return new IntegerLiteral(val);
            } catch (NumberFormatException e) {
                throw new UnrecognizedEntryException("Número inválido: " + literalExpression, e); // If it is not a number, throw an exception
            }
        }
    }

    /**
     * Parses the content expression after the '='.
     *
     * @param contentSpecification the content expression to parse (without the '=').
     * @return the content parsed from the expression.
     * @throws UnrecognizedEntryException if the content specification is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the content specification.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the content.
     */
    private Content parseContentExpression(String contentSpecification) throws UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException {
        if (contentSpecification.contains("(")) {
            return parseFunction(contentSpecification);
        }
        // It is a reference
        String[] address = contentSpecification.split(";");
        return new Reference(Integer.parseInt(address[0].trim()), Integer.parseInt(address[1]), _linkedSpreadsheet);
    }

    /**
     * Parses the content expression, returning a function.
     *
     * @param functionSpecification the function specification to parse.
     * @return the content parsed from the function specification.
     * @throws UnrecognizedEntryException if the function specification is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the function specification.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the function.
     */
    private Content parseFunction(String functionSpecification) throws UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException {
        String[] components = functionSpecification.split("[()]");
        if (components[1].contains(",")) {
            return parseBinaryFunction(components[0], components[1]);
        }
        return parseIntervalFunction(components[0], components[1]);
    }

    /**
     * Parses a binary function.
     *
     * @param functionName the name of the function.
     * @param args the arguments of the function.
     * @return the content parsed from the function specification.
     * @throws UnrecognizedEntryException if the function specification is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the function specification.
     */
    private Content parseBinaryFunction(String functionName, String args) throws UnrecognizedEntryException, InvalidFunctionException {
        String[] arguments = args.split(",");
        Content arg0 = parseArgumentExpression(arguments[0]);
        Content arg1 = parseArgumentExpression(arguments[1]);

        return switch (functionName) {
            case "ADD" -> new AddFunction(arg0, arg1);
            case "SUB" -> new SubFunction(arg0, arg1);
            case "MUL" -> new MulFunction(arg0, arg1);
            case "DIV" -> new DivFunction(arg0, arg1);
            default -> throw new InvalidFunctionException(functionName);
        };
    }

    /**
     * Parses an argument expression.
     *
     * @param argExpression the argument expression to parse.
     * @return the content parsed from the argument expression (a reference or a literal).
     * @throws UnrecognizedEntryException if the argument expression is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the argument expression.
     */
    private Content parseArgumentExpression(String argExpression) throws UnrecognizedEntryException, InvalidFunctionException {
        if (argExpression.contains(";") && argExpression.charAt(0) != '\'') {
            String[] address = argExpression.split(";");
            return new Reference(Integer.parseInt(address[0].trim()), Integer.parseInt(address[1]), _linkedSpreadsheet);
        } else {
            return parseLiteral(argExpression);
        }
    }

    /**
     * Parses an interval function.
     *
     * @param functionName the name of the function.
     * @param rangeDescription the range description of the function.
     * @return the function parsed from the function specification.
     * @throws UnrecognizedEntryException if the function specification is not recognized.
     * @throws InvalidFunctionException if an invalid function is found in the function specification.
     * @throws FailedCellRangeCreationException if an invalid cell range is found in the function.
     */
    private Content parseIntervalFunction(String functionName, String rangeDescription) throws UnrecognizedEntryException, InvalidFunctionException, FailedCellRangeCreationException /* , more exceptions ? */ {
        CellRange argRange = _linkedSpreadsheet.createRange(rangeDescription);
        return switch (functionName) {
            case "CONCAT" -> new ConcatFunction(argRange);
            case "COALESCE" -> new CoalesceFunction(argRange);
            case "PRODUCT" -> new ProductFunction(argRange);
            case "AVERAGE" -> new AverageFunction(argRange);
            default -> throw new InvalidFunctionException(functionName);
        };
    }
}
