package com.photo.detector;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.text.PDFTextStripper;

import org.bytedeco.opencv.opencv_core.Mat;
import org.bytedeco.opencv.opencv_core.RectVector;
import org.bytedeco.opencv.opencv_objdetect.CascadeClassifier;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class FaceDetectionInPhotoBox {

    public static void main(String[] args) throws Exception {
        String pdfPath = "src/main/resources/530360280827-53.pdf";
        String classifierPath = "src/main/resources/haarcascade_frontalface_default.xml";

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage pageImage = renderer.renderImageWithDPI(0, 300, ImageType.RGB);

            // Crop photo box region (adjust x/y if needed)
            int x = 1700, y = 330;
            int width = (int) (2.75 * 118.11);  // ≈ 325px
            int height = (int) (3.39 * 118.11); // ≈ 400px
            BufferedImage photoBox = pageImage.getSubimage(x, y, width, height);

            // Save temporary cropped image
            File tempImg = new File("photoBox.jpg");
            ImageIO.write(photoBox, "jpg", tempImg);

            // Load image into OpenCV
            Mat imageMat = org.bytedeco.opencv.global.opencv_imgcodecs.imread(tempImg.getAbsolutePath());
            CascadeClassifier faceDetector = new org.bytedeco.opencv.opencv_objdetect.CascadeClassifier(classifierPath);

            RectVector faces = new RectVector();
            faceDetector.detectMultiScale(imageMat, faces);

            // Extract seat number using PDFBox
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setStartPage(1);
            stripper.setEndPage(1);
            String text = stripper.getText(document);
            String seatNo = extractSeatNumber(text);

            if (faces.size() == 0) {
                System.out.println("❌ Photo MISSING (no face detected) for Seat No: " + seatNo);
            } else {
                System.out.println("✅ Photo present (face detected) for Seat No: " + seatNo);
            }

            tempImg.delete(); // Clean up
        }
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
