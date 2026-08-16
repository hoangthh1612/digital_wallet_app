package com.ewallet.user.application.port.in;

import com.ewallet.user.domain.model.User;
import java.util.UUID;

public interface GetUserUseCase {
    User getById(UUID id);
}
