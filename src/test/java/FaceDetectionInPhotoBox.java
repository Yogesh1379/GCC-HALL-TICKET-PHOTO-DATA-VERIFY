//import static org.bytedeco.javacpp.opencv_core.*;

import java.awt.image.BufferedImage;
import java.io.File;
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

public class FaceDetectionInPhotoBox {

    public static void main(String[] args) throws Exception {
        String pdfPath = "src/main/resources/530360280827-53.pdf";
        String classifierPath = "src/main/resources/haarcascade_frontalface_default.xml"; // Download this from OpenCV

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            BufferedImage pageImage = renderer.renderImageWithDPI(0, 300, ImageType.RGB);

            // Crop photo box region
            int x = 1700, y = 330;
            int width = (int) (2.75 * 118.11);
            int height = (int) (3.39 * 118.11);
            BufferedImage photoBox = pageImage.getSubimage(x, y, width, height);

            // Save cropped image temporarily
            File photoFile = new File("photoBox.jpg");
            ImageIO.write(photoBox, "jpg", photoFile);

            // Load image with OpenCV
            Mat imageMat = opencv_imgcodecs.imread(photoFile.getAbsolutePath());
            @SuppressWarnings("resource")
			CascadeClassifier faceDetector = new CascadeClassifier(classifierPath);

            RectVector faces = new RectVector();
            faceDetector.detectMultiScale(imageMat, faces);

            // Extract seat number
            PDFTextStripper textStripper = new PDFTextStripper();
            textStripper.setStartPage(1);
            textStripper.setEndPage(1);
            String text = textStripper.getText(document);
            String seatNo = extractSeatNumber(text);

            if (faces.size() == 0) {
                System.out.println("❌ Photo MISSING (No face detected) for Seat No: " + seatNo);
            } else {
                System.out.println("✅ Photo present (Face detected) for Seat No: " + seatNo);
            }
        }
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
