package vn.pawcafe;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;

/**
 * Y1 — Authentication API added on top of the original PawCafé project so that
 * the Selenium suite (Y4) has real register / login flows to automate.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins="*")
public class AuthController {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public AuthController(AppUserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public static class Credentials {
        public String username;
        public String password;
    }

    @PostMapping("/register")
    public Map<String,Object> register(@RequestBody Credentials c) {
        String username = c == null || c.username == null ? "" : c.username.trim();
        String password = c == null || c.password == null ? "" : c.password;
        if (username.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đăng nhập không được để trống");
        if (password.length() < 6) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mật khẩu phải có ít nhất 6 ký tự");
        if (users.existsByUsername(username)) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tên đăng nhập đã tồn tại");

        Domain.AppUser u = new Domain.AppUser(username, encoder.encode(password), "USER");
        users.save(u);
        return session(u);
    }

    @PostMapping("/login")
    public Map<String,Object> login(@RequestBody Credentials c) {
        String username = c == null || c.username == null ? "" : c.username.trim();
        String password = c == null || c.password == null ? "" : c.password;
        Domain.AppUser u = users.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu"));
        if (!encoder.matches(password, u.passwordHash))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu");
        return session(u);
    }

    private Map<String,Object> session(Domain.AppUser u) {
        Map<String,Object> body = new LinkedHashMap<>();
        body.put("token", UUID.randomUUID().toString());
        body.put("username", u.username);
        body.put("role", u.role);
        return body;
    }
}
