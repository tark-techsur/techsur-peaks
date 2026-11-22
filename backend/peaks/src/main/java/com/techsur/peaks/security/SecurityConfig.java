package com.techsur.peaks.security;

import java.net.URI;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.crypto.Ed25519Verifier;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.OctetKeyPair;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(a -> a.anyRequest().authenticated())
            .oauth2ResourceServer(o -> o.jwt(jwt -> {})).build();
    }

    @Bean
    JwtDecoder jwtDecoder(@Value("${neon.auth.url}") String authUrl) throws Exception {
        URI url = URI.create(authUrl);
        if (!"https".equals(url.getScheme()) || url.getHost() == null) {
            throw new IllegalArgumentException("NEON_AUTH_URL must be an HTTPS URL");
        }
        String origin = url.getScheme() + "://" + url.getAuthority();
        var jwks = JWKSourceBuilder.create(URI.create(authUrl.replaceAll("/+$", "") + "/.well-known/jwks.json").toURL()).build();
        return decoder(origin, jwks);
    }

    JwtDecoder decoder(String origin, JWKSource<SecurityContext> jwks) {
        var processor = new DefaultJWTProcessor<SecurityContext>() {
            @Override
            public JWTClaimsSet process(SignedJWT token, SecurityContext context) throws BadJOSEException, JOSEException {
                if (!JWSAlgorithm.EdDSA.equals(token.getHeader().getAlgorithm()) || token.getHeader().getKeyID() == null) {
                    throw new BadJOSEException("Unsupported algorithm or missing key ID");
                }
                var matcher = new JWKMatcher.Builder().keyID(token.getHeader().getKeyID()).build();
                for (var key : jwks.get(new JWKSelector(matcher), context)) {
                    if (key instanceof OctetKeyPair publicKey && !publicKey.isPrivate()
                            && token.verify(new Ed25519Verifier(publicKey))) {
                        try {
                            return token.getJWTClaimsSet();
                        } catch (java.text.ParseException ex) {
                            throw new BadJOSEException("Invalid claims", ex);
                        }
                    }
                }
                throw new BadJOSEException("Invalid token signature");
            }
        };
        var decoder = new NimbusJwtDecoder(processor);
        OAuth2TokenValidator<Jwt> audience = jwt -> jwt.getAudience().contains(origin)
            ? OAuth2TokenValidatorResult.success()
            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Invalid audience", null));
        OAuth2TokenValidator<Jwt> expiration = jwt -> jwt.getExpiresAt() != null
            ? OAuth2TokenValidatorResult.success()
            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Missing expiration", null));
        OAuth2TokenValidator<Jwt> subject = jwt -> jwt.getSubject() != null && !jwt.getSubject().isBlank()
            ? OAuth2TokenValidatorResult.success()
            : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "Missing subject", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefaultWithIssuer(origin), audience, subject, expiration));
        return decoder;
    }
}
