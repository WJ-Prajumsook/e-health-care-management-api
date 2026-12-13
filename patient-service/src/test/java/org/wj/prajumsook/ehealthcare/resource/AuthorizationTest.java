package org.wj.prajumsook.ehealthcare.resource;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.wj.prajumsook.ehealthcare.TestTokens;
import org.wj.prajumsook.ehealthcare.model.Patient;

import static io.restassured.RestAssured.given;

/**
 * Proves the access-control contract of the patient service: no token is
 * rejected, a patient may only read their own records, and staff may read any.
 */
@QuarkusTest
@QuarkusTestResource(TestContainerResource.class)
public class AuthorizationTest {

  private Long patientId;

  @BeforeAll
  static void resetRestAssured() {
    RestAssured.requestSpecification = null;
  }

  @BeforeEach
  public void createPatient() {
    Patient patient = new Patient()
        .setFirstName("Alice")
        .setLastName("Nguyen")
        .setDateOfBirth("1984-04-12")
        .setEmail("alice@example.com")
        .setPhoneNumber("555-0101")
        .setAddress("1 Main Street")
        .setCity("Stockholm")
        .setGender("FEMALE")
        .setPatientType("PRIVATE");

    patient = given()
        .header("Authorization", "Bearer " + TestTokens.admin())
        .contentType(ContentType.JSON)
        .body(patient)
        .when().post("/ehealthcare/v1/patients")
        .then().statusCode(200)
        .extract().as(Patient.class);

    patientId = patient.getId();
  }

  @Test
  public void anonymousRequestIsRejected() {
    given().when()
        .get("/ehealthcare/v1/patients")
        .then().statusCode(401);
  }

  @Test
  public void invalidTokenIsRejected() {
    given()
        .header("Authorization", "Bearer not-a-real-token")
        .when().get("/ehealthcare/v1/patients")
        .then().statusCode(401);
  }

  @Test
  public void patientCanReadOwnRecord() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(patientId))
        .when().get("/ehealthcare/v1/patients/" + patientId)
        .then().statusCode(200)
        .body(org.hamcrest.Matchers.containsString("alice@example.com"));
  }

  @Test
  public void patientCannotReadAnotherPatient() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(patientId))
        .when().get("/ehealthcare/v1/patients/" + (patientId + 1))
        .then().statusCode(403);
  }

  @Test
  public void patientCannotListAllPatients() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(patientId))
        .when().get("/ehealthcare/v1/patients")
        .then().statusCode(403);
  }

  @Test
  public void patientCannotDeleteOwnRecord() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(patientId))
        .when().delete("/ehealthcare/v1/patients/" + patientId)
        .then().statusCode(403);
  }

  @Test
  public void doctorCanReadAnyPatient() {
    given()
        .header("Authorization", "Bearer " + TestTokens.doctor())
        .when().get("/ehealthcare/v1/patients/" + patientId)
        .then().statusCode(200);
  }
}
