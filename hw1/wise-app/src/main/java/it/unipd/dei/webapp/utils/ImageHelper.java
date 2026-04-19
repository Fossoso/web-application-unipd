package it.unipd.dei.webapp.utils;

import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.Part;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;
import java.util.UUID;

/**
 * Utility class for handling image validation and storage.
 */
public final class ImageHelper {

    /**
     * The required aspect ratio for the poster image.
     */
    private static final double POSTER_RATIO = 0.68;

    /**
     * The tolerance to apply to the actual aspect ratio.
     */
    private static final double TOLERANCE = 0.05;

    /**
     * The minimum width required for the poster image.
     */
    private static final int MIN_WIDTH = 600;

    /**
     * The folder to upload posters to.
     */
    public static final String UPLOAD_DIR = "uploads";

    private ImageHelper() {
        // Prevent instantiation of utility class
    }

    /**
     * Validates that the uploaded part is an image and matches the required dimensions.
     *
     * @param filePart the uploaded file part.
     * @return null if valid, or a Message object containing the error.
     */
    public static Message validatePoster(Part filePart) {
        // Nothing to validate
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        // Formats allowed
        String photoMediaType = filePart.getContentType();
        if (photoMediaType != null) {
            photoMediaType = photoMediaType.toLowerCase().trim();
        }
        boolean isValidMime = photoMediaType != null && (
            photoMediaType.equals("image/jpeg") ||
            photoMediaType.equals("image/png") ||
            photoMediaType.equals("image/webp")
        );

        if (!isValidMime) {
            return new Message( String.format("Unsupported MIME media type %s for poster.", photoMediaType), "E400", null);
        }

        // Obtain an InputStream to read Part bytes
        try (InputStream fileContent = filePart.getInputStream()) {
            // Read an image file
            BufferedImage image = ImageIO.read(fileContent);

            // Check if the file is actually an image
            if (image == null) {
                return new Message("The uploaded file is not a valid image.", "E400", null);
            }

            // Check minimum dimensions
            if (image.getWidth() < MIN_WIDTH) {
                return new Message(
                    String.format("Poster too small. Minimum size is %dpx.", MIN_WIDTH),
                    "E400", null);
            }

            double ratio = (double) image.getWidth() / image.getHeight();

            if (Math.abs(ratio - POSTER_RATIO) > TOLERANCE) {
                return new Message(
                    String.format("Invalid aspect ratio. Provide a vertical poster."),
                    "E400", null);
            }
        } catch (IOException e) {
            return new Message("Error reading the image file.", "E500", e.getMessage());
        }

        // Image is perfectly valid
        return null; 
    }

    /**
     * Saves the validated poster to the server's upload directory.
     *
     * @param filePart        the uploaded file part.
     * @param applicationPath the real path of the servlet context.
     * @return the unique name of the saved file (UUID-based).
     * @throws IOException if the file cannot be written.
     */
    public static String savePoster(Part filePart, String applicationPath) throws IOException {
        String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = fileName.substring(dotIndex).toLowerCase();
        }

        String newFileName = UUID.randomUUID().toString() + extension;
        String uploadFilePath = applicationPath + File.separator + UPLOAD_DIR;

        File uploadDir = new File(uploadFilePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String exactFilePath = uploadFilePath + File.separator + newFileName;
        filePart.write(exactFilePath);

        return newFileName;
    }

    /**
     * Delete the poster with the specified name.
     * 
     * @param posterName      the name of the poster to delete.
     * @param applicationPath the real path of the servlet context.
     */
    public static void deletePoster(String posterName, String applicationPath) {
        if (posterName == null || posterName.isEmpty()) return;

        File file = new File(applicationPath + File.separator + UPLOAD_DIR + File.separator + posterName);
        if (file.exists()) {
            file.delete();
        }
    }
}