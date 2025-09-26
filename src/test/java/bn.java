import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class bn {

    public static void main(String[] args) throws IOException {
        String filePath = "./resources/530360280827.pdf";
        File file = new File(filePath);

        try (PDDocument document = PDDocument.load(file)) {
            PDFRenderer renderer = new PDFRenderer(document);
            PDFTextStripper textStripper = new PDFTextStripper();

            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, 300, ImageType.RGB);

                // Coordinates for photo box (adjust if needed)
                int x = 1700;  // top-right region (estimate for 300 DPI A4 layout)
                int y = 330;
                int width = (int) (2.75 * 118.11);  // ≈ 325
                int height = (int) (3.39 * 118.11); // ≈ 400

                BufferedImage photoRegion = image.getSubimage(x, y, width, height);

                boolean hasPhoto = containsNonWhitePixels(photoRegion);

                textStripper.setStartPage(page + 1);
                textStripper.setEndPage(page + 1);
                String pageText = textStripper.getText(document);

                String seatNo = extractSeatNumber(pageText);

                if (!hasPhoto) {
                    System.out.println("❌ Photo MISSING for seat no: " + seatNo);
                    System.out.println("File: " + file.getName() + ", Page: " + (page + 1));
                    System.out.println("-----------------------------");
                } else {
                    System.out.println("✅ Photo present for seat no: " + seatNo);
                }
            }
        }
    }

    private static boolean containsNonWhitePixels(BufferedImage img) {
        int whiteThreshold = 245;
        int nonWhiteCount = 0;
        int totalPixels = img.getWidth() * img.getHeight();

        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                if (r < whiteThreshold || g < whiteThreshold || b < whiteThreshold) {
                    nonWhiteCount++;
                }
            }
        }

        double percentNonWhite = (nonWhiteCount * 100.0) / totalPixels;
        return percentNonWhite > 1.5; // >1.5% pixels non-white = assume photo
    }

    private static String extractSeatNumber(String text) {
        Pattern pattern = Pattern.compile("PASSWORD\\s+(\\d+)");
        Matcher matcher = pattern.matcher(text);
        return matcher.find() ? matcher.group(1) : "Unknown";
    }
}
