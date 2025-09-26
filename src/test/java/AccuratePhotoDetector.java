import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.text.PDFTextStripper;

import java.awt.image.BufferedImage;
import java.io.File;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AccuratePhotoDetector {
    public static void main(String[] args) {
        String pdfPath = "./resources/530360280827.pdf"; // Update to your path

        try (PDDocument document = PDDocument.load(new File(pdfPath))) {
            PDFRenderer renderer = new PDFRenderer(document);
            PDFTextStripper textStripper = new PDFTextStripper();

            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, 300, ImageType.RGB);

                // Define fixed photo box dimensions (2.75cm x 3.39cm)
                int boxWidth = (int)(2.75 * 118.11);  // ≈ 325px
                int boxHeight = (int)(3.39 * 118.11); // ≈ 400px
                int x = 1700; // estimated position — adjust if needed
                int y = 330;

                BufferedImage photoBox = image.getSubimage(x, y, boxWidth, boxHeight);
                boolean isBlank = isMostlyWhite(photoBox);

                textStripper.setStartPage(page + 1);
                textStripper.setEndPage(page + 1);
                String text = textStripper.getText(document);
                String seatNo = extractSeatNumber(text);

                if (isBlank) {
                    System.out.println("❌ Photo MISSING for Seat No: " + seatNo + " | Page: " + (page + 1));
                } else {
                    System.out.println("✅ Photo present for Seat No: " + seatNo + " | Page: " + (page + 1));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static boolean isMostlyWhite(BufferedImage img) {
        int whitePixelThreshold = 250;
        int whitePixels = 0;
        int totalPixels = img.getWidth() * img.getHeight();

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                if (r > whitePixelThreshold && g > whitePixelThreshold && b > whitePixelThreshold) {
                    whitePixels++;
                }
            }
        }

        double whiteRatio = whitePixels * 100.0 / totalPixels;
        return whiteRatio > 98.5;  // If more than 98.5% pixels are pure white/light, photo is likely missing
    }

    private static String extractSeatNumber(String text) {
        Matcher matcher = Pattern.compile("PASSWORD\\s+(\\d{10})").matcher(text);
        return matcher.find() ? matcher.group(1) : "UNKNOWN";
    }
}
