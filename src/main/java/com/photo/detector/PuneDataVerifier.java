package com.photo.detector;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class PuneDataVerifier {
    static class Record {
        String centreCode;
        String course;
        String batchName;
        String studentName;
        String studentUniqueId;
        String studentId;
        String DePassward;
        
        Record(String centreCode, String course, String batchName,
               String studentName, String studentUniqueId, String studentId, String DePassward) {
            this.centreCode = centreCode;
            this.course = course;
            this.batchName = batchName;
            this.studentName = studentName;
            this.studentUniqueId = studentUniqueId;
            this.studentId = studentId;
            this.DePassward = DePassward;
        }
    }

    public static void main(String[] args) throws Exception {
        String inputFile = "C:\\Users\\User\\Desktop\\mumbai.xlsx";
        String outputFile = "C:\\Users\\User\\Desktop\\VerificationResultsmumbai.xlsx";

        // Read input workbook and sheet
        FileInputStream fis = new FileInputStream(inputFile);
        Workbook wb = WorkbookFactory.create(fis);
        Sheet sheet = wb.getSheetAt(0);

        // Parse header to find column indices
        Row header = sheet.getRow(0);
        Map<String, Integer> colIndex = new HashMap<>();
        for (Cell cell : header) {
            colIndex.put(cell.getStringCellValue().trim(), cell.getColumnIndex());
        }

        // Required column names
        String[] cols = {"Centrecode","Couser","BatchName","StudentName",
                         "StudentUniqueId","StudentId","DePassward"};
        for (String c : cols) {
            if (!colIndex.containsKey(c)) {
                System.err.println("Missing column: " + c);
                wb.close();
                return;
            }
        }

        // Read records
        List<Record> records = new ArrayList<>();
        for (int i = 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null) continue;
            records.add(new Record(
                getString(row, colIndex.get("Centrecode")),
                getString(row, colIndex.get("Couser")),
                getString(row, colIndex.get("BatchName")),
                getString(row, colIndex.get("StudentName")),
                getString(row, colIndex.get("StudentUniqueId")),
                getString(row, colIndex.get("StudentId")),
                getString(row, colIndex.get("DePassward"))
            ));
        }
        wb.close();

        // Prepare output workbook
        Workbook outWb = new XSSFWorkbook();

//        // Condition 1: Same student but different centre
//        writeCondition(outWb, "Condition1",
//            findBy(records, Record::studentUniqueId, (r1, r2) -> !r1.centreCode.equals(r2.centreCode)),
//            Arrays.asList("Centrecode","StudentUniqueId","CentreList"));

        // Condition 2: Same student same course same batch
        writeCondition(outWb, "Condition2",
            findBy(records, r -> r.studentUniqueId + "|" + r.course + "|" + r.batchName,
                     (r1, r2) -> true),
            Arrays.asList("StudentUniqueId","Course","BatchName","Count"));

        // Condition 3: Same student diff course same batch
        writeCondition(outWb, "Condition3",
            findBy(records, r -> r.studentUniqueId + "|" + r.batchName,
                     (r1, r2) -> !r1.course.equals(r2.course)),
            Arrays.asList("StudentUniqueId","BatchName","CourseList"));

        // Condition 4: Same seat number different student
        writeCondition(outWb, "Condition4",
            findBy(records, r -> r.studentId,
                     (r1, r2) -> !r1.studentUniqueId.equals(r2.studentUniqueId)),
            Arrays.asList("StudentId","StudentUniqueIdList"));

//        // Condition 5: DePassward contains space
//        writeCondition(outWb, "Condition5",
//            records.stream().filter(r -> r.DePassward.contains(" ")).toList(),
//            Arrays.asList("StudentUniqueId","DePassward"));

        // Condition 6: Duplicate student id
        writeCondition(outWb, "Condition6",
            findBy(records, r -> r.studentId,
                     (r1, r2) -> true),
            Arrays.asList("StudentId","Count"));

        // Condition 7: Same StudentUniqueId but different student name
        writeCondition(outWb, "Condition7",
            findBy(records, r -> r.studentUniqueId,
                     (r1, r2) -> !r1.studentName.equals(r2.studentName)),
            Arrays.asList("StudentUniqueId","NameList"));

        // Write output file
        FileOutputStream fos = new FileOutputStream(outputFile);
        outWb.write(fos);
        fos.close();
        outWb.close();

        System.out.println("Verification file generated: " + outputFile);
    }

    // Utility to get cell string
    private static String getString(Row row, int idx) {
        Cell c = row.getCell(idx);
        return (c == null) ? "" : c.toString().trim();
    }

    // Generic finder grouping
    private static <K> List<Map<String,Object>> findBy(List<Record> recs, java.util.function.Function<Record,K> keyGen,
                                                       java.util.function.BiPredicate<Record,Record> predicate) {
        Map<K, List<Record>> grouped = new HashMap<>();
        for (Record r : recs) grouped.computeIfAbsent(keyGen.apply(r), k -> new ArrayList<>()).add(r);
        List<Map<String,Object>> result = new ArrayList<>();
        for (Map.Entry<K, List<Record>> e : grouped.entrySet()) {
            List<Record> list = e.getValue();
            if (list.size() < 2) continue;
            // check all pairs
            boolean match = false;
            for (int i=0; i<list.size(); i++) {
                for (int j=i+1; j<list.size(); j++) {
                    if (predicate.test(list.get(i), list.get(j))) { match = true; break; }
                }
                if (match) break;
            }
            if (match) {
                Map<String,Object> map = new LinkedHashMap<>();
                map.put("key", e.getKey());
                map.put("records", list);
                result.add(map);
            }
        }
        return result;
    }

    // Write a condition sheet
    private static void writeCondition(Workbook wb, String sheetName,
                                       List<Map<String,Object>> data, List<String> headers) {
        Sheet sh = wb.createSheet(sheetName);
        int rownum = 0;
        // header
        Row hr = sh.createRow(rownum++);
        for (int i = 0; i < headers.size(); i++) hr.createCell(i).setCellValue(headers.get(i));
        // data rows
        for (Map<String,Object> entry : data) {
            Row r = sh.createRow(rownum++);
            // flatten based on headers
            for (int i = 0; i < headers.size(); i++) {
                String h = headers.get(i);
                Cell cell = r.createCell(i);
//                Object val =
                		// initialize to something (null is fine since you'll overwrite it in the switch)
                		Object val = null;

                		@SuppressWarnings("unchecked")
                		List<Record> recList = (List<Record>) entry.get("records");
                		Record first = recList.get(0);

                		switch (h) {
                		  case "Centrecode":
                		    val = first.centreCode;
                		    break;
                		  case "StudentUniqueId":
                		    val = entry.get("key").toString();
                		    break;
                		  case "Course":
                		    val = first.course;
                		    break;
                		  case "BatchName":
                		    val = first.batchName;
                		    break;
                		  case "Count":
                		    val = recList.size();
                		    break;
                		  default:
                		    val = entry.get("key").toString();
                		}

                		// now it's guaranteed to be set
                		cell.setCellValue(val.toString());

                cell.setCellValue(val.toString());
            }
        }
    }
}
