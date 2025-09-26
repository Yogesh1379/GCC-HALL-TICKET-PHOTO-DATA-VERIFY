package com.photo.detector;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

public class FaceDetectionInMultiplePDFsAndPagesWriteExcel {

    public static void main(String[] args) {
        String folderPath = "C:\\Users\\User\\Desktop\\GCC TBC MAY 2025 AUTO\\Marathi\\6";
        String classifierPath = "src/main/resources/haarcascade_frontalface_default.xml";
        String excelOutputPath = "C:\\Users\\User\\Desktop\\MissingPhotosReportAMRAVATIMarathi.xlsx";

        // Create Excel workbook
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Missing Photos");
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Seat Number");
        header.createCell(1).setCellValue("PDF File");

        int rowNum = 1;

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("❌ Folder not found: " + folderPath);
            return;
        }

        File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        if (pdfFiles == null || pdfFiles.length == 0) {
            System.out.println("❌ No PDF files found in: " + folderPath);
            return;
        }

        CascadeClassifier faceDetector = new CascadeClassifier(classifierPath);

        for (File pdfFile : pdfFiles) {
            try (PDDocument document = PDDocument.load(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(document);
                PDFTextStripper textStripper = new PDFTextStripper();
             System.out.println(pdfFile);
                int totalPages = document.getNumberOfPages();

                for (int pageIndex = 0; pageIndex < totalPages; pageIndex++) {
                    BufferedImage pageImage = renderer.renderImageWithDPI(pageIndex, 300, ImageType.RGB);

                    // Crop photo box
                    int x = 1700, y = 330;
                    int width = (int) (2.75 * 118.11);  // ≈ 325px
                    int height = (int) (3.39 * 118.11); // ≈ 400px
                    BufferedImage photoBox = pageImage.getSubimage(x, y, width, height);

                    // Save cropped image temporarily
                    File tempImage = new File("temp_photo.jpg");
                    ImageIO.write(photoBox, "jpg", tempImage);

                    // Face detection
                    Mat imageMat = opencv_imgcodecs.imread(tempImage.getAbsolutePath());
                    RectVector faces = new RectVector();
                    faceDetector.detectMultiScale(imageMat, faces);

                    // Extract seat number from current page
                    textStripper.setStartPage(pageIndex + 1);
                    textStripper.setEndPage(pageIndex + 1);
                    String pageText = textStripper.getText(document);
                    String seatNo = extractSeatNumber(pageText);

                    if (faces.size() == 0 && !seatNo.equals("UNKNOWN")) {
                        System.out.println("❌ Photo MISSING for Seat No: " + seatNo + " | File: " + pdfFile.getName());

                        // Write to Excel
                        Row row = sheet.createRow(rowNum++);
                        row.createCell(0).setCellValue(seatNo);
                        row.createCell(1).setCellValue(pdfFile.getName());
                    }

                    // Cleanup
                    tempImage.delete();
                }

            } catch (Exception e) {
                System.out.println("⚠️ Error processing: " + pdfFile.getName());
                e.printStackTrace();
            }
        }

        // Save Excel file
        try (FileOutputStream fileOut = new FileOutputStream(excelOutputPath)) {
            workbook.write(fileOut);
            System.out.println("✅ Excel report written to: " + excelOutputPath);
        } catch (Exception e) {
            System.out.println("❌ Failed to write Excel file.");
            e.printStackTrace();
        }
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
