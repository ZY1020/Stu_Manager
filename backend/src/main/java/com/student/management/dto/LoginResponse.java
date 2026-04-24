package com.student.management.dto;

import com.student.management.model.SessionUser;

public record LoginResponse(String token, SessionUser user) {
}
