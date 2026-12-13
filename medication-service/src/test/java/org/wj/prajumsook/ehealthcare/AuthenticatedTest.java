package org.wj.prajumsook.ehealthcare;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

/**
 * Every request issued by a subclass carries a staff (admin) bearer token, so
 * the existing CRUD tests exercise the authenticated path. Tests that need a
 * different identity override the Authorization header per request.
 */
public abstract class AuthenticatedTest {

  @BeforeEach
  void authenticateAsStaff() {
    RestAssured.requestSpecification = new RequestSpecBuilder()
        .addHeader("Authorization", "Bearer " + TestTokens.admin())
        .build();
  }

  @AfterEach
  void clearAuthentication() {
    RestAssured.requestSpecification = null;
  }
}
