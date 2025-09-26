package com.photo.detector;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.*;

public class DuplicateSeatChecker1 {

    public static void main(String[] args) throws Exception {
        String inputFile = "C:\\Users\\User\\Desktop\\mumbai - Copy.xlsx";
        String outputFile = "C:\\Users\\User\\Desktop\\DuplicateSeatNumbers.xlsx";

        FileInputStream fis = new FileInputStream(inputFile);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);

        Map<String, List<String>> studentSeatMap = new HashMap<>();

        // Additional data for new condition
        Map<String, Set<String>> nameMotherCourseMap = new HashMap<>();
        Map<String, String[]> recordDataMap = new HashMap<>(); // for output details

        // Read each row starting from row 1 (skip header)
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String centreCode = getCellValue(row.getCell(0));
            String studentName = getCellValue(row.getCell(1));
            String motherName = getCellValue(row.getCell(4));
            String course = getCellValue(row.getCell(2));
            String studentId = getCellValue(row.getCell(5));
            String batch = getCellValue(row.getCell(6));
            String seatNumber = getCellValue(row.getCell(15));

            // === For Duplicate SeatNumber ===
            String key = studentId + "|" + centreCode + "|" + course + "|" + batch;
            studentSeatMap.computeIfAbsent(key, k -> new ArrayList<>()).add(seatNumber);

            // === For Same Name + Mother Name + Batch with Different Course ===
            String nmKey = studentName + "|" + motherName + "|" + batch;
            nameMotherCourseMap.computeIfAbsent(nmKey, k -> new HashSet<>()).add(course);

            // Store a record for output purposes
            if (!recordDataMap.containsKey(nmKey)) {
                recordDataMap.put(nmKey, new String[]{studentName, motherName, batch});
            }
        }

        workbook.close();
        fis.close();

        Workbook outWorkbook = new XSSFWorkbook();

        // === Write Duplicate Seat Numbers ===
        Sheet dupSheet = outWorkbook.createSheet("Duplicates");
        int rowIndex = 0;
        Row header = dupSheet.createRow(rowIndex++);
        header.createCell(0).setCellValue("StudentId");
        header.createCell(1).setCellValue("CentreCode");
        header.createCell(2).setCellValue("Course");
        header.createCell(3).setCellValue("Batch");
        header.createCell(4).setCellValue("SeatNumber");

        for (Map.Entry<String, List<String>> entry : studentSeatMap.entrySet()) {
            List<String> seatList = entry.getValue();
            if (seatList.size() > 1) {
                String[] parts = entry.getKey().split("\\|");
                if (parts.length < 4) continue;
                for (String seat : seatList) {
                    Row row = dupSheet.createRow(rowIndex++);
                    row.createCell(0).setCellValue(parts[0]); // studentId
                    row.createCell(1).setCellValue(parts[1]); // centreCode
                    row.createCell(2).setCellValue(parts[2]); // course
                    row.createCell(3).setCellValue(parts[3]); // batch
                    row.createCell(4).setCellValue(seat);
                }
            }
        }

        // === Write Condition: Same Name + Mother + Batch with different Course ===
        Sheet nameConflictSheet = outWorkbook.createSheet("SameNameDiffCourse");
        Row nameHeader = nameConflictSheet.createRow(0);
        nameHeader.createCell(0).setCellValue("StudentName");
        nameHeader.createCell(1).setCellValue("MotherName");
        nameHeader.createCell(2).setCellValue("Batch");
        nameHeader.createCell(3).setCellValue("Courses");

        int nameRowIndex = 1;
        for (Map.Entry<String, Set<String>> entry : nameMotherCourseMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                String[] details = recordDataMap.get(entry.getKey());
                Row row = nameConflictSheet.createRow(nameRowIndex++);
                row.createCell(0).setCellValue(details[0]); // StudentName
                row.createCell(1).setCellValue(details[1]); // MotherName
                row.createCell(2).setCellValue(details[2]); // Batch
                row.createCell(3).setCellValue(String.join(", ", entry.getValue())); // Courses
            }
        }

        FileOutputStream fos = new FileOutputStream(outputFile);
        outWorkbook.write(fos);
        fos.close();
        outWorkbook.close();

        System.out.println("Output generated: " + outputFile);
    }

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
