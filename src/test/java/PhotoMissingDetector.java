import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.text.PDFTextStripper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhotoMissingDetector {
    public static void main(String[] args) {
        String pdfPath = "./resources/530360280827.pdf"; // Replace with your path

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            PDFTextStripper textStripper = new PDFTextStripper();

            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, 300, ImageType.RGB);

                // Define box size in pixels (2.75cm x 3.39cm @ 300DPI)
                int boxWidth = (int)(2.75 * 118.11);
                int boxHeight = (int)(3.39 * 118.11);

                // Approximate top-left coordinates (adjust as per layout)
                int x = 1700;
                int y = 330;

                BufferedImage cropped = image.getSubimage(x, y, boxWidth, boxHeight);
                boolean hasPhoto = containsNonWhitePixels(cropped);

                // Extract seat number from text
                textStripper.setStartPage(page + 1);
                textStripper.setEndPage(page + 1);
                String pageText = textStripper.getText(document);
                String seatNo = extractSeatNumber(pageText);

                if (!hasPhoto) {
                    System.out.println("❌ Photo missing for Seat No: " + seatNo + " | Page: " + (page + 1));
                } else {
                    System.out.println("✅ Photo present for Seat No: " + seatNo + " | Page: " + (page + 1));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean containsNonWhitePixels(BufferedImage image) {
        int whiteThreshold = 245;
        int nonWhite = 0;
        int total = image.getWidth() * image.getHeight();

        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int rgb = image.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                if (r < whiteThreshold || g < whiteThreshold || b < whiteThreshold) {
                    nonWhite++;
                    if ((nonWhite * 100.0 / total) > 1.5) return true;
                }
            }
        }
        return false;
    }

    private static String extractSeatNumber(String text) {
        Pattern pattern = Pattern.compile("PASSWORD\\s+(\\d{10})");
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
