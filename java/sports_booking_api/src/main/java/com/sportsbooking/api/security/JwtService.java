package com.sportsbooking.api.security;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.sportsbooking.api.config.JwtProperties;
import com.sportsbooking.api.exception.ApiException;
import com.sportsbooking.api.model.Role;
import com.sportsbooking.api.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

/*
 * ============================================================================
 * JwtService: TẠO VÀ KIỂM TRA JWT TOKEN
 * ============================================================================
 * JWT (JSON Web Token) gồm 3 phần nối bằng dấu chấm:  header.payload.signature
 *   - payload: dữ liệu (id, username, role, hạn dùng...). Chỉ mã hóa base64, AI CŨNG ĐỌC ĐƯỢC
 *     → tuyệt đối không bỏ mật khẩu hay dữ liệu nhạy cảm vào.
 *   - signature: chữ ký tạo bằng khóa bí mật (app.jwt.secret). Ai sửa payload thì chữ ký
 *     không còn khớp → server biết ngay token giả.
 * Server KHÔNG cần lưu token: chỉ cần kiểm tra chữ ký và hạn dùng.
 *
 * Ai gọi?  AuthService.login() → createToken()   (BƯỚC [6])
 *          AuthInterceptor     → parse()          (BƯỚC [2], mọi request cần đăng nhập)
 * ============================================================================
 */
@Service
public class JwtService {

    private final SecretKey key;            // Khóa để ký và kiểm tra chữ ký
    private final long expirationMinutes;   // Hạn dùng token (phút)

    public JwtService(JwtProperties props) {
        byte[] bytes = props.secret().getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {   // Thuật toán HMAC-SHA cần khóa ít nhất 256 bit = 32 byte
            throw new IllegalStateException("app.jwt.secret phải dài ít nhất 32 ký tự");
        }
        this.key = Keys.hmacShaKeyFor(bytes);
        this.expirationMinutes = props.expirationMinutes();
    }

    /** Kết quả tạo token: chuỗi token và số giây còn hiệu lực. */
    public record TokenResult(String token, long expiresInSeconds) {
    }

    /** [BƯỚC 6] Tạo token cho người vừa đăng nhập đúng. */
    public TokenResult createToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(expirationMinutes, ChronoUnit.MINUTES);
        String token = Jwts.builder()
                .id(UUID.randomUUID().toString())        // jti: mã riêng, để đăng xuất từng token
                .subject(String.valueOf(user.id()))      // sub: id người dùng
                .claim("username", user.username())      // Dữ liệu thêm (không nhạy cảm)
                .claim("role", user.role().name())
                .issuedAt(Date.from(now))                // iat: thời điểm tạo
                .expiration(Date.from(expiresAt))        // exp: hết hạn
                .signWith(key)                           // Ký bằng khóa bí mật (JJWT tự chọn HS256/384/512 theo độ dài khóa)
                .compact();                              // Ghép thành chuỗi "xxx.yyy.zzz"
        return new TokenResult(token, expirationMinutes * 60);
    }

    /**
     * [BƯỚC 2] Kiểm tra token và đọc ra AuthUser.
     * Sai chữ ký, hết hạn, sai định dạng → ném 401.
     */
    public AuthUser parse(String token) {
        try {
            Claims c = Jwts.parser()
                    .verifyWith(key)              // Kiểm tra chữ ký bằng cùng khóa bí mật
                    .build()
                    .parseSignedClaims(token)     // Tự ném lỗi nếu sai chữ ký hoặc hết hạn
                    .getPayload();
            return new AuthUser(
                    Integer.parseInt(c.getSubject()),
                    c.get("username", String.class),
                    Role.valueOf(c.get("role", String.class)),
                    c.getId(),
                    c.getExpiration().toInstant());
        } catch (JwtException | IllegalArgumentException e) {
            // Gộp mọi lỗi token thành một câu, không tiết lộ chi tiết cho kẻ tấn công
            throw ApiException.unauthorized("Phiên đăng nhập không hợp lệ hoặc đã hết hạn, vui lòng đăng nhập lại");
        }
    }
}
