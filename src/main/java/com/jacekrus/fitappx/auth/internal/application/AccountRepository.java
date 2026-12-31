package com.jacekrus.fitappx.auth.internal.application;

import com.jacekrus.fitappx.auth.internal.domain.User;
import java.util.Optional;

public interface AccountRepository {
  record Access(boolean active, boolean read, boolean write) {}

  Optional<Access> access(String uid);

  Optional<User> find(String uid);

  Optional<User> sync(String uid, String email, String name, String avatar);
}
