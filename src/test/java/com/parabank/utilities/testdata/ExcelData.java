package com.parabank.utilities.testdata;

import com.parabank.utilities.config.ConfigReader;
import org.junit.jupiter.params.provider.Arguments;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Test data sources backed by Excel. Each public method returns the arguments
 * for one JUnit @ParameterizedTest, and is referenced from a @MethodSource.
 *
 * Workbook location comes from config.properties (or the matching environment variables).
 */
public final class ExcelData {

    // Worksheet names in Data.xlsx
    public static final String DEPOSITS_SHEET = "Deposits";
    public static final String TRANSACTION_DATES_SHEET = "TransactionDates";

    private static final Path EXCEL_FILE = Paths.get(
                    ConfigReader.get("test.data.dir"),
                    ConfigReader.get("test.data.name"))
            .toAbsolutePath();

    private ExcelData() {
    }

    public static List<Map<String, String>> readSheet(String sheetName) {
        return ExcelUtilities.readSheet(EXCEL_FILE.toString(), sheetName);
    }

    /**
     * Arguments for APITests#testDeposit: caseId, accountId, amount, description.
     */
    public static Stream<Arguments> depositCases() {
        return readSheet(DEPOSITS_SHEET).stream()
                .map(row -> Arguments.of(
                        row.get("Case"),
                        Integer.parseInt(row.get("AccountId")),
                        Double.parseDouble(row.get("Amount")),
                        row.get("Description")));
    }

    /**
     * Arguments for APITests#testGetTransactionsByDate: caseId, searchDate, expectedDate.
     */
    public static Stream<Arguments> transactionDateCases() {
        return readSheet(TRANSACTION_DATES_SHEET).stream()
                .map(row -> Arguments.of(
                        row.get("Case"),
                        row.get("SearchDate"),
                        row.get("ExpectedDate")));
    }
}
