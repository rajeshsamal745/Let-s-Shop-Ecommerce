package utils;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ShoppingExcel {
    public static List<Object[]> readShoppingData(String filePath) throws IOException {
        List<Object[]> data = new ArrayList<>();
        FileInputStream fis = null;
        Workbook workbook = null;

        try {
            // Open the Excel file
            File file = new File(filePath);
            if (!file.exists()) {
                throw new IOException("File not found: " + filePath);
            }

            fis = new FileInputStream(file);
            workbook = new XSSFWorkbook(fis);

            // Get the sheet named "Sheet1"
            Sheet sheet = workbook.getSheet("Sheet1");
            if (sheet == null) {
                throw new IOException("Sheet 'Sheet1' not found in the Excel file.");
            }

            // Skip header row
            Row headerRow = sheet.getRow(0);
            if (headerRow == null) {
                throw new IOException("Header row is null. Please check the Excel file.");
            }

            // Read data starting from row 1
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row != null) {
                    String email = "";
                    String password = "";
                    String productName = "";
                    String nameOnCard = "";
                    String cvv = "";
                    String country = "";

                    // Read email
                    Cell emailCell = row.getCell(0);
                    if (emailCell != null) {
                        email = emailCell.getStringCellValue().trim();
                    }

                    // Read password
                    Cell passwordCell = row.getCell(1);
                    if (passwordCell != null) {
                        password = passwordCell.getStringCellValue().trim();
                    }

                    // Read product name
                    Cell productNameCell = row.getCell(2);
                    if (productNameCell != null) {
                        productName = productNameCell.getStringCellValue().trim();
                    }

                    // Read name on card
                    Cell nameOnCardCell = row.getCell(3);
                    if (nameOnCardCell != null) {
                        nameOnCard = nameOnCardCell.getStringCellValue().trim();
                    }

                    // Read CVV
                    Cell cvvCell = row.getCell(4);
                    if (cvvCell != null) {
                        switch (cvvCell.getCellType()) {
                            case STRING:
                                cvv = cvvCell.getStringCellValue().trim();
                                break;
                            case NUMERIC:
                                cvv = String.valueOf((int) cvvCell.getNumericCellValue());
                                break;
                            default:
                                throw new RuntimeException("Unsupported cell type for CVV: " + cvvCell.getCellType());
                        }
                    }

                    // Read country
                    Cell countryCell = row.getCell(5);
                    if (countryCell != null) {
                        country = countryCell.getStringCellValue().trim();
                    }

                    // Add data as an Object array to the list
                    if (!email.isEmpty() && !password.isEmpty() && !productName.isEmpty()) {
                        data.add(new Object[]{email, password, productName, nameOnCard, cvv, country});
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading Excel file: " + e.getMessage());
            throw e; // Re-throw the exception to fail the test
        } finally {
            // Close resources
            if (workbook != null) {
                workbook.close();
            }
            if (fis != null) {
                fis.close();
            }
        }

        return data;
    }
}