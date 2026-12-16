package com.parabank.utilities.testdata;

import com.parabank.utilities.config.ConfigReader;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.params.provider.Arguments;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.parabank.utilities.testdata.ExcelUtilities.*;

public class ExcelData {
    private static final String EXCEL_PATH = Paths.get(
                    ConfigReader.get("test.data.dir"),
                    ConfigReader.get("test.data.name"))
            .toAbsolutePath()
            .toString();
    private static final String SHEET_NAME = ConfigReader.get("sheet.name");
    private static final int STARTING_ROW = ConfigReader.getInt("starting.row");
    private static final int ENDING_ROW = ConfigReader.getInt("ending.row");
    private static final int USERNAME_COL = 0;
    private static final int EMAIL_COL = 1;
    private static final int STATUS_COLUMN = ConfigReader.getInt("status.column");

    public ExcelData() {}

    public static Stream<Arguments> getUserData() throws IOException {
        List<Arguments> rows = new ArrayList<>();

        try {
            ExcelUtilities.loadExcelFile(EXCEL_PATH, SHEET_NAME);
        } catch (IOException e) {
            throw new IllegalStateException("Could not open Excel file: " + EXCEL_PATH, e);
        }

        try {

            //use this variable to get the whole sheet.
            int totalRows = ExcelUtilities.getTotalRows();

            for (int testNumber = STARTING_ROW-1 ; testNumber < ENDING_ROW; testNumber++) {
                String userName = ExcelUtilities.getCellData(testNumber, USERNAME_COL).trim();
                String userEmail = ExcelUtilities.getCellData(testNumber, EMAIL_COL).trim();

                if (userName.isEmpty() && userEmail.isEmpty()) {
                    continue; // skip blank rows
                }

                rows.add(Arguments.of(testNumber, userName, userEmail));
            }
        } finally {
            closeWorkbook();
        }

        return rows.stream();
    }

    public static void writeStatus( int testNumber, String status) throws IOException {

        Workbook workbook;
        try (FileInputStream in = new FileInputStream(EXCEL_PATH)) {
            workbook = new XSSFWorkbook(in);
        }

        try {
            Cell cell = workbook.getSheet(SHEET_NAME)
                    .getRow(testNumber)
                    .getCell(STATUS_COLUMN, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            cell.setCellValue(status);

            try (OutputStream out = new FileOutputStream(EXCEL_PATH)) {   // overwrite after the read is complete
                workbook.write(out);
            }

        }finally {
            closeWorkbook();
            System.out.println("\nTest " + testNumber + " Status: "+ status);
        }
    }




}
