package dev.gaurav.dark.security;

import dev.gaurav.dark.dto.TokenData;
import dev.gaurav.dark.entity.JwtKey;
import dev.gaurav.dark.entity.User;
import dev.gaurav.dark.enums.TokenType;
import dev.gaurav.dark.properties.JwtProperties;
import dev.gaurav.dark.repository.JwtKeyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jwt.SignedJWT;

import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JwtService {

    private final JwtProperties jwtProperties;
    private final UserDetailsService userDetailsService;
    private final JwtKeyRepository jwtKeyRepository;

    private volatile JwtKey activeKey;
    private volatile JwtEncoder encoder;

    public JwtService(
            JwtProperties jwtProperties,
            UserDetailsService userDetailsService,
            JwtKeyRepository jwtKeyRepository
    ) {
        this.jwtProperties = jwtProperties;
        this.userDetailsService = userDetailsService;
        this.jwtKeyRepository = jwtKeyRepository;

        // Initialize key and encoder in constructor
        loadOrCreateActiveKey();
    }

    private synchronized void loadOrCreateActiveKey() {
        log.info("Loading or creating active JWT key...");
        this.activeKey = jwtKeyRepository.findFirstByActiveTrueOrderByCreatedAtDesc()
                .orElseGet(this::generateAndPersistKey);

        log.info("Active JWT key loaded: {}", activeKey.getId());
        refreshEncoder();
    }

    private void refreshEncoder() {
        RSAKey rsaJwk = this.activeKey.toRsaJwk();
        this.encoder = new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaJwk)));
        log.info("JWT Encoder refreshed with key ID: {}", activeKey.getId());
    }

    @Scheduled(cron = "${app.jwt.key-rotation-cron}")
    public synchronized void rotateKeyIfNeeded() {
        log.info("Rotating JWT key...");
        this.activeKey = generateAndPersistKey();
        log.info("New JWT key created: {}", this.activeKey.getId());
        refreshEncoder();
    }

    private JwtKey generateAndPersistKey() {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            KeyPair kp = kpg.generateKeyPair();
            String privatePem = toPkcs8Pem(kp.getPrivate());
            String publicPem = toX509Pem(kp.getPublic());
            // Deactivate other keys (do not revoke automatically)
            var all = jwtKeyRepository.findAll();
            all.forEach(k -> {
                if (k.isActive()) {
                    k.setActive(false);
                }
            });
            jwtKeyRepository.saveAll(all);

            JwtKey key = JwtKey.builder()
                    .algorithm("RS256")
                    .publicKeyPem(publicPem)
                    .privateKeyPem(privatePem)
                    .active(true)
                    .revoked(false)
                    .build();
            return jwtKeyRepository.save(key);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to generate RSA key pair", e);
        }
    }

    public String generateAccessToken(User user) {
        return generateAccessToken(user, Map.of());
    }

    public String generateAccessToken(User user, Map<String, Object> additionalClaims) {
        Instant now = Instant.now();
        Instant exp = now.plus(jwtProperties.accessTtlMinutes(), ChronoUnit.MINUTES);
        String jti = UUID.randomUUID().toString();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .audience(List.of(jwtProperties.audience()))
                .issuedAt(now)
                .expiresAt(exp)
                .id(jti)
                .subject(user.getId().toString())
                .claim("username", user.getUsername())
                .claim("type", "access")
                .claim("authorities", user.getAuthorities().stream()
                        .map(Object::toString)
                        .collect(Collectors.toSet()));

        additionalClaims.forEach(claims::claim);

        JwsHeader headers = JwsHeader.with(SignatureAlgorithm.RS256)
                .type("JWT")
                .keyId(activeKey.getId().toString())
                .build();
        return this.encoder.encode(JwtEncoderParameters.from(headers, claims.build())).getTokenValue();
    }

    public TokenData generateRefreshToken(User user) {
        return generateRefreshToken(user, Map.of());
    }

    public TokenData generateRefreshToken(User user, Map<String, Object> additionalClaims) {
        Instant now = Instant.now();
        Duration expiresIn = Duration.ofDays(jwtProperties.refreshTtlDays());
        Instant exp = now.plus(expiresIn);
        String jti = UUID.randomUUID().toString();

        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .audience(List.of(jwtProperties.audience()))
                .issuedAt(now)
                .expiresAt(exp)
                .id(jti)
                .subject(user.getId().toString())
                .claim("type", "refresh");

        additionalClaims.forEach(claims::claim);

        JwsHeader headers = JwsHeader.with(SignatureAlgorithm.RS256)
                .type("JWT")
                .keyId(activeKey.getId().toString())
                .build();

        return new TokenData(TokenType.REFRESH,
                this.encoder.encode(JwtEncoderParameters.from(headers, claims.build())).getTokenValue(),
                jti,
                expiresIn
        );
    }

    public boolean isTokenValid(Jwt jwt) {
        if (!jwtProperties.issuer().equals(jwt.getIssuer().toString())) {
            log.debug("Token issuer mismatch");
            return false;
        }
        if (jwt.getAudience() == null ||
                jwt.getAudience().stream().noneMatch(jwtProperties.audience()::equals)) {
            log.debug("Token audience mismatch");
            return false;
        }
        return true;
    }

    public String extractUsername(String token) {
        Jwt jwt = decodeWithDbKeys(token);
        return jwt.getSubject();
    }

    public Authentication buildAuthentication(Jwt jwt) {
        String username = jwt.getSubject();
        UserDetails userDetails = userDetailsService.loadUserByUsername(username);
        @SuppressWarnings("unchecked")
        Collection<String> roles = (Collection<String>) jwt.getClaims().getOrDefault("authorities", List.of());
        return new UsernamePasswordAuthenticationToken(userDetails, null,
                roles.stream().map(SimpleGrantedAuthority::new).collect(Collectors.toSet()));
    }

    public Jwt decodeWithDbKeys(String token) {
        try {
            SignedJWT parsed = SignedJWT.parse(token);
            String kid = parsed.getHeader().getKeyID();
            if (kid == null) {
                throw new BadJwtException("Missing key ID (kid) in token header");
            }
            JwtKey jwtKey = jwtKeyRepository.findByIdAndRevokedFalse(UUID.fromString(kid))
                    .orElseThrow(() -> new BadJwtException("Key is revoked or does not exist"));

            NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey((RSAPublicKey) jwtKey.toPublicKey())
                    .signatureAlgorithm(SignatureAlgorithm.RS256).build();
            return decoder.decode(token);
        } catch (Exception e) {
            throw new BadJwtException("Token verification failed", e);
        }
    }

    private String toPkcs8Pem(PrivateKey privateKey) {
        String base64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(privateKey.getEncoded());
        return "-----BEGIN PRIVATE KEY-----\n" + base64 + "\n-----END PRIVATE KEY-----\n";
    }

    private String toX509Pem(PublicKey publicKey) {
        String base64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(publicKey.getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + base64 + "\n-----END PUBLIC KEY-----\n";
    }

    public Duration getTokenExpiryDuration() {
        return Duration.ofMinutes(jwtProperties.accessTtlMinutes());
    }

    public Duration getRefreshTokenExpiryDuration() {
        return Duration.ofDays(jwtProperties.refreshTtlDays());
    }
}
