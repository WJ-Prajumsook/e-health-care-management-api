package org.wj.prajumsook.ehealthcare.resource;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.wj.prajumsook.ehealthcare.TestTokens;
import org.wj.prajumsook.ehealthcare.model.Appointment;

import static io.restassured.RestAssured.given;

/**
 * Appointment endpoints are staff-only except for the per-patient read, which
 * a patient may only invoke for their own patient id.
 */
@QuarkusTest
@QuarkusTestResource(TestContainerResource.class)
public class AuthorizationTest {

  private static final long PATIENT_ID = 4242L;

  @BeforeAll
  static void resetRestAssured() {
    RestAssured.requestSpecification = null;
  }

  @BeforeEach
  public void createAppointment() {
    Appointment appointment = new Appointment()
        .setDoctorId(11L)
        .setPatientId(PATIENT_ID)
        .setType("CHECKUP")
        .setStartDate("2026-01-10")
        .setEndDate("2026-01-10");

    given()
        .header("Authorization", "Bearer " + TestTokens.admin())
        .contentType(ContentType.JSON)
        .body(appointment)
        .when().post("/ehealthcare/v1/appointments")
        .then().statusCode(200);
  }

  @Test
  public void anonymousRequestIsRejected() {
    given().when()
        .get("/ehealthcare/v1/appointments")
        .then().statusCode(401);
  }

  @Test
  public void patientCanReadOwnAppointments() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(PATIENT_ID))
        .when().get("/ehealthcare/v1/appointments/patient/" + PATIENT_ID)
        .then().statusCode(200);
  }

  @Test
  public void patientCannotReadAnotherPatientsAppointments() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(PATIENT_ID))
        .when().get("/ehealthcare/v1/appointments/patient/" + (PATIENT_ID + 1))
        .then().statusCode(403);
  }

  @Test
  public void patientCannotListAllAppointments() {
    given()
        .header("Authorization", "Bearer " + TestTokens.patient(PATIENT_ID))
        .when().get("/ehealthcare/v1/appointments")
        .then().statusCode(403);
  }

  @Test
  public void doctorCanListAllAppointments() {
    given()
        .header("Authorization", "Bearer " + TestTokens.doctor())
        .when().get("/ehealthcare/v1/appointments")
        .then().statusCode(200);
  }
}
