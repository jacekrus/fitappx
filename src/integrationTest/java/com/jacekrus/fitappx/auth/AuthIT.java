package com.jacekrus.fitappx.auth;

import static org.assertj.core.api.Assertions.assertThat;

import com.jacekrus.fitappx.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;

class AuthIT extends PostgresTestConfiguration {
  static final String ME = "/api/v1/users/me";
  static final String SYNC = ME + "/sync";

  @Test
  void syncsVerifiedUsersByUidOnly() throws Exception {
    var email = "profile@example.test";
    var password = jwt.token("uid1", email, true, "demo-fitappx", "password", encoder);
    assertThat(rawRequest("GET", ME, password, null).statusCode()).isEqualTo(404);
    var first = rawRequest("POST", SYNC, password, null);
    assertThat(first.statusCode()).isEqualTo(200);
    assertThat(first.body())
        .contains("profile@example.test", "displayName")
        .doesNotContain("Token", "uid1");
    var google = jwt.token("uid1", email, true, "demo-fitappx", "google.com", encoder);
    assertThat(rawRequest("POST", SYNC, google, null).body()).isEqualTo(first.body());
    assertThat(rawRequest("GET", ME, google, null).body()).isEqualTo(first.body());
    assertThat(rawRequest("GET", "/api/v1/notes", google, null).statusCode()).isEqualTo(403);
    var other = jwt.token("uid2", email, true, "demo-fitappx", "password", encoder);
    assertThat(rawRequest("POST", SYNC, other, null).statusCode()).isEqualTo(409);
    jdbc.update("update users set status='BLOCKED', notes_read=true where firebase_uid='uid1'");
    assertThat(rawRequest("POST", SYNC, google, null).statusCode()).isEqualTo(403);
    assertThat(rawRequest("GET", ME, password, null).statusCode()).isEqualTo(403);
    assertThat(rawRequest("GET", "/api/v1/notes", password, null).statusCode()).isEqualTo(403);
  }

  @Test
  void rejectsUnsupportedIdentities() throws Exception {
    String email = "denied@example.test";
    assertThat(rawRequest("POST", SYNC, null, null).statusCode()).isEqualTo(401);
    assertThat(
            rawRequest(
                    "POST",
                    SYNC,
                    jwt.token("uid3", email, false, "demo-fitappx", "password", encoder),
                    null)
                .statusCode())
        .isEqualTo(403);
    assertThat(
            rawRequest(
                    "POST",
                    SYNC,
                    jwt.token("uid3", email, true, "another", "password", encoder),
                    null)
                .statusCode())
        .isEqualTo(401);
    assertThat(
            rawRequest(
                    "POST",
                    SYNC,
                    jwt.token("uid3", email, true, "demo-fitappx", "anonymous", encoder),
                    null)
                .statusCode())
        .isEqualTo(401);
    assertThat(rawRequest("POST", "/api/v1/auth/login", null, "{}").statusCode()).isEqualTo(401);
  }
}
