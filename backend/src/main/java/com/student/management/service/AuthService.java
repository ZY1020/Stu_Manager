package com.student.management.service;

import com.student.management.common.UserContext;
import com.student.management.dto.LoginRequest;
import com.student.management.dto.LoginResponse;
import com.student.management.model.SessionUser;
import com.student.management.model.UserAccount;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Service
public class AuthService {

    private final DataStoreService dataStoreService;
    private final Map<String, SessionUser> sessions = new ConcurrentHashMap<>();

    public AuthService(DataStoreService dataStoreService) {
        this.dataStoreService = dataStoreService;
    }

    public LoginResponse login(LoginRequest request) {
        UserAccount account = dataStoreService.findUserByUsername(request.username())
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "用户名或密码错误"));
        if (!account.password().equals(request.password())) {
            throw new ResponseStatusException(UNAUTHORIZED, "用户名或密码错误");
        }
        SessionUser sessionUser = new SessionUser(
            account.id(),
            account.username(),
            account.displayName(),
            account.role(),
            account.permissions(),
            account.teacherId(),
            account.studentId()
        );
        String token = UUID.randomUUID().toString().replace("-", "");
        sessions.put(token, sessionUser);
        return new LoginResponse(token, sessionUser);
    }

    public SessionUser authenticate(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new ResponseStatusException(UNAUTHORIZED, "未登录或登录已失效");
        }
        String token = authorizationHeader.startsWith("Bearer ")
            ? authorizationHeader.substring(7)
            : authorizationHeader;
        SessionUser sessionUser = sessions.get(token);
        if (sessionUser == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "未登录或登录已失效");
        }
        return sessionUser;
    }

    public SessionUser currentUser() {
        SessionUser sessionUser = UserContext.get();
        if (sessionUser == null) {
            throw new ResponseStatusException(UNAUTHORIZED, "未登录或登录已失效");
        }
        return sessionUser;
    }

    public void logout(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return;
        }
        String token = authorizationHeader.startsWith("Bearer ")
            ? authorizationHeader.substring(7)
            : authorizationHeader;
        sessions.remove(token);
    }
}
