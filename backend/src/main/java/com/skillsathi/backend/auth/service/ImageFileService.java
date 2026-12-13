package com.skillsathi.backend.auth.service;

import java.io.IOException;
import java.util.Map;

/** Defines image storage operations used by user profile management. */
public interface ImageFileService {

    /** Uploads image bytes and returns the provider's metadata. */
    Map<?, ?> uploadImage(byte[] bytes) throws IOException;

    /** Deletes an image by its provider-specific public ID. */
    Map<?, ?> deleteImage(String publicId) throws IOException;

}
