package org.wj.prajumsook.ehealthcare;

import io.smallrye.jwt.build.Jwt;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Set;

/**
 * Mints JWTs signed with the throw-away dev key pair committed under
 * {@code src/test/resources/jwt}. The matching public key is the one the
 * service verifies against in dev/test.
 */
public final class TestTokens {

  private static final PrivateKey SIGNING_KEY = loadSigningKey();

  private TestTokens() {
  }

  public static String admin() {
    return token("admin-1", "admin", null);
  }

  public static String doctor() {
    return token("doctor-1", "doctor", null);
  }

  public static String patient(long patientId) {
    return token("patient-" + patientId, "patient", patientId);
  }

  public static String token(String subject, String role, Long patientId) {
    var claims = Jwt.claims()
        .subject(subject)
        .issuer("ehealthcare-dev")
        .claim("groups", Set.of(role))
        .expiresIn(3600);
    if (patientId != null) {
      claims.claim("patientId", patientId);
    }
    return claims.sign(SIGNING_KEY);
  }

  private static PrivateKey loadSigningKey() {
    try (InputStream in = TestTokens.class.getClassLoader().getResourceAsStream("jwt/dev-privateKey.pem")) {
      if (in == null) {
        throw new IllegalStateException("jwt/dev-privateKey.pem is missing from the test classpath");
      }
      String pem = new String(in.readAllBytes(), StandardCharsets.UTF_8)
          .replace("-----BEGIN PRIVATE KEY-----", "")
          .replace("-----END PRIVATE KEY-----", "")
          .replaceAll("\\s", "");
      byte[] der = Base64.getDecoder().decode(pem);
      return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(der));
    } catch (Exception e) {
      throw new IllegalStateException("Unable to load the test signing key", e);
    }
  }
}
