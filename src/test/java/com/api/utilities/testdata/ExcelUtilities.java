package com.api.utilities.testdata;

import com.ui.base.BaseUtility;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.FileInputStream;
import java.io.IOException;

public class ExcelUtilities extends BaseUtility {

    private static Workbook workbook;
    private static Sheet sheet;

    //Load Excel File
    public static void loadExcelFile(String filePath,String sheetName) throws IOException {

        FileInputStream file = new FileInputStream(filePath);
        workbook = new XSSFWorkbook(file);
        sheet = workbook.getSheet(sheetName);

    }

    //Get Excel Data as String
    public static String getCellData(int row, int col) {

        Cell cell = sheet.getRow(row).getCell(col);

        if (cell.getCellType() == CellType.STRING) {
            return cell.getStringCellValue();
        }
        else if (cell.getCellType() == CellType.NUMERIC) {
            return String.valueOf(cell.getNumericCellValue());
        }

        return "";

    }

    //Get Total Rows
    public static int getTotalRows(){return sheet.getPhysicalNumberOfRows();}

    //Close The Workbook
    public static void closeWorkbook() throws IOException { workbook.close(); }


}
