package com.photo.detector;

import java.io.*;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class CapacityCheck {
    public static void main(String[] args) throws Exception {
        String studentFile = "C:\\Users\\User\\Desktop\\ssd june 2025\\HallticketDataSSD.xlsx";
        String centerFile = "C:\\Users\\User\\Desktop\\ssd june 2025\\center.xlsx";
        String outputFile = "C:\\Users\\User\\Desktop\\ssd june 2025\\CapacityExceeded.xlsx";

        DataFormatter df = new DataFormatter();

        // 1) Load center capacity (per batch) into a map: centre -> capacity
        Map<String, Integer> capacityMap = new HashMap<>();
        try (Workbook centerWb = new XSSFWorkbook(new FileInputStream(centerFile))) {
            Sheet sheet = centerWb.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // skip header
                String centre = df.formatCellValue(row.getCell(8)).trim();
                String capStr = df.formatCellValue(row.getCell(14)).trim();
                if (!centre.isEmpty() && !capStr.isEmpty()) {
                    capacityMap.put(centre, Integer.parseInt(capStr));
                }
            }
        }

        // 2) Count students per centre and batch
        Map<String, Integer> countMap = new HashMap<>();
        try (Workbook studentWb = new XSSFWorkbook(new FileInputStream(studentFile))) {
            Sheet sheet = studentWb.getSheetAt(0);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String centre = df.formatCellValue(row.getCell(0)).trim();
                String batch = df.formatCellValue(row.getCell(6)).trim();
                if (!centre.isEmpty() && !batch.isEmpty()) {
                    String key = centre + "|" + batch;
                    countMap.put(key, countMap.getOrDefault(key, 0) + 1);
                }
            }
        }

        // 3) Write output: show any centre|batch where student count != capacity
        try (SXSSFWorkbook outWb = new SXSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(outputFile)) {

            Sheet outSheet = outWb.createSheet("CapacityMismatch");
            Row hdr = outSheet.createRow(0);
            hdr.createCell(0).setCellValue("Centre Code");
            hdr.createCell(1).setCellValue("Batch");
            hdr.createCell(2).setCellValue("Capacity");
            hdr.createCell(3).setCellValue("Allocated Count");

            int r = 1;
            for (Map.Entry<String, Integer> e : countMap.entrySet()) {
                String[] parts = e.getKey().split("\\|");
                String centre = parts[0];
                String batch = parts[1];
                Integer cap = capacityMap.get(centre);
                if (cap != null && e.getValue() > cap) {
                    Row row = outSheet.createRow(r++);
                    row.createCell(0).setCellValue(centre);
                    row.createCell(1).setCellValue(batch);
                    row.createCell(2).setCellValue(cap);
                    row.createCell(3).setCellValue(e.getValue());
                }
            }

            outWb.write(fos);
        }

        System.out.println("Capacity check completed. See " + outputFile);
    }
}
