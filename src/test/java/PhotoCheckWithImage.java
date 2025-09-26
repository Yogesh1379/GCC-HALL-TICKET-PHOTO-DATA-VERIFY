import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.apache.pdfbox.rendering.ImageType;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class PhotoCheckWithImage {
    public static void main(String[] args) throws IOException {
        String filePath = "./resources/530360280827.pdf";
        File file = new File(filePath);

        try (PDDocument document = PDDocument.load(file)) {
            PDFRenderer renderer = new PDFRenderer(document);

            for (int page = 0; page < document.getNumberOfPages(); page++) {
                BufferedImage image = renderer.renderImageWithDPI(page, 300, ImageType.RGB);

                // Coordinates based on your image
                int x = 1700; // horizontal position of photo box (adjust as needed)
                int y = 350;  // vertical position of photo box (adjust as needed)
                int width = (int) (2.75 * 118.11);  // ≈ 325 pixels
                int height = (int) (3.39 * 118.11); // ≈ 400 pixels

                BufferedImage photoBox = image.getSubimage(x, y, width, height);

                boolean hasPhoto = containsNonWhitePixels(photoBox);
                if (!hasPhoto) {
                    System.out.println("Missing photo on page " + (page + 1));
                    System.out.println("File: " + file.getName());
                    System.out.println("----------------------");
                }
            }
        }
    }

    private static boolean containsNonWhitePixels(BufferedImage img) {
        int threshold = 240; // near white
        int nonWhitePixels = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;

                if (r < threshold || g < threshold || b < threshold) {
                    nonWhitePixels++;
                    if (nonWhitePixels > 100) return true; // assume photo present
                }
            }
        }
        return false;
    }
}
