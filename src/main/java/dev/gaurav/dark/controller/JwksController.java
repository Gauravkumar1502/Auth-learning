package dev.gaurav.dark.controller;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import dev.gaurav.dark.entity.JwtKey;
import dev.gaurav.dark.repository.JwtKeyRepository;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@RestController
public class JwksController {

    private final JwtKeyRepository jwtKeyRepository;

    public JwksController(JwtKeyRepository jwtKeyRepository) {
        this.jwtKeyRepository = jwtKeyRepository;
    }

    @Transactional(readOnly = true)
    @GetMapping(value = "/.well-known/jwks.json", produces = MediaType.APPLICATION_JSON_VALUE)
    public Map<String, Object> jwks() {
        try {
            List<Map<String, Object>> keyJson = jwtKeyRepository.findAllByRevokedFalse().stream()
                    .map(this::toRsaJwkPublic)
                    .map(RSAKey::toJSONObject)
                    .toList();
            return Map.of("keys", keyJson);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to build JWKS", e);
        }
    }

    private RSAKey toRsaJwkPublic(JwtKey key) {
        try {
            String pem = key.getPublicKeyPem()
                    .replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "")
                    .replaceAll("\\s", "");
            byte[] der = Base64.getDecoder().decode(pem);
            X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
            KeyFactory kf = KeyFactory.getInstance("RSA");
            PublicKey publicKey = kf.generatePublic(spec);
            return new RSAKey.Builder((RSAPublicKey) publicKey)
                    .keyID(key.getId().toString())
                    .algorithm(new com.nimbusds.jose.Algorithm(key.getAlgorithm()))
                    .build();
        } catch (Exception e) {
            throw new IllegalStateException("Invalid stored RSA public key", e);
        }
    }
}
