package com.fitappx.notes;

import static org.assertj.core.api.Assertions.assertThat;

import com.fitappx.notes.internal.application.NoteService;
import com.fitappx.support.PostgresTestConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

@Transactional
class AuditIT extends PostgresTestConfiguration {
  @Autowired NoteService service;

  @Test
  void updatePreservesCreationAndAdvancesModification() {
    var created = service.create("A", "B");
    var stored = service.get(created.id());
    assertThat(stored.createdDate()).isEqualTo(created.createdDate());
    var changed = service.update(created.id(), "C", "D");
    assertThat(changed.createdDate()).isEqualTo(stored.createdDate());
    assertThat(changed.updatedDate()).isAfter(stored.updatedDate());
  }
}
