package com.vncdc.probation.common;

import com.google.cloud.kms.v1.KeyManagementServiceClient;
import com.vncdc.probation.error.BussinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;


import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import com.google.cloud.kms.v1.AsymmetricSignResponse;
import com.google.cloud.kms.v1.Digest;
import com.google.protobuf.ByteString;
import java.security.MessageDigest;

@Component
public class JwtTokenProvider{

    @Autowired
    private KeyManagementServiceClient kmsClient;

    @Value("${app.kms.key-name}")
    private String keyName;

    private PublicKey publicKey;

    @PostConstruct
    public void init() throws Exception {
        com.google.cloud.kms.v1.PublicKey kmsPubKey = kmsClient.getPublicKey(keyName);

        String pem = kmsPubKey.getPem()
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replaceAll(System.lineSeparator(), "")
                .replace("-----END PUBLIC KEY-----", "")
                .trim();

        byte[] encoded = Base64.getDecoder().decode(pem);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        this.publicKey = keyFactory.generatePublic(new X509EncodedKeySpec(encoded));
    }

    public String generateToken(String userName) {
        try {
            long now = System.currentTimeMillis() / 1000;
            long exp = now + 604800;

            String header = Base64.getUrlEncoder().withoutPadding().encodeToString("{\"alg\":\"RS256\",\"typ\":\"JWT\"}".getBytes());
            String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                    String.format("{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}", userName, now, exp).getBytes());

            String dataToSign = header + "." + payload;

            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] hash = sha256.digest(dataToSign.getBytes(StandardCharsets.UTF_8));

            Digest digest = Digest.newBuilder()
                    .setSha256(ByteString.copyFrom(hash))
                    .build();

            AsymmetricSignResponse result = kmsClient.asymmetricSign(keyName, digest);

            byte[] signature = result.getSignature().toByteArray();

            return dataToSign + "." + Base64.getUrlEncoder().withoutPadding().encodeToString(signature);

        } catch (Exception e) {
            throw new BussinessException("Lỗi khi tạo Token với KMS: " + e.getMessage());
        }
    }

    public String getUserNameFromJWT(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(this.publicKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }
}
