package com.ewallet.paymentgateway.infrastructure.client;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

/**
 * PHAI khop chinh xac thuat toan voi SignatureUtil ben bank-simulator:
 * signingString = METHOD + "\n" + PATH (khong query string) + "\n" + TIMESTAMP + "\n" + BODY
 */
public final class HmacSignatureUtil {

    private HmacSignatureUtil() {}

    public static String hmacSha256Hex(String secret, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Khong the tinh HMAC", e);
        }
    }

    public static String buildSigningString(String method, String path, String timestamp, String body) {
        return method + "\n" + path + "\n" + timestamp + "\n" + (body == null ? "" : body);
    }

    public static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        byte[] ba = a.getBytes(StandardCharsets.UTF_8);
        byte[] bb = b.getBytes(StandardCharsets.UTF_8);
        if (ba.length != bb.length) return false;
        int result = 0;
        for (int i = 0; i < ba.length; i++) result |= ba[i] ^ bb[i];
        return result == 0;
    }
}
