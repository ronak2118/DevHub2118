package com.devHub.util;

import jakarta.servlet.http.Part;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ImageUtil {
    private static final Logger LOGGER = Logger.getLogger(ImageUtil.class.getName());
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB (example limit)
    private static final String[] ALLOWED_IMAGE_TYPES = {"image/jpeg", "image/png", "image/gif"};

    /**
     * Saves an uploaded image file to a specified directory.
     * Generates a unique filename using UUID to prevent conflicts.
     *
     * @param part The Servlet Part object representing the uploaded file.
     * @param uploadDir The absolute path to the directory where the image should be saved.
     * @return The generated unique filename (e.g., "abcd-efgh-1234.png") if successful, null otherwise.
     * @throws IOException If an I/O error occurs during saving.
     */
    public static String saveImage(Part part, String uploadDir) throws IOException {
        if (part == null || part.getSize() == 0) {
            LOGGER.warning("No file part or empty file received for saving.");
            return null;
        }

        String fileName = getFileName(part);
        if (fileName == null || fileName.isEmpty()) {
            LOGGER.warning("Could not determine filename from part.");
            return null;
        }

        // Validate file type and size
        if (!isValidImageType(part.getContentType())) {
            LOGGER.log(Level.WARNING, "Invalid image type: {0}", part.getContentType());
            throw new IOException("Invalid image file type. Only JPEG, PNG, GIF are allowed.");
        }
        if (part.getSize() > MAX_FILE_SIZE) {
            LOGGER.log(Level.WARNING, "File size {0} exceeds maximum allowed {1} bytes.", new Object[]{part.getSize(), MAX_FILE_SIZE});
            throw new IOException("File size exceeds maximum allowed (" + (MAX_FILE_SIZE / (1024 * 1024)) + " MB).");
        }

        // Create the upload directory if it doesn't exist
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            if (!dir.mkdirs()) {
                LOGGER.severe("Failed to create upload directory: " + uploadDir);
                throw new IOException("Failed to create upload directory.");
            }
        }

        String fileExtension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < fileName.length() - 1) {
            fileExtension = fileName.substring(dotIndex); // Includes the dot, e.g., ".png"
        }

        String uniqueFileName = UUID.randomUUID().toString() + fileExtension;
        Path filePath = Paths.get(uploadDir, uniqueFileName);

        try (InputStream input = part.getInputStream()) {
            Files.copy(input, filePath, StandardCopyOption.REPLACE_EXISTING);
            LOGGER.log(Level.INFO, "Image saved successfully: {0}", filePath.toString());
            return uniqueFileName;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error saving image file ''{0}'': {1}", new Object[]{fileName, e.getMessage()});
            throw e;
        }
    }

    /**
     * Extracts filename from the Content-Disposition header of the Part.
     *
     * @param part The Servlet Part.
     * @return The filename string.
     */
    private static String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] tokens = contentDisp.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return null;
    }

    /**
     * Checks if the uploaded file's content type is an allowed image type.
     *
     * @param contentType The content type of the uploaded file.
     * @return true if allowed, false otherwise.
     */
    public static boolean isValidImageType(String contentType) {
        if (contentType == null || contentType.isEmpty()) {
            return false;
        }
        for (String allowedType : ALLOWED_IMAGE_TYPES) {
            if (allowedType.equalsIgnoreCase(contentType)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Deletes an image file from the specified directory.
     *
     * @param uploadDir The absolute path to the directory where the image is stored.
     * @param fileName The name of the file to delete.
     * @return true if the file was deleted successfully, false otherwise.
     */
    public static boolean deleteImage(String uploadDir, String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            LOGGER.warning("Attempted to delete image with null or empty filename.");
            return false;
        }
        Path filePath = Paths.get(uploadDir, fileName);
        try {
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                LOGGER.log(Level.INFO, "Image file deleted: {0}", filePath.toString());
            } else {
                LOGGER.log(Level.WARNING, "Image file not found for deletion: {0}", filePath.toString());
            }
            return deleted;
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Error deleting image file ''{0}'': {1}", new Object[]{fileName, e.getMessage()});
            return false;
        }
    }
}