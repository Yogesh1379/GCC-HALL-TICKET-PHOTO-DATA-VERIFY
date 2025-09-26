package com.photo.detector;

import java.io.*;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.util.IOUtils;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Hall_Ticket_Data_Verify_Final {
//    static String inputFile = "C:\\Users\\User\\Desktop\\mumbai - Copy.xlsx";
	 static String inputFile = "C:\\Users\\User\\Desktop\\ssd june 2025\\HallticketDataSSD.xlsx";
    static String outputFile = "C:\\Users\\User\\Desktop\\SSDDuplicateSeatNumbers1.xlsx";

    public static void main(String[] args) throws IOException {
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
        }

        Workbook workbook1 = new SXSSFWorkbook();
        IOUtils.setByteArrayMaxOverride(200000000);

        // Sheet 1: Duplicate Seat Numbers
        Sheet duplicateSheet = workbook1.createSheet("DuplicateSeats");
        Row header = duplicateSheet.createRow(0);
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
                    Row outRow = duplicateSheet.createRow(rowIndex++);
                    outRow.createCell(0).setCellValue(entry.getKey());
                    outRow.createCell(1).setCellValue(df.formatCellValue(row.getCell(16)));
                    outRow.createCell(2).setCellValue(df.formatCellValue(row.getCell(21)));
                    outRow.createCell(3).setCellValue(df.formatCellValue(row.getCell(1)));
                    outRow.createCell(4).setCellValue(df.formatCellValue(row.getCell(3)));
                    outRow.createCell(5).setCellValue(df.formatCellValue(row.getCell(5)));
                }
            }
        }
        System.out.println("Duplicate Seat Number Check");

        // Sheet 2: Same Student + Mother Name + Batch + CentreCode but different course
        Map<String, Set<String>> studentMap = new HashMap<>();
        Map<String, List<Row>> rowMap = new HashMap<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String studentName = df.formatCellValue(row.getCell(3)).trim();
            String motherName = df.formatCellValue(row.getCell(4)).trim();
            String batch = df.formatCellValue(row.getCell(6)).trim();
            String centreCode = df.formatCellValue(row.getCell(0)).trim();
            String course = df.formatCellValue(row.getCell(2)).trim();
            String StudentUniqueId = df.formatCellValue(row.getCell(5)).trim();

            if (studentName.isEmpty() || motherName.isEmpty() || batch.isEmpty() || centreCode.isEmpty() || StudentUniqueId.isEmpty())
                continue;

            String key = studentName + "|" + motherName + "|" + batch + "|" + centreCode +"|" +StudentUniqueId;

            studentMap.computeIfAbsent(key, k -> new HashSet<>()).add(course);
            rowMap.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
        }

        Sheet diffCourseSheet = workbook1.createSheet("SameStudentDiffCourse");
        Row head = diffCourseSheet.createRow(0);
        head.createCell(0).setCellValue("Student Name");
        head.createCell(1).setCellValue("Mother Name");
        head.createCell(2).setCellValue("Batch");
        head.createCell(3).setCellValue("Centre Code");
        head.createCell(4).setCellValue("Course");
        head.createCell(5).setCellValue("StudentUniqueId");

        int idx = 1;
        for (Map.Entry<String, Set<String>> entry : studentMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<Row> rows = rowMap.get(entry.getKey());
                for (Row r : rows) {
                    Row out = diffCourseSheet.createRow(idx++);
                    out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3)));
                    out.createCell(1).setCellValue(df.formatCellValue(r.getCell(4)));
                    out.createCell(2).setCellValue(df.formatCellValue(r.getCell(6)));
                    out.createCell(3).setCellValue(df.formatCellValue(r.getCell(0)));
                    out.createCell(4).setCellValue(df.formatCellValue(r.getCell(2)));
                    out.createCell(5).setCellValue(df.formatCellValue(r.getCell(5)));
                }
            }
        }
        System.out.println("Same Student + Mother Name + Batch + CentreCode but different course");

        // Sheet 3: Same Student + Mother Name + Batch + CentreCode + Course
        Map<String, List<Row>> sameStudentFullKeyMap = new HashMap<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String studentName = df.formatCellValue(row.getCell(3)).trim();
            String motherName = df.formatCellValue(row.getCell(4)).trim();
            String batch = df.formatCellValue(row.getCell(6)).trim();
            String centreCode = df.formatCellValue(row.getCell(0)).trim();
            String course = df.formatCellValue(row.getCell(2)).trim();

            if (studentName.isEmpty() || motherName.isEmpty() || batch.isEmpty() || centreCode.isEmpty() || course.isEmpty())
                continue;

            String fullKey = studentName + "|" + motherName + "|" + batch + "|" + centreCode + "|" + course;
            sameStudentFullKeyMap.computeIfAbsent(fullKey, k -> new ArrayList<>()).add(row);
        }

        Sheet sameStudentSheet = workbook1.createSheet("SameStudentSameCourse");
        Row sameHeader = sameStudentSheet.createRow(0);
        sameHeader.createCell(0).setCellValue("Student Name");
        sameHeader.createCell(1).setCellValue("Mother Name");
        sameHeader.createCell(2).setCellValue("Batch");
        sameHeader.createCell(3).setCellValue("Centre Code");
        sameHeader.createCell(4).setCellValue("Course");
        sameHeader.createCell(5).setCellValue("StudentUniqueId");

        int outIndex = 1;
        for (Map.Entry<String, List<Row>> entry : sameStudentFullKeyMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                for (Row r : entry.getValue()) {
                    Row or = sameStudentSheet.createRow(outIndex++);
                    or.createCell(0).setCellValue(df.formatCellValue(r.getCell(3)));
                    or.createCell(1).setCellValue(df.formatCellValue(r.getCell(4)));
                    or.createCell(2).setCellValue(df.formatCellValue(r.getCell(6)));
                    or.createCell(3).setCellValue(df.formatCellValue(r.getCell(0)));
                    or.createCell(4).setCellValue(df.formatCellValue(r.getCell(2)));
                    or.createCell(5).setCellValue(df.formatCellValue(r.getCell(5)));
                }
            }
        }
System.out.println("Same Student + Mother Name + Batch + CentreCode + Course");
        //  Sheet 4: Password Contains Space
        Sheet passwordSpaceSheet = workbook1.createSheet("PasswordWithSpace");
        Row passHeader = passwordSpaceSheet.createRow(0);
        passHeader.createCell(0).setCellValue("Student Name");
        passHeader.createCell(1).setCellValue("Seat number");
        passHeader.createCell(2).setCellValue("Password");

        int passRowIndex = 1;
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String password = df.formatCellValue(row.getCell(16));
            if (password.contains(" ")) {
                Row r = passwordSpaceSheet.createRow(passRowIndex++);
                r.createCell(0).setCellValue(df.formatCellValue(row.getCell(3))); 
                r.createCell(1).setCellValue(df.formatCellValue(row.getCell(15)));
                r.createCell(2).setCellValue(password);
            }
        }
System.out.println("Password Contains Space");
     // Sheet 5: Same Student + Mother Name in Different Centres
        Map<String, Set<String>> studentCentreMap = new HashMap<>();
        Map<String, List<Row>> studentCentreRows = new HashMap<>();

        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;

            String studentName = df.formatCellValue(row.getCell(3)).trim();
            String motherName = df.formatCellValue(row.getCell(4)).trim();
            String centreCode = df.formatCellValue(row.getCell(0)).trim();

            if (studentName.isEmpty() || motherName.isEmpty() || centreCode.isEmpty())
                continue;

            String key = studentName + "|" + motherName;
            studentCentreMap.computeIfAbsent(key, k -> new HashSet<>()).add(centreCode);
            studentCentreRows.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
        }

        Sheet diffCentreSheet = workbook1.createSheet("SameStudentDiffCentre");
        Row head5 = diffCentreSheet.createRow(0);
        head5.createCell(0).setCellValue("Student Name");
        head5.createCell(1).setCellValue("Mother Name");
        head5.createCell(2).setCellValue("Centre Code");
        head5.createCell(3).setCellValue("StudentUniqueId");
        head5.createCell(4).setCellValue("Batch");
        head5.createCell(5).setCellValue("Course");

        int diffCentreRow = 1;
        for (Map.Entry<String, Set<String>> entry : studentCentreMap.entrySet()) {
            if (entry.getValue().size() > 1) {
                List<Row> rows = studentCentreRows.get(entry.getKey());
                for (Row r : rows) {
                    Row out = diffCentreSheet.createRow(diffCentreRow++);
                    out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3))); // Student Name
                    out.createCell(1).setCellValue(df.formatCellValue(r.getCell(4))); // Mother Name
                    out.createCell(2).setCellValue(df.formatCellValue(r.getCell(0))); // Centre Code
                    out.createCell(3).setCellValue(df.formatCellValue(r.getCell(5))); // StudentUniqueId
                    out.createCell(4).setCellValue(df.formatCellValue(r.getCell(6))); // Batch
                    out.createCell(5).setCellValue(df.formatCellValue(r.getCell(2))); // Course
                }
            }
        }
        System.out.println("Same Student + Mother Name but Different CentreCode");
     // Sheet 6: Same StudentUniqueId but different Student Name
     Map<String, Set<String>> uniqueIdToNamesMap = new HashMap<>();
     Map<String, List<Row>> uniqueIdRowsMap = new HashMap<>();

     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String studentName = df.formatCellValue(row.getCell(3)).trim();
         String studentUniqueId = df.formatCellValue(row.getCell(5)).trim();

         if (studentName.isEmpty() || studentUniqueId.isEmpty()) continue;

         uniqueIdToNamesMap.computeIfAbsent(studentUniqueId, k -> new HashSet<>()).add(studentName);
         uniqueIdRowsMap.computeIfAbsent(studentUniqueId, k -> new ArrayList<>()).add(row);
     }

     Sheet idDiffStudentSheet = workbook1.createSheet("SameIDDiffStudent");
     Row head6 = idDiffStudentSheet.createRow(0);
     head6.createCell(0).setCellValue("Student Name");
     head6.createCell(1).setCellValue("StudentUniqueId");
     head6.createCell(2).setCellValue("Centre Code");
     head6.createCell(3).setCellValue("Batch");
     head6.createCell(4).setCellValue("Course");

     int idx6 = 1;
     for (Map.Entry<String, Set<String>> entry : uniqueIdToNamesMap.entrySet()) {
         if (entry.getValue().size() > 1) {
             List<Row> rows = uniqueIdRowsMap.get(entry.getKey());
             for (Row r : rows) {
                 Row out = idDiffStudentSheet.createRow(idx6++);
                 out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3))); // Student Name
                 out.createCell(1).setCellValue(df.formatCellValue(r.getCell(5))); // StudentUniqueId
                 out.createCell(2).setCellValue(df.formatCellValue(r.getCell(0))); // Centre Code
                 out.createCell(3).setCellValue(df.formatCellValue(r.getCell(6))); // Batch
                 out.createCell(4).setCellValue(df.formatCellValue(r.getCell(2))); // Course
             }
         }
     }

     System.out.println("Same StudentUniqueId but Different Student Names");
     // Sheet 7: Female in 5th Batch Check
     Sheet femaleFifthBatchSheet = workbook1.createSheet("FemaleIn5thBatch");
     Row header7 = femaleFifthBatchSheet.createRow(0);
     header7.createCell(0).setCellValue("Student Name");
     header7.createCell(1).setCellValue("Mother Name");
     header7.createCell(2).setCellValue("Batch");
     header7.createCell(3).setCellValue("Centre Code");
     header7.createCell(4).setCellValue("Gender");
     header7.createCell(5).setCellValue("StudentUniqueId");

     int index7 = 1;
     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String batch = df.formatCellValue(row.getCell(6)).trim();
         String gender = df.formatCellValue(row.getCell(14)).trim().toLowerCase();

         if (batch.matches(".*05") && gender.equals("female")) {
             Row r = femaleFifthBatchSheet.createRow(index7++);
             r.createCell(0).setCellValue(df.formatCellValue(row.getCell(3))); // Student Name
             r.createCell(1).setCellValue(df.formatCellValue(row.getCell(4))); // Mother Name
             r.createCell(2).setCellValue(batch); // Batch
             r.createCell(3).setCellValue(df.formatCellValue(row.getCell(0))); // Centre Code
             r.createCell(4).setCellValue(gender); // Gender
             r.createCell(5).setCellValue(df.formatCellValue(row.getCell(5))); // StudentUniqueId
         }
     }
     System.out.println("Female present in 5th Batch Checked");
     // Sheet 8: Same Student + Centre + Course but Different Batch
     Map<String, Set<String>> studentCentreCourseMap = new HashMap<>();
     Map<String, List<Row>> studentCentreCourseRows = new HashMap<>();

     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String studentName = df.formatCellValue(row.getCell(3)).trim();
         String centreCode = df.formatCellValue(row.getCell(0)).trim();
         String course = df.formatCellValue(row.getCell(2)).trim();
         String batch = df.formatCellValue(row.getCell(6)).trim();

         if (studentName.isEmpty() || centreCode.isEmpty() || course.isEmpty() || batch.isEmpty()) continue;

         String key = studentName + "|" + centreCode + "|" + course;

         studentCentreCourseMap.computeIfAbsent(key, k -> new HashSet<>()).add(batch);
         studentCentreCourseRows.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
     }

     Sheet diffBatchSheet = workbook1.createSheet("SameStudentDiffBatch");
     Row head8 = diffBatchSheet.createRow(0);
     head8.createCell(0).setCellValue("Student Name");
     head8.createCell(1).setCellValue("Centre Code");
     head8.createCell(2).setCellValue("Course");
     head8.createCell(3).setCellValue("Batch");
     head8.createCell(4).setCellValue("StudentUniqueId");

     int diffBatchRow = 1;
     for (Map.Entry<String, Set<String>> entry : studentCentreCourseMap.entrySet()) {
         if (entry.getValue().size() > 1) {
             List<Row> rows = studentCentreCourseRows.get(entry.getKey());
             for (Row r : rows) {
                 Row out = diffBatchSheet.createRow(diffBatchRow++);
                 out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3))); // Student Name
                 out.createCell(1).setCellValue(df.formatCellValue(r.getCell(0))); // Centre Code
                 out.createCell(2).setCellValue(df.formatCellValue(r.getCell(2))); // Course
                 out.createCell(3).setCellValue(df.formatCellValue(r.getCell(6))); // Batch
                 out.createCell(4).setCellValue(df.formatCellValue(r.getCell(5))); // StudentUniqueId
             }
         }
     }
     System.out.println("Same Student + Centre + Course but Different Batch");
     // Sheet 9: Same Centre name but Different center code
     Map<String, Set<String>> studentCentrenameMap = new HashMap<>();
     Map<String, List<Row>> studentCentrenameRows = new HashMap<>();

     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String centerName = df.formatCellValue(row.getCell(1)).trim();
         String centreCode = df.formatCellValue(row.getCell(0)).trim();
         
         if (centerName.isEmpty() || centreCode.isEmpty()) continue;

         String key = centerName ;
         studentCentrenameMap.computeIfAbsent(key, k -> new HashSet<>()).add(centreCode);
         studentCentrenameRows.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
     }

     Sheet DiffCenterCode = workbook1.createSheet("SameCenterDiffCenterCode");
     Row head9 = DiffCenterCode.createRow(0);
     head9.createCell(0).setCellValue("Center Name");
     head9.createCell(1).setCellValue("Centre Code");

     int diffcentreCoderow = 1;
     for (Map.Entry<String, Set<String>> entry : studentCentrenameMap.entrySet()) {
         if (entry.getValue().size() > 1) {
             List<Row> rows = studentCentrenameRows.get(entry.getKey());
             for (Row r : rows) {
                 Row out = DiffCenterCode.createRow(diffcentreCoderow++);
                 out.createCell(0).setCellValue(df.formatCellValue(r.getCell(1))); // center Name
                 out.createCell(1).setCellValue(df.formatCellValue(r.getCell(0))); // Centre Code
                
             }
         }
     }
     System.out.println("Same Centre name but Different center code");
  // Sheet 10: Same StudentUniqueId but Different Student Name
     Map<String, Set<String>> StudentUniqueIdMap = new HashMap<>();
     Map<String, List<Row>> StudentUniqueIdRows = new HashMap<>();

     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String StudentUniqueId = df.formatCellValue(row.getCell(5)).trim();
         String StudentName = df.formatCellValue(row.getCell(3)).trim();
         
         if (StudentUniqueId.isEmpty() || StudentName.isEmpty()) continue;

         String key = StudentUniqueId ;
         StudentUniqueIdMap.computeIfAbsent(key, k -> new HashSet<>()).add(StudentName);
         StudentUniqueIdRows.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
     }

     Sheet StudentName = workbook1.createSheet("SameStdUniIDDiffstdName");
     Row head10 = StudentName.createRow(0);
     head10.createCell(0).setCellValue("Student Name");
     head10.createCell(1).setCellValue("StudentUniqueId");

     int diffStudentNamerow = 1;
     for (Map.Entry<String, Set<String>> entry : StudentUniqueIdMap.entrySet()) {
         if (entry.getValue().size() > 1) {
             List<Row> rows = StudentUniqueIdRows.get(entry.getKey());
             for (Row r : rows) {
                 Row out = StudentName.createRow(diffStudentNamerow++);
                 out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3))); // Student Name
                 out.createCell(1).setCellValue(df.formatCellValue(r.getCell(5))); // StudentUniqueId
             }
         }
     }
     System.out.println("Same StudentUniqueId but Different Student Name");
  // Sheet 10: Same photoID but Different Student Name
     Map<String, Set<String>> StudentphotoIDMap = new HashMap<>();
     Map<String, List<Row>> StudentphotoIDRows = new HashMap<>();

     for (int i = 1; i <= sheet.getLastRowNum(); i++) {
         Row row = sheet.getRow(i);
         if (row == null) continue;

         String StudentphotoID = df.formatCellValue(row.getCell(20)).trim();
         String Student_Name = df.formatCellValue(row.getCell(3)).trim();
         
         if (StudentphotoID.isEmpty() || Student_Name.isEmpty()) continue;

         String key = StudentphotoID ;
         StudentphotoIDMap.computeIfAbsent(key, k -> new HashSet<>()).add(Student_Name);
         StudentphotoIDRows.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
     }

     Sheet Student_Name = workbook1.createSheet("SamePhotoIDDiffStdName");
     Row head11 = Student_Name.createRow(0);
     head11.createCell(0).setCellValue("Student Name");
     head11.createCell(1).setCellValue("photoID");

     int diffStudent_Namerow = 1;
     for (Map.Entry<String, Set<String>> entry : StudentphotoIDMap.entrySet()) {
         if (entry.getValue().size() > 1) {
             List<Row> rows = StudentphotoIDRows.get(entry.getKey());
             for (Row r : rows) {
                 Row out = Student_Name.createRow(diffStudent_Namerow++);
                 out.createCell(0).setCellValue(df.formatCellValue(r.getCell(3))); // Student Name
                 out.createCell(1).setCellValue(df.formatCellValue(r.getCell(20))); // photoID
             }
         }
     }
     System.out.println("Same Student photoID but Different Student Name");
        FileOutputStream fos = new FileOutputStream(outputFile);
        workbook1.write(fos);
        fos.close();
        workbook1.close();
        workbook.close();
        fis.close();

        System.out.println(" Output written to: " + outputFile);
    }
}
