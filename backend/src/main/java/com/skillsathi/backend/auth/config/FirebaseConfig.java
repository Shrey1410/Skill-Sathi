package com.skillsathi.backend.auth.config;

import java.io.IOException;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

/**
 * FirebaseConfig
 */
@Configuration
public class FirebaseConfig {

    @Value("${app.firebase.service-account-key:serviceAccountKey.json}") 
    private String serviceAccountKeyPath;

    @Value("${app.firebase.project-id:}") 
    private String projectId;

    @Bean
    FirebaseApp firebaseApp() throws IOException {
        GoogleCredentials credentials;
        try (InputStream serviceAccount = new FileInputStream(serviceAccountKeyPath)) {
            credentials = GoogleCredentials.fromStream(serviceAccount);
        }

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(credentials)
                .setProjectId(projectId)
                .build();
        List<FirebaseApp> apps = FirebaseApp.getApps();
        return apps.isEmpty() ? FirebaseApp.initializeApp(options) : apps.get(0);
    }
}
