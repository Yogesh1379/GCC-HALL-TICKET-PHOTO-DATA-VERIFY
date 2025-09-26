package com.photo.detector;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.*;

public class DuplicateSeatChecker {

    public static void main(String[] args) throws Exception {
        // Paths for input and output Excel files
        String inputFile = "C:\\Users\\User\\Desktop\\mumbai.xlsx";
        String outputFile = "C:\\Users\\User\\Desktop\\DuplicateSeatNumbers.xlsx";

        // Open the Excel file
        FileInputStream fis = new FileInputStream(inputFile);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        // Map to store (studentId+centre+course+batch) → list of seat numbers
        Map<String, List<String>> studentSeatMap = new HashMap<>();

        // Read each row starting from row 1 (skip header)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            // Read values from first 5 columns
            String studentId = getCellValue(row.getCell(5));
            String centreCode = getCellValue(row.getCell(0));
            String course = getCellValue(row.getCell(2));
            String batch = getCellValue(row.getCell(6));
            String seatNumber = getCellValue(row.getCell(15));

            // Create a key like: "studentId|centre|course|batch"
            String key = studentId + "|" + centreCode + "|" + course + "|" + batch;

            // Store seat numbers under each key
            studentSeatMap.computeIfAbsent(key, k -> new ArrayList<>()).add(seatNumber);
        }

        workbook.close();
        fis.close();

        // Now, write duplicates (same student with multiple seat numbers) to output file
        Workbook outWorkbook = new XSSFWorkbook();
        Sheet outSheet = outWorkbook.createSheet("Duplicates");

        // Write header row
        int rowIndex = 0;
        Row header = outSheet.createRow(rowIndex++);
        header.createCell(0).setCellValue("StudentId");
        header.createCell(1).setCellValue("CentreCode");
        header.createCell(2).setCellValue("Course");
        header.createCell(3).setCellValue("Batch");
        header.createCell(4).setCellValue("SeatNumber");

        // Write only those entries where student has more than 1 seat number
        for (Map.Entry<String, List<String>> entry : studentSeatMap.entrySet()) {
            List<String> seatList = entry.getValue();

            if (seatList.size() > 1) {
                String[] parts = entry.getKey().split("\\|");

                if (parts.length < 4) {
                    System.out.println("Invalid key: " + entry.getKey()); // log it
                    continue; // skip this record
                }

                for (String seat : seatList) {
                    Row row = outSheet.createRow(rowIndex++);
                    row.createCell(0).setCellValue(parts[0]); // studentId
                    row.createCell(1).setCellValue(parts[1]); // centreCode
                    row.createCell(2).setCellValue(parts[2]); // course
                    row.createCell(3).setCellValue(parts[3]); // batch
                    row.createCell(4).setCellValue(seat);
                }
            }
        }

        // Save output Excel file
        FileOutputStream fos = new FileOutputStream(outputFile);
        outWorkbook.write(fos);
        fos.close();
        outWorkbook.close();

        System.out.println("Duplicates written to: " + outputFile);
    }

    // Converts Excel cell to String
    private static String getCellValue(Cell cell) {
        if (cell == null) return "";
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue().trim();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            case BOOLEAN -> String.valueOf(cell.getBooleanCellValue());
            default -> "";
        };
    }
}
