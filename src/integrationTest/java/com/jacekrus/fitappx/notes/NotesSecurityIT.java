package com.jacekrus.fitappx.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.jacekrus.fitappx.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;

class NotesSecurityIT extends PostgresTestConfiguration {
  @Test
  void rejectsAnonymousAndReadOnlyWrites() throws Exception {
    assertThat(request("GET", "/api/v1/notes", null, null).statusCode()).isEqualTo(401);
    assertThat(request("POST", "/api/v1/notes", "notes.read", "{}").statusCode()).isEqualTo(403);
    assertThat(request("GET", "/actuator/health", null, null).statusCode()).isEqualTo(200);
  }
}
