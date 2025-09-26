package com.photo.detector;

import java.io.*;
import java.util.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class read_excel {
	 static String inputFile = "C:\\Users\\User\\Desktop\\mumbai - Copy.xlsx";
     static String outputFile = "C:\\Users\\User\\Desktop\\DuplicateSeatNumbers.xlsx";
    public static void main(String[] args) throws IOException {
//        String inputFile = "C:\\Users\\User\\Desktop\\mumbai - Copy.xlsx";
//        String outputFile = "C:\\Users\\User\\Desktop\\DuplicateSeatNumbers.xlsx";
        FileInputStream fis = new FileInputStream(inputFile);
        Workbook workbook = new XSSFWorkbook(fis);
        Sheet sheet = workbook.getSheetAt(0);
        DataFormatter df = new DataFormatter();
        Map<String, List<Row>> seatNumberMap = new HashMap<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            String seatNumber = df.formatCellValue(row.getCell(15)); 
            if (seatNumber == null || seatNumber.isEmpty()) continue;
            seatNumberMap.computeIfAbsent(seatNumber, k -> new ArrayList<>()).add(row);
            System.out.println(seatNumber);
            
        }
        Workbook workbook1 = new SXSSFWorkbook();
        IOUtils.setByteArrayMaxOverride(200000000);
        Sheet sheet1 = workbook1.createSheet("DuplicateSeats");
        Row header = sheet1.createRow(0);
        header.createCell(0).setCellValue("SeatNumber");
        header.createCell(1).setCellValue("Password");
        header.createCell(2).setCellValue("Institute Code");
        header.createCell(3).setCellValue("Institute Name");
        header.createCell(4).setCellValue("Student Name");
        header.createCell(5).setCellValue("StudentUniqueId");
        int rowIndex = 1;
        for (Map.Entry<String, List<Row>> entry : seatNumberMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (Row row : entry.getValue()) {
                    Row outRow = sheet1.createRow(rowIndex++);
                    outRow.createCell(0).setCellValue(entry.getKey());
                    outRow.createCell(1).setCellValue(df.formatCellValue(row.getCell(16))); 
                    outRow.createCell(2).setCellValue(df.formatCellValue(row.getCell(21))); 
                    outRow.createCell(3).setCellValue(df.formatCellValue(row.getCell(1))); 
                    outRow.createCell(4).setCellValue(df.formatCellValue(row.getCell(3))); 
                    outRow.createCell(5).setCellValue(df.formatCellValue(row.getCell(5))); 
                        
                }
            }
        }
        FileOutputStream fos = new FileOutputStream(outputFile);
        workbook1.write(fos);
        fos.close();
        workbook1.close();
        workbook.close();
        fis.close();
        System.out.println("Duplicate seat numbers written to: " + outputFile);
    }
}
