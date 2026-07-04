package xxl.core;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

/** Parses spreadsheet files and cell-content expressions. */
final class Parser {
    private Spreadsheet linkedSpreadsheet;
    private final Calculator linkedCalculator;

    Parser(Spreadsheet spreadsheet) {
        linkedSpreadsheet = spreadsheet;
        linkedCalculator = null;
    }

    Parser(Calculator calculator) {
        linkedCalculator = calculator;
    }

    Spreadsheet parseFile(String filename)
            throws IOException,
                    UnrecognizedEntryException,
                    InvalidFunctionException,
                    FailedCellRangeCreationException {
        try (BufferedReader reader =
                Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            parseDimensions(reader);
            String line;
            while ((line = reader.readLine()) != null) {
                parseLine(line);
            }
        }
        return linkedSpreadsheet;
    }

    private void parseDimensions(BufferedReader reader)
            throws UnrecognizedEntryException, IOException {
        int rows = -1;
        int columns = -1;

        for (int i = 0; i < 2; i++) {
            String line = reader.readLine();
            if (line == null) {
                throw new UnrecognizedEntryException("Missing spreadsheet dimensions");
            }
            String[] dimension = line.split("=", -1);
            if (dimension.length != 2) {
                throw new UnrecognizedEntryException(line);
            }
            try {
                if ("linhas".equals(dimension[0])) {
                    rows = Integer.parseInt(dimension[1]);
                } else if ("colunas".equals(dimension[0])) {
                    columns = Integer.parseInt(dimension[1]);
                } else {
                    throw new UnrecognizedEntryException(line);
                }
            } catch (NumberFormatException e) {
                throw new UnrecognizedEntryException(line, e);
            }
        }

        if (rows <= 0 || columns <= 0 || linkedCalculator == null) {
            throw new UnrecognizedEntryException("Dimensões inválidas para a folha");
        }
        linkedSpreadsheet = linkedCalculator.createSpreadsheet(rows, columns);
    }

    private void parseLine(String line)
            throws UnrecognizedEntryException,
                    InvalidFunctionException,
                    FailedCellRangeCreationException {
        if (line.isBlank()) {
            return;
        }
        String[] components = line.split("\\|", -1);
        if (components.length != 2 || components[1].isEmpty()) {
            throw new UnrecognizedEntryException("Wrong format in line: " + line);
        }
        String[] address = components[0].split(";", -1);
        if (address.length != 2) {
            throw new UnrecognizedEntryException("Wrong address in line: " + line);
        }
        try {
            Content content = parseContent(components[1]);
            linkedSpreadsheet.insertContent(
                    Integer.parseInt(address[0]), Integer.parseInt(address[1]), content);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            throw new UnrecognizedEntryException("Wrong address in line: " + line, e);
        }
    }

    Content parseContent(String specification)
            throws UnrecognizedEntryException,
                    InvalidFunctionException,
                    FailedCellRangeCreationException {
        if (specification == null || specification.isEmpty()) {
            throw new UnrecognizedEntryException("Content cannot be empty");
        }
        return specification.charAt(0) == '='
                ? parseExpression(specification.substring(1))
                : parseLiteral(specification);
    }

    private Literal parseLiteral(String expression) throws UnrecognizedEntryException {
        if (expression == null || expression.isEmpty()) {
            throw new UnrecognizedEntryException("Literal cannot be empty");
        }
        if (expression.charAt(0) == '\'') {
            return new StringLiteral(expression.substring(1));
        }
        try {
            return new IntegerLiteral(Integer.parseInt(expression));
        } catch (NumberFormatException e) {
            throw new UnrecognizedEntryException("Número inválido: " + expression, e);
        }
    }

    private Content parseExpression(String expression)
            throws UnrecognizedEntryException,
                    InvalidFunctionException,
                    FailedCellRangeCreationException {
        if (expression == null || expression.isEmpty()) {
            throw new UnrecognizedEntryException("Expression cannot be empty");
        }
        if (expression.contains("(")) {
            return parseFunction(expression);
        }
        return parseReference(expression);
    }

    private Content parseReference(String expression) throws UnrecognizedEntryException {
        String[] address = expression.split(";", -1);
        if (address.length != 2) {
            throw new UnrecognizedEntryException(expression);
        }
        try {
            return new Reference(
                    Integer.parseInt(address[0].trim()),
                    Integer.parseInt(address[1].trim()),
                    linkedSpreadsheet);
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            throw new UnrecognizedEntryException(expression, e);
        }
    }

    private Content parseFunction(String specification)
            throws UnrecognizedEntryException,
                    InvalidFunctionException,
                    FailedCellRangeCreationException {
        int openParenthesis = specification.indexOf('(');
        if (openParenthesis <= 0
                || !specification.endsWith(")")
                || specification.indexOf('(', openParenthesis + 1) >= 0) {
            throw new UnrecognizedEntryException(specification);
        }
        String name = specification.substring(0, openParenthesis);
        String arguments = specification.substring(openParenthesis + 1, specification.length() - 1);
        if (arguments.isEmpty()) {
            throw new UnrecognizedEntryException(specification);
        }
        return arguments.contains(",")
                ? parseBinaryFunction(name, arguments)
                : parseIntervalFunction(name, arguments);
    }

    private Content parseBinaryFunction(String name, String argumentText)
            throws UnrecognizedEntryException, InvalidFunctionException {
        String[] arguments = argumentText.split(",", -1);
        if (arguments.length != 2 || arguments[0].isBlank() || arguments[1].isBlank()) {
            throw new UnrecognizedEntryException(argumentText);
        }
        Content first = parseArgument(arguments[0].trim());
        Content second = parseArgument(arguments[1].trim());
        return switch (name) {
            case "ADD" -> new AddFunction(first, second);
            case "SUB" -> new SubFunction(first, second);
            case "MUL" -> new MulFunction(first, second);
            case "DIV" -> new DivFunction(first, second);
            default -> throw new InvalidFunctionException(name);
        };
    }

    private Content parseArgument(String expression)
            throws UnrecognizedEntryException, InvalidFunctionException {
        if (expression == null || expression.isEmpty()) {
            throw new UnrecognizedEntryException("Function argument cannot be empty");
        }
        return expression.contains(";") && expression.charAt(0) != '\''
                ? parseReference(expression)
                : parseLiteral(expression);
    }

    private Content parseIntervalFunction(String name, String range)
            throws InvalidFunctionException, FailedCellRangeCreationException {
        CellRange argument = linkedSpreadsheet.createRange(range);
        return switch (name) {
            case "CONCAT" -> new ConcatFunction(argument);
            case "COALESCE" -> new CoalesceFunction(argument);
            case "PRODUCT" -> new ProductFunction(argument);
            case "AVERAGE" -> new AverageFunction(argument);
            default -> throw new InvalidFunctionException(name);
        };
    }
}
