import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SinglePagePhotoChecker {

    public static void main(String[] args) {
        String filePath = "./resources/530360280827-53.pdf"; // Update path as needed

        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            PDFTextStripper textStripper = new PDFTextStripper();

            // Only one page in this PDF
            BufferedImage image = renderer.renderImageWithDPI(0, 300, ImageType.RGB);

            // Coordinates and size of the photo box (in pixels @ 300 DPI)
            int x = 1700;
            int y = 330;
            int width = (int) (2.75 * 118.11);  // ≈ 325px
            int height = (int) (3.39 * 118.11); // ≈ 400px

            BufferedImage photoBox = image.getSubimage(x, y, width, height);
            boolean isBlank = isMostlyWhite(photoBox);

            // Extract seat number
            textStripper.setStartPage(1);
            textStripper.setEndPage(1);
            String text = textStripper.getText(document);
            String seatNo = extractSeatNumber(text);

            if (isBlank) {
                System.out.println("❌ Photo MISSING for Seat No: " + seatNo + " | File: " + new File(filePath).getName());
            } else {
                System.out.println("✅ Photo present for Seat No: " + seatNo + " | File: " + new File(filePath).getName());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean isMostlyWhite(BufferedImage img) {
        int whiteThreshold = 250;
        int whitePixels = 0;
        int total = img.getWidth() * img.getHeight();

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                if (r > whiteThreshold && g > whiteThreshold && b > whiteThreshold) {
                    whitePixels++;
                }
            }
        }

        double whiteRatio = whitePixels * 100.0 / total;
        return whiteRatio > 98.5;  // If over 98.5% is white, photo is likely missing
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
