package com.photo.detector;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.text.PDFTextStripper;
import org.bytedeco.opencv.global.opencv_imgcodecs;
import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

public class BatchFaceDetectionInPDFs {

    public static void main(String[] args) throws IOException {
        // Update folder path
        String folderPath = "C:\\Users\\User\\Desktop\\GCC TBC MAY 2025 AUTO\\pdf\\";
        String classifierPath = "src/main/resources/haarcascade_frontalface_default.xml";

        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("❌ PDF folder not found: " + folderPath);
            return;
        }

        File[] pdfFiles = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".pdf"));
        if (pdfFiles == null || pdfFiles.length == 0) {
            System.out.println("❌ No PDF files found in folder: " + folderPath);
            return;
        }

        CascadeClassifier faceDetector = new CascadeClassifier(classifierPath);

        for (File pdfFile : pdfFiles) {
            try (PDDocument document = PDDocument.load(pdfFile)) {
                PDFRenderer renderer = new PDFRenderer(document);
                BufferedImage pageImage = renderer.renderImageWithDPI(0, 300, ImageType.RGB);

                // Crop photo box region
                int x = 1700, y = 330;
                int width = (int) (2.75 * 118.11);
                int height = (int) (3.39 * 118.11);
                BufferedImage photoBox = pageImage.getSubimage(x, y, width, height);

                // Save cropped image temporarily
                File tempImage = new File("temp_photo.jpg");
                ImageIO.write(photoBox, "jpg", tempImage);

                // Detect face using OpenCV
                Mat imageMat = opencv_imgcodecs.imread(tempImage.getAbsolutePath());
                RectVector faces = new RectVector();
                faceDetector.detectMultiScale(imageMat, faces);

                // Extract seat number
                PDFTextStripper stripper = new PDFTextStripper();
                stripper.setStartPage(1);
                stripper.setEndPage(1);
                String text = stripper.getText(document);
                String seatNo = extractSeatNumber(text);

                if (faces.size() == 0) {
                    System.out.println("❌ Photo MISSING for Seat No: " + seatNo + " | File: " + pdfFile.getName());
                } else {
                    System.out.println("✅ Photo present for Seat No: " + seatNo + " | File: " + pdfFile.getName());
                }

                // Clean up temp image
                tempImage.delete();

            } catch (Exception e) {
                System.out.println("⚠️ Error processing file: " + pdfFile.getName());
                e.printStackTrace();
            }
        }
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
