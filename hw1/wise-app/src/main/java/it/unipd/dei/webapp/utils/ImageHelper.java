package it.unipd.dei.webapp.utils;

import it.unipd.dei.webapp.resource.Message;
import jakarta.servlet.http.Part;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Paths;

/**
 * Utility class for handling image validation and storage.
 */
public final class ImageHelper {

    private static final int POSTER_WIDTH = 1200;
    private static final int POSTER_HEIGHT = 1765;
    public static final String UPLOAD_DIR = "uploads";

    private ImageHelper() {
        // Prevent instantiation of utility class
    }

    /**
     * Validates that the uploaded part is an image and matches the exact required dimensions.
     *
     * @param filePart The uploaded file part
     * @return null if valid, or a Message object containing the error
     */
    public static Message validatePosterDimensions(Part filePart) {
        if (filePart == null || filePart.getSize() == 0) {
            return null; // Nothing to validate
        }

        try (InputStream fileContent = filePart.getInputStream()) {
            BufferedImage image = ImageIO.read(fileContent);

            if (image == null) {
                return new Message("The uploaded file is not a valid image.", "E400", null);
            }

            if (image.getWidth() != POSTER_WIDTH || image.getHeight() != POSTER_HEIGHT) {
                return new Message(
                        String.format("Poster must be exactly %dx%d pixels. You uploaded %dx%d.",
                                POSTER_WIDTH, POSTER_HEIGHT, image.getWidth(), image.getHeight()),
                        "E400", null);
            }
        } catch (IOException e) {
            return new Message("Error reading the image file.", "E500", e.getMessage());
        }

        return null; // Image is perfectly valid
    }

    /**
     * Saves the validated poster to the server's upload directory.
     *
     * @param filePart        The uploaded file part
     * @param movieId         The ID of the movie (used for naming)
     * @param applicationPath The real path of the servlet context
     * @return The relative database path to the saved image
     * @throws IOException If the file cannot be written
     */
    public static String savePoster(Part filePart, int movieId, String applicationPath) throws IOException {
        String fileName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();

        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            extension = fileName.substring(dotIndex);
        }

        String newFileName = movieId + extension;
        String uploadFilePath = applicationPath + File.separator + UPLOAD_DIR;

        File uploadDir = new File(uploadFilePath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        String exactFilePath = uploadFilePath + File.separator + newFileName;
        filePart.write(exactFilePath);

        return UPLOAD_DIR + "/" + newFileName; // Return the path for the database
    }
}