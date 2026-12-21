package com.skillsathi.backend.auth.service.impl;

import java.io.IOException;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.cloudinary.Cloudinary;
import com.skillsathi.backend.auth.service.ImageFileService;

/**
 * Handle Image Upload and Delete from Cloudinary
 * CloudinaryService
 */
@Service
public class CloudinaryService implements ImageFileService {

    private static final Logger logger = LoggerFactory.getLogger(CloudinaryService.class);

    private final Cloudinary cloudinary;

    CloudinaryService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    /** Uploads validated profile bytes into the dedicated user_profile folder. */
    public Map<?, ?> uploadImage(byte[] bytes) throws IOException {
        try {
            return cloudinary.uploader().upload(bytes,
                    Map.of("resource_type", "image", "folder", "user_profile"));
        } catch (IOException exception) {
            logger.error("Cloudinary image upload failed", exception);
            throw exception;
        }
    }

    /** Deletes by Cloudinary public ID and invalidates cached copies. */
    public Map<?, ?> deleteImage(String publicId) throws IOException {
        try {
            return cloudinary.uploader().destroy(publicId,
                    Map.of("resource_type", "image", "invalidate", true));
        } catch (IOException exception) {
            logger.error("Cloudinary image deletion failed for public ID {}", publicId, exception);
            throw exception;
        }
    }

}
