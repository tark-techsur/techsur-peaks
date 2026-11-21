package com.techsur.peaks.security;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.Ed25519Signer;
import com.nimbusds.jose.jwk.Curve;
import com.nimbusds.jose.jwk.gen.OctetKeyPairGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.JwtException;
import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {
    @Test
    void verifiesNeonEd25519TokenAndRejectsWrongAudienceAndSignature() throws Exception {
        var key = new OctetKeyPairGenerator(Curve.Ed25519).keyID("test-key").generate();
        var wrongKey = new OctetKeyPairGenerator(Curve.Ed25519).keyID("test-key").generate();
        var decoder = new SecurityConfig().decoder("https://auth.example", (selector, context) -> List.of(key.toPublicJWK()));
        var now = Instant.now();
        var claims = new JWTClaimsSet.Builder().issuer("https://auth.example").audience("https://auth.example")
            .subject("user-123").issueTime(Date.from(now)).expirationTime(Date.from(now.plusSeconds(300))).build();
        var jwt = new SignedJWT(new JWSHeader.Builder(JWSAlgorithm.EdDSA).keyID("test-key").build(), claims);
        jwt.sign(new Ed25519Signer(key));
        assertEquals("user-123", decoder.decode(jwt.serialize()).getSubject());
        var wrongAudience = new SignedJWT(jwt.getHeader(), new JWTClaimsSet.Builder(claims).audience("https://other.example").build());
        wrongAudience.sign(new Ed25519Signer(key));
        assertThrows(JwtException.class, () -> decoder.decode(wrongAudience.serialize()));
        var noExpiry = new SignedJWT(jwt.getHeader(), new JWTClaimsSet.Builder(claims).expirationTime(null).build());
        noExpiry.sign(new Ed25519Signer(key));
        assertThrows(JwtException.class, () -> decoder.decode(noExpiry.serialize()));
        var wrongSignature = new SignedJWT(jwt.getHeader(), claims);
        wrongSignature.sign(new Ed25519Signer(wrongKey));
        assertThrows(JwtException.class, () -> decoder.decode(wrongSignature.serialize()));
    }
}
