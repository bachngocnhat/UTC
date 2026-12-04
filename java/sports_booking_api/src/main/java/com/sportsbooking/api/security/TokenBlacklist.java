package com.sportsbooking.api.security;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/*
 * ============================================================================
 * TokenBlacklist: DANH SÁCH TOKEN ĐÃ ĐĂNG XUẤT
 * ============================================================================
 * Vấn đề: JWT không lưu trên server, nên "đăng xuất" không tự làm token mất hiệu lực;
 * token vẫn dùng được tới khi hết hạn.
 * Cách giải ở đây: khi đăng xuất, ghi mã token (jti) vào danh sách đen;
 * AuthInterceptor từ chối mọi token có trong danh sách.
 *
 * Giới hạn: danh sách nằm trong RAM, tắt server là mất (token cũ dùng lại được tới khi hết hạn).
 * Dự án thật lưu danh sách này vào Redis hoặc CSDL.
 *
 * ConcurrentHashMap: Map an toàn khi NHIỀU request (nhiều luồng) đọc/ghi cùng lúc.
 * Server xử lý mỗi request trên một luồng riêng, nên HashMap thường có thể hỏng dữ liệu.
 * ============================================================================
 */
@Component
public class TokenBlacklist {

    private final Map<String, Instant> revoked = new ConcurrentHashMap<>();   // jti → lúc token hết hạn

    /** Thu hồi token. Được gọi bởi AuthService.logout(). */
    public void revoke(String tokenId, Instant expiresAt) {
        revoked.put(tokenId, expiresAt);
        // Dọn các token đã tự hết hạn, để danh sách không phình to mãi
        Instant now = Instant.now();
        revoked.values().removeIf(exp -> exp.isBefore(now));
    }

    /** Token đã đăng xuất chưa? Được gọi bởi AuthInterceptor. */
    public boolean isRevoked(String tokenId) {
        return revoked.containsKey(tokenId);
    }
}
