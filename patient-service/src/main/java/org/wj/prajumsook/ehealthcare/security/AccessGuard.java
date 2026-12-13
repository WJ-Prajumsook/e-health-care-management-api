package org.wj.prajumsook.ehealthcare.security;

import org.eclipse.microprofile.jwt.JsonWebToken;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.ForbiddenException;
import java.util.Set;

/**
 * Row-level authorization, layered on top of the role checks declared with
 * {@link javax.annotation.security.RolesAllowed}.
 *
 * <p>Staff ({@code admin}, {@code doctor}) may read any patient's data. A
 * caller holding the {@code patient} role may only read records belonging to
 * the patient id carried in their own token ({@code patientId} claim).
 */
@ApplicationScoped
public class AccessGuard {

  @Inject
  JsonWebToken jwt;

  public boolean isStaff() {
    Set<String> groups = jwt.getGroups();
    return groups != null && (groups.contains("admin") || groups.contains("doctor"));
  }

  /**
   * Allows staff unconditionally and a patient only when the record belongs
   * to them. Anything else is a 403 - it must not be a 404, so that response
   * codes do not leak whether a record exists.
   */
  public void requireStaffOrSelf(Long patientId) {
    if (isStaff()) {
      return;
    }
    Long claimedPatientId = claimedPatientId();
    if (patientId == null || !patientId.equals(claimedPatientId)) {
      throw new ForbiddenException("Not allowed to access this patient's records");
    }
  }

  /**
   * The patientId claim may surface as a JSON-P number, a JDK number or a
   * string depending on how the token was produced, so parse defensively.
   */
  private Long claimedPatientId() {
    Object claim = jwt.getClaim("patientId");
    if (claim == null) {
      return null;
    }
    try {
      return Long.valueOf(claim.toString());
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
