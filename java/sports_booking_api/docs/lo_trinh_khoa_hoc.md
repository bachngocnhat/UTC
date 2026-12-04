# Học playlist "Tự học Spring Boot 2026" trên dự án đặt sân

Playlist: [Tự học Spring Boot cho người mới bắt đầu 2026](https://www.youtube.com/playlist?list=PLAv1wIkQKlEviqqCjRDrj064HTCF8s2e1). Hiện có 27 bài và kênh vẫn đang ra bài mới.

Cách học mỗi bài: **xem video → tìm keyword trong bảng dưới → làm đúng việc ở cột "Áp dụng vào dự án"**.

Ký hiệu trạng thái: ✅ đã có trong code · 🟡 có một phần / làm cách khác · ⬜ chưa làm

---

## Giai đoạn 1: Nền tảng (bài 1–5, 7). Ôn lại code đã có

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 1. Cài đặt & Hello World | Spring Initializr, `@SpringBootApplication`, starter | `SportsBookingApiApplication.java`, `pom.xml` | ✅ |
| 2. IoC & DI | Inversion of Control, Dependency Injection, constructor injection | `AuthService` nhận `UserRepository`, `JwtService` qua constructor | ✅ |
| 3. Bean & Spring Container | Bean, `ApplicationContext`, `@Component/@Service/@Repository`, `@Bean`, singleton | `config/PasswordConfig.java` (`@Bean`), các lớp `@Service` | ✅ |
| 4. Auto Configuration | Auto-configuration, starter, `@Conditional…` | Có MySQL driver + `application.yml` thì Spring tự tạo `DataSource` và `JdbcTemplate` | ✅ |
| 5. Cấu trúc thư mục | controller / service / repository / dto / config / exception | Đã chia đúng các thư mục này | ✅ |
| 7. REST API đầu tiên | `@RestController`, `@RequestMapping`, `@GetMapping/@PostMapping`, `@RequestBody`, `ResponseEntity`, HTTP status | `AuthController`, `UserController` | ✅ |

## Giai đoạn 2: Database với JPA (bài 6, 8, 12, 13A, 13B, 14, 15)

Dự án đang dùng **JdbcTemplate** (tự viết SQL). Khóa học dùng **Spring Data JPA**, nên đây là thay đổi lớn nhất.
Khóa học dùng PostgreSQL, nhưng JPA chạy giống hệt trên MySQL. **Giữ MySQL** để dùng chung dữ liệu với bài tập lớn.

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 6. PostgreSQL & Spring Data JPA | `@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `JpaRepository`, query method `findByUsername` | Đổi `model/User` (record) thành `@Entity`; đổi `UserRepository` sang `JpaRepository<User,Integer>` | ⬜ |
| 8. MapStruct, Record, ModelMapper vs ObjectMapper | DTO, Java Record, `@Mapper`, MapStruct, ObjectMapper (Jackson) | DTO đã là record ✅. Thay `UserResponse.from(user)` (map bằng tay) bằng `UserMapper` của MapStruct | 🟡 |
| 12. Hibernate vs JPA | JPA là chuẩn, Hibernate là bản cài đặt; `EntityManager`, persistence context, dirty checking | Hiểu vì sao đổi mật khẩu chỉ cần `user.setPasswordHash(...)` trong `@Transactional` mà không cần gọi `save()` | ⬜ |
| 13A. Quan hệ 1-N & N+1 query | `@OneToMany`, `@ManyToOne`, `FetchType.LAZY`, N+1, `JOIN FETCH`, `@EntityGraph` | `Venue` 1-N `Court`; `Booking` 1-N `BookingSession` 1-N `BookingItem`. Lấy danh sách cụm sân kèm sân **không bị N+1** | ⬜ |
| 13B. Cascade & orphanRemoval | `CascadeType.PERSIST/MERGE/REMOVE/ALL`, `orphanRemoval` | Lưu `Booking` thì tự lưu `BookingSession`, `BookingItem` (cascade ALL). Bỏ một dịch vụ khỏi buổi chơi thì tự xóa dòng đó (orphanRemoval) | ⬜ |
| 14. Flyway | Migration, `db/migration`, `V1__…sql`, `flyway_schema_history` | Chuyển `01_schema.sql` thành `V1__init_schema.sql` và `02_seed.sql` thành `V2__seed.sql`. **Bỏ các lệnh `DROP TABLE`** vì Flyway không chạy lại file cũ | ⬜ |
| 15. YAML vs Properties, đa môi trường | Profile, `application-dev.yml` / `-stg` / `-prod`, `spring.profiles.active`, biến môi trường | Đã dùng `${DB_PASSWORD:…}` ✅. Tách thành 3 file profile; prod bắt buộc có `JWT_SECRET` | 🟡 |

**Chức năng mới nên làm ở giai đoạn này:** API cụm sân và sân (`GET /api/venues`, `GET /api/venues/{id}`, owner thêm / sửa sân).

## Giai đoạn 3: API chuẩn doanh nghiệp (bài 9, 10, 11)

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 9. Validation & bắt lỗi toàn cục, tự tạo annotation | `@Valid`, `@NotBlank`, `@RestControllerAdvice`, `@ExceptionHandler`, custom annotation + `ConstraintValidator` | Đã có `@Valid` và `GlobalExceptionHandler` ✅. Còn thiếu: tạo `@StrongPassword` thay cho regex mật khẩu (BR02) đang nằm trong `AuthService` | 🟡 |
| 10. BaseController | Response wrapper `ApiResponse<T>`, kế thừa, generic | Hiện API trả thẳng DTO. Thêm `ApiResponse<T>{code, message, data}` và `BaseController` để mọi API trả cùng một dạng | ⬜ |
| 11. Phân trang & lọc | `Pageable`, `Page<T>`, `Sort`, `?page=&size=&sort=`, Specification | `GET /api/venues?sportId=1&district=Cầu Giấy&page=0&size=10&sort=name`; admin xem danh sách tài khoản chờ duyệt | ⬜ |

## Giai đoạn 4: Bảo mật (bài 16–20)

Dự án đang **tự viết** `AuthInterceptor` để dễ hiểu. Giai đoạn này thay nó bằng **Spring Security**.

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 16. Spring Security kiến trúc lõi | `SecurityFilterChain`, filter chain, `SecurityContextHolder`, `Authentication`, stateless | Xóa `AuthInterceptor` + `WebConfig`, viết `SecurityConfig` (`permitAll` cho `/api/auth/login`) | 🟡 |
| 17. JWT & custom filter | JWT header.payload.signature, `OncePerRequestFilter`, Bearer token | `JwtService` đã có ✅. Chuyển phần đọc token trong `AuthInterceptor` thành `JwtAuthenticationFilter` | 🟡 |
| 18. Móc Database vào xác thực | `UserDetails`, `UserDetailsService`, `AuthenticationManager` / `AuthenticationProvider`, `PasswordEncoder` | `UserDetailsService` tải user bằng `UserRepository`; kiểm tra trạng thái PENDING / LOCKED ở đây | 🟡 |
| 19. RBAC & exception | Role-based access control, `@PreAuthorize("hasRole('OWNER')")`, `@EnableMethodSecurity`, `AuthenticationEntryPoint` (401), `AccessDeniedHandler` (403) | 3 vai trò ADMIN / OWNER / USER đã có. Thay `requireRole(...)` tự viết bằng `@PreAuthorize`; lỗi 401 / 403 vẫn trả JSON như cũ | 🟡 |
| 20. Refresh token | Access token ngắn hạn, refresh token dài hạn, rotation, thu hồi | Thêm bảng `refresh_tokens`, `POST /api/auth/refresh`; access token 15 phút, refresh token 7 ngày; logout xóa refresh token | ⬜ |

## Giai đoạn 5: File & mã hóa (bài 21)

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 21. Hybrid Encryption & MinIO | AES (khóa đối xứng) + RSA (khóa bất đối xứng), MinIO / S3, bucket, presigned URL, `MultipartFile` | Upload **ảnh sân** (owner) và **ảnh biên lai chuyển khoản** khi người chơi bấm "Tôi đã chuyển tiền". Mã hóa **số tài khoản ngân hàng** của chủ sân trước khi lưu DB | ⬜ |

## Giai đoạn 6: Redis & chống đặt trùng (bài 22–25). Phần đáng giá nhất cho app đặt sân

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 22. Redis cơ bản | key-value, TTL, `RedisTemplate`, Docker Redis | Chuyển `TokenBlacklist` (đang nằm trong RAM) sang Redis, TTL = thời gian còn lại của token | ⬜ |
| 23. Caching với Redis | `@EnableCaching`, `@Cacheable`, `@CacheEvict`, cache-aside | Cache danh sách môn thể thao, chi tiết cụm sân, bảng giá; owner sửa giá thì `@CacheEvict` | ⬜ |
| 24. Distributed lock Redisson | Race condition, overselling, `RLock`, `tryLock`, lease time | **Hai người cùng đặt một sân, một khung giờ** → khóa theo key `lock:court:{id}:{date}` trước khi kiểm tra trùng giờ rồi lưu. Bài tập lớn dùng `SELECT … FOR UPDATE`, so sánh hai cách | ⬜ |
| 25. Cache Penetration, Avalanche, Stampede | Cache null / Bloom filter, TTL ngẫu nhiên (jitter), mutex khi cache miss, Java 21 virtual threads | Gọi `GET /api/venues/99999` liên tục (penetration); hàng loạt cache giá hết hạn cùng lúc (avalanche); sân hot hết cache (stampede) | ⬜ |

> Bài 25 dùng **Java 21**. Dự án đang đặt `java.version = 17`. Đến bài này thì đổi sang 21 (máy đã có JDK mới hơn qua brew).

## Giai đoạn 7: Keycloak (bài 26–27)

| Bài | Keyword | Áp dụng vào dự án | |
|---|---|---|---|
| 26. Keycloak là gì | Identity Provider, SSO, OAuth2, OpenID Connect | Hiểu vì sao công ty lớn (ngân hàng) **không tự viết đăng nhập** như giai đoạn 4 | ⬜ |
| 27. Realm, Client, User, Role | Realm, Client, Realm role / Client role, Keycloak Docker, `oauth2-resource-server` | Tạo realm `sports-booking`, các role ADMIN / OWNER / USER. Làm trên **nhánh git riêng** để giữ bản tự viết JWT mà so sánh | ⬜ |

---

## Thứ tự làm đề xuất

1. **Giai đoạn 2** (JPA + Flyway + profile) kèm API cụm sân. Đây là nền cho mọi phần sau.
2. **Giai đoạn 3** áp dụng ngay vào API cụm sân (lọc, phân trang).
3. **Giai đoạn 4**: Spring Security + refresh token.
4. **API đặt sân** (luồng trả trước → PENDING → owner xác nhận), rồi **giai đoạn 6** để chống đặt trùng.
5. Giai đoạn 5 và giai đoạn 7 làm cuối.

Mỗi giai đoạn nên là **một nhánh git + một commit rõ ràng**, để sau này xem lại được "trước / sau" của từng bài.
