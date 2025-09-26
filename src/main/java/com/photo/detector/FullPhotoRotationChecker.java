package com.photo.detector;

import java.io.File;
import java.io.FileOutputStream;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.Rect;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

public class FullPhotoRotationChecker {

    public static void main(String[] args) {
        String photoFolderPath = "F:\\CTIMAGES\\CTIMAGES\\CTIMAGES";
        String classifierPath = "src/main/resources/haarcascade_frontalface_default.xml";
        String excelOutputPath = "C:\\Users\\User\\Desktop\\PhotoRotationReport.xlsx";

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Photo Rotation Status");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Photo Name");
        header.createCell(1).setCellValue("Status");

        int rowNum = 1;

        File folder = new File(photoFolderPath);
        File[] imageFiles = folder.listFiles((dir, name) ->
                name.toLowerCase().endsWith(".jpg") ||
                name.toLowerCase().endsWith(".jpeg") ||
                name.toLowerCase().endsWith(".png")
        );

        if (imageFiles == null || imageFiles.length == 0) {
            System.out.println("❌ No images found.");
            return;
        }

        CascadeClassifier faceDetector = new CascadeClassifier(classifierPath);

        for (File imgFile : imageFiles) {
            Mat img = opencv_imgcodecs.imread(imgFile.getAbsolutePath());

            if (img.empty()) {
                System.out.println("⚠️ Cannot load: " + imgFile.getName());
                continue;
            }

            RectVector faces = new RectVector();
            faceDetector.detectMultiScale(img, faces);

            String status;

            if (faces.size() == 0) {
                System.out.println("❌ No face found in: " + imgFile.getName());
                status = "No Face Detected";
            } else {
                Rect face = faces.get(0);

                int imgCenterX = img.cols() / 2;
                int imgCenterY = img.rows() / 2;

                int faceCenterX = face.x() + face.width() / 2;
                int faceCenterY = face.y() + face.height() / 2;

                double aspectRatio = (double) face.width() / face.height();

                if (aspectRatio > 1.2) {
                    status = "Rotated (Sideways)";
                    System.out.println("↪️ SIDEWAYS: " + imgFile.getName());
                } else if (faceCenterY > imgCenterY + 40) {
                    status = "Rotated (Upside Down)";
                    System.out.println("🔄 UPSIDE DOWN: " + imgFile.getName());
                } else {
                    status = "Upright";
                    System.out.println("✅ Upright: " + imgFile.getName());
                }
            }

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(imgFile.getName());
            row.createCell(1).setCellValue(status);
        }

        try (FileOutputStream out = new FileOutputStream(excelOutputPath)) {
            workbook.write(out);
            workbook.close();
            System.out.println("✅ Excel report written to: " + excelOutputPath);
        } catch (Exception e) {
            System.out.println("❌ Failed to write Excel file.");
            e.printStackTrace();
        }

        System.out.println("✅ Rotation check complete.");
    }
}
