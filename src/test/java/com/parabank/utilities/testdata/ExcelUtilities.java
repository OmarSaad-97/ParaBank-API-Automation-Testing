package com.parabank.utilities.testdata;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stateless helpers for reading .xlsx sheets.
 *
 * The first row of a sheet is the header. Every later row becomes a map of
 * header name to cell text, so tests read values by column name ("Amount")
 * instead of by column number.
 */
public final class ExcelUtilities {

    private ExcelUtilities() {
    }

    /**
     * Reads one worksheet. Blank rows are skipped.
     *
     * @param filePath  path to the .xlsx file
     * @param sheetName name of the worksheet
     * @return one map per data row, keyed by header name, with cell values as displayed text
     */
    public static List<Map<String, String>> readSheet(String filePath, String sheetName) {
        DataFormatter formatter = new DataFormatter();
        List<Map<String, String>> rows = new ArrayList<>();

        try (InputStream in = new FileInputStream(filePath);
             Workbook workbook = new XSSFWorkbook(in)) {

            Sheet sheet = workbook.getSheet(sheetName);
            if (sheet == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' not found in " + filePath);
            }

            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                throw new IllegalArgumentException("Sheet '" + sheetName + "' has no header row");
            }

            int columnCount = headerRow.getLastCellNum();
            String[] headers = new String[columnCount];
            for (int c = 0; c < columnCount; c++) {
                headers[c] = formatter.formatCellValue(headerRow.getCell(c)).trim();
            }

            for (int r = sheet.getFirstRowNum() + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }

                Map<String, String> values = new LinkedHashMap<>();
                boolean blank = true;
                for (int c = 0; c < columnCount; c++) {
                    String value = formatter.formatCellValue(row.getCell(c)).trim();
                    values.put(headers[c], value);
                    if (!value.isEmpty()) {
                        blank = false;
                    }
                }

                if (!blank) {
                    rows.add(values);
                }
            }

        } catch (IOException e) {
            throw new UncheckedIOException("Could not read Excel file: " + filePath, e);
        }

        return rows;
    }
}
