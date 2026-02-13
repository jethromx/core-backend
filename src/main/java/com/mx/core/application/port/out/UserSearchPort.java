package com.mx.core.application.port.out;

import com.mx.core.application.common.PageRequest;
import com.mx.core.application.common.PageResult;
import com.mx.core.domain.model.User;

public interface UserSearchPort {
    PageResult<User> search(String query, PageRequest pageRequest);
}
