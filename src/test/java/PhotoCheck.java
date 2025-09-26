import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PhotoCheck {
    public static void main(String[] args) {
        String filePath = "./resources/530360280827.pdf"; // update path as needed
        File pdfFile = new File(filePath);

        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper pdfStripper = new PDFTextStripper();
            String text = pdfStripper.getText(document);

            // Split by occurrences of "CANDIDATE'S NAME"
            String[] hallTickets = text.split("(?=CANDIDATE'S NAME)");

            for (String hallTicket : hallTickets) {
                if (hallTicket.contains("PLEASE AFFIX")
                        || hallTicket.contains("PASSPORT SIZE")
                        || hallTicket.contains("PHOTOGRAPH")) {
                    // Extract seat number
                    Pattern pattern = Pattern.compile("PASSWORD\\s+(\\d+)");
                    Matcher matcher = pattern.matcher(hallTicket);
                    String seatNo = matcher.find() ? matcher.group(1) : "Unknown";

                    System.out.println("Missing photo found:");
                    System.out.println("Seat No: " + seatNo);
                    System.out.println("PDF File: " + pdfFile.getName());
                    System.out.println("---------------------------");
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading PDF: " + e.getMessage());
        }
    }
}
