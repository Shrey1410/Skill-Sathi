package com.skillsathi.backend.auth.config;

import java.io.FileInputStream;
import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

/**
 * Configuration class for firebase integration
 */
@Configuration
public class FirebaseConfig {

    @Value("${app.firebase.service-account-key}")
    private String serviceAccountKeyPath;

    @Value("${app.firebase.project-id}")
    private String projectId;

    @Bean
    FirebaseApp firebaseApp() throws IOException {

        FileInputStream serviceAccount = new FileInputStream(serviceAccountKeyPath);

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                .setProjectId(projectId)
                .build();

        return FirebaseApp.initializeApp(options);
    }
}
