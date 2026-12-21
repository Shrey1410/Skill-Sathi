package com.skillsathi.backend.utility.config;

import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;

/**
 * Defines the configuration for JWT signing
 * Loads the public and private Key then uses RSA for signing the JWT Tokens
 */
@Configuration
public class JWTConfig {

    private static final Logger logger = LoggerFactory.getLogger(JWTConfig.class);

    private RSAPrivateKey privateKey;
    private RSAPublicKey publicKey;

    private String ERROR_LOADING_KEYS_MSG = "Could not Load RSA Public and Private keys.";

    @Value("${jwt.private-key}")
    private String privateKeyPem;

    @Value("${jwt.public-key}")
    private String publicKeyPem;

    /**
     * Loads the Public and Private Keys
     */
    @PostConstruct
    public void loadKeys() {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            this.privateKey = (RSAPrivateKey) keyFactory
                    .generatePrivate(new PKCS8EncodedKeySpec(decodePem(privateKeyPem)));
            this.publicKey = (RSAPublicKey) keyFactory.generatePublic(new X509EncodedKeySpec(decodePem(publicKeyPem)));
        } catch (Exception exception) {
            logger.error(ERROR_LOADING_KEYS_MSG);
            throw new IllegalArgumentException(ERROR_LOADING_KEYS_MSG);
        }
    }

    /**
     * Decodes the key
     * 
     * @param key RSA Base64 pem encoded Key
     * @return
     */
    private static byte[] decodePem(String key) {
        return Base64.getDecoder().decode(key);
    }

    @Bean
    JwtEncoder jwtEncoder() {
        RSAKey rsaKey = new RSAKey.Builder(publicKey)
                .privateKey(privateKey)
                .keyID("jwt-key-1")
                .build();
        JWKSource<SecurityContext> securityContext = new ImmutableJWKSet<>(new JWKSet(rsaKey));
        return new NimbusJwtEncoder(securityContext);
    }

    @Bean
    JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withPublicKey(publicKey).signatureAlgorithm(SignatureAlgorithm.RS256).build();
    }
}
