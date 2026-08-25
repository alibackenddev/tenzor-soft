# SubScribe Master

Foydalanuvchilarning pullik obunalarini (Netflix, Spotify, ChatGPT va h.k.) boshqarish, ularning xarajatlarini kuzatish va to'lov muddati yaqinlashganda ogohlantirish beruvchi **Spring Boot backend API**.

> Ushbu README loyihaning `.jar` artefaktidan (`subscribe-master-0.0.1-SNAPSHOT.jar`) tekshirilgan haqiqiy kod asosida tayyorlangan — quyida yozilgan har bir endpoint, entity va sozlama joriy build'da mavjud.

---

## 1. Texnologik stek

| Qatlam | Texnologiya |
|---|---|
| Til / platforma | Java 21, Spring Boot **4.1.0** |
| Web | Spring Web MVC, Spring Validation |
| Ma'lumotlar bazasi | PostgreSQL + Spring Data JPA (Hibernate) |
| Migratsiya | Liquibase (`db/changelog/*.xml`) |
| Xavfsizlik | Spring Security 7 + JWT (`jjwt`), BCrypt, Role/Permission (RBAC) |
| Kesh | Redis (Spring Data Redis, `RedisTemplate` + `RedisCacheManager`) |
| Mapping | MapStruct |
| Email | Jakarta Mail (`JavaMailSender`, SMTP — Mailtrap sandbox dev muhitida) |
| Dokumentatsiya | springdoc-openapi (Swagger UI) |
| Boshqa | Lombok, opencsv (kutubxona ulangan, hozircha ishlatilmagan) |

---

## 2. Loyiha strukturasi

```
uz.java.tenzorsoft.subscribe_master
├── SubscribeMasterApplication.java     # @SpringBootApplication, @EnableScheduling, @EnableCaching
├── GlobalExceptionHandler.java         # @RestControllerAdvice — markazlashtirilgan xato boshqaruvi
├── annotation/                         # Custom validation annotatsiyalari (@ValidEnum, @ValidDateTime)
├── config/                             # SecurityConfig, RedisConfig, Custom entry point/handler
├── controller/                         # AuthController, SubscriptionController, PaymentController, ExpensesController
├── dto/                                # Request/Response obyektlar
├── entity/                             # JPA entity'lar (BaseEntity'dan meros)
├── enums/                              # BillingPeriod, Category, Currency, NotificationChannel, SubscriptionStatus
├── exceptions/                         # Domenga xos exception'lar
├── filter/                             # GlobalFilter — JWT'ni HTTP so'rovidan o'qiydigan filter
├── mapper/                             # MapStruct interfeyslari
├── repository/                         # Spring Data JPA repository'lar
├── service/ , service/impl/            # Biznes mantiq (Controller -> Service -> Repository qatlamlanishi)
├── specification/                      # SubscriptionSpecification — dinamik filtrlash (Criteria API)
└── util/                               # JwtUtil, SessionUser, CustomUserDetails, ApiConstants, CachePrefix
```

Arxitektura **Layered Architecture** asosida qurilgan: `Controller` faqat HTTP bilan ishlaydi, biznes mantiq `Service` qatlamida, ma'lumotlarga kirish esa `Repository` orqali amalga oshiriladi.

---

## 3. Ma'lumotlar bazasi sxemasi

Liquibase orqali boshqariladi (`db/changelog/db.changelog-master.xml`). Asosiy jadvallar:

| Jadval | Vazifasi |
|---|---|
| `users` | Foydalanuvchilar (ism, email, username, parol-hash, `preferred_channel`) |
| `roles`, `permissions`, `role_permissions`, `user_roles` | RBAC (Role-Based Access Control) — ko'p-ko'pga bog'lanishlar |
| `subscriptions` | Foydalanuvchi obunalari (narx, valyuta, davriylik, status, keyingi to'lov sanasi) |
| `payment_history` | Har bir to'lov yozuvi (summasi, valyutasi, UZS ekvivalenti, kurs qiymati) |
| `currency_info` | Kunlik valyuta kursi keshi (sana + UZS kursi) |
| `refresh_token` | JWT refresh token'lar (`revoked`, `familyId` bilan) |

Barcha asosiy entity'lar `BaseEntity`dan meros oladi: `id`, `createdDate`, `modifiedDate`, `createdBy`, `modifiedBy` (Spring Data **Auditing**, `@CreatedDate`/`@LastModifiedDate`/`@CreatedBy`/`@LastModifiedBy`) va **soft-delete** uchun `isDeleted` / `deletedDate` maydonlari.

---

## 4. Ishga tushirish

### 4.1. Talablar

- JDK 21
- PostgreSQL (mahalliy yoki konteynerda)
- Redis (mahalliy yoki konteynerda)
- SMTP hisob (email yuborish uchun — dev muhitida Mailtrap sandbox ishlatilgan)

### 4.2. Sozlash

Joriy build `application-dev.yml` ichida quyidagi standart qiymatlar bilan keladi:

```yaml
server:
  port: 8080
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/tenzor_soft
    username: postgres
  data:
    redis:
      host: localhost
      port: 6379
jwt:
  token:
    secret: <hardcoded-secret>
```

> ⚠️ **Xavfsizlik bo'yicha eslatma:** hozirgi konfiguratsiyada baza paroli va JWT secret to'g'ridan-to'g'ri `application-dev.yml` fayliga yozilgan. Production'ga chiqarishdan oldin bu qiymatlarni **environment variable**larga ko'chirish tavsiya etiladi:
>
> ```yaml
> spring:
>   datasource:
>     password: ${DB_PASSWORD}
> jwt:
>   token:
>     secret: ${JWT_SECRET}
> ```

### 4.3. Bazani va Redis'ni ko'tarish (agar Docker orqali)

```bash
docker run -d --name pg -e POSTGRES_DB=tenzor_soft -e POSTGRES_PASSWORD=<parol> -p 5432:5432 postgres:16
docker run -d --name redis -p 6379:6379 redis:7-alpine
```

### 4.4. Loyihani ishga tushirish

```bash
# Manba koddan
./mvnw spring-boot:run

# yoki tayyor jar orqali
java -jar target/subscribe-master-0.0.1-SNAPSHOT.jar
```

Ishga tushgandan so'ng:
- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Liquibase ilova ishga tushishi bilan barcha migratsiyalarni avtomatik qo'llaydi (`spring.liquibase.enabled=true`).

---

## 5. Autentifikatsiya va xavfsizlik

- **JWT asosida stateless autentifikatsiya** (`SessionCreationPolicy.STATELESS`), `GlobalFilter` har bir so'rovda token'ni tekshiradi.
- Parollar **BCrypt** orqali xeshlanadi (`BCryptPasswordEncoder`).
- **Role-Based Access Control**: `users` ↔ `roles` ↔ `permissions` (ko'p-ko'pga jadvallar orqali). Yangi ro'yxatdan o'tgan foydalanuvchiga avtomatik `USER` roli beriladi.
- Ochiq (autentifikatsiyasiz) endpoint'lar: `/api/auth/login`, `/api/auth/register`, `/api/auth/refresh`, Swagger yo'llari (`/swagger-ui/**`, `/v3/**`).
- Qolgan barcha endpoint'lar `@PreAuthorize("isAuthenticated()")` yoki global `authenticated()` qoidasi bilan himoyalangan.
- **CORS**: `http://localhost:8080` va `http://localhost:3001` manzillaridan so'rovlarga ruxsat berilgan (frontend integratsiyasi uchun).
- Har bir xato turi uchun `GlobalExceptionHandler` (`@RestControllerAdvice`) orqali izchil JSON javob qaytariladi (stack-trace o'rniga).

### Auth endpoint'lari

| Metod | Yo'l | Tavsif |
|---|---|---|
| `POST` | `/api/auth/register` | Yangi foydalanuvchi ro'yxatdan o'tkazish |
| `POST` | `/api/auth/login?username=&password=` | Kirish — access + refresh token qaytaradi |
| `POST` | `/api/auth/refresh?refreshToken=` | Access token'ni yangilash |
| `GET` | `/api/auth/me` | Joriy autentifikatsiyalangan foydalanuvchi ma'lumoti |

---

## 6. Obunalar (Subscriptions) API

| Metod | Yo'l | Tavsif |
|---|---|---|
| `POST` | `/api/subscription/create` | Yangi obuna yaratish |
| `PUT` | `/api/subscription/{id}` | Obunani tahrirlash |
| `GET` | `/api/subscription/{id}` | Bitta obunani olish (faqat egasi ko'ra oladi) |
| `GET` | `/api/subscription/all` | Ro'yxat — status/valyuta/narx oralig'i bo'yicha filtr + pagination + sort |
| `DELETE` | `/api/subscription/{id}` | O'chirish (soft-delete) |
| `PATCH` | `/api/subscription/{id}/pause` | Obunani pauza qilish |
| `PATCH` | `/api/subscription/{id}/resume` | Obunani qayta faollashtirish |
| `PATCH` | `/api/subscription/{id}/cancel` | Obunani bekor qilish |

`GET /api/subscription/all` query parametrlari: `status` (standart `ACTIVE`), `currency` (standart `USD`), `minPrice`, `maxPrice`, `page`, `size`, `sort`. Filtrlash `SubscriptionSpecification` (JPA Criteria API) orqali, **Native SQL'siz** amalga oshirilgan.

Obuna holatlari (`SubscriptionStatus`): `ACTIVE`, `PAUSED`, `CANCELLED`.
Davriylik (`BillingPeriod`): `WEEKLY`, `MONTHLY`, `YEARLY` — har biri `next(date)` metodini o'zi implement qiladi (keyingi to'lov sanasini avtomatik hisoblaydi).
Kategoriyalar (`Category`): `ENTERTAINMENT`, `PRODUCTIVITY`, `AI_TOOLS`, `EDUCATION`, `OTHER`.

---

## 7. To'lovlar tarixi va xarajatlar API

| Metod | Yo'l | Tavsif |
|---|---|---|
| `GET` | `/api/subscriptions/{subscriptionId}/payments` | Bitta obunaning to'lov tarixi (pagination) |
| `GET` | `/api/payments` | Foydalanuvchining barcha to'lovlari tarixi |
| `POST` | `/api/subscriptions/{subscriptionId}/payments/simulate` | To'lovni qo'lda simulyatsiya qilish |
| `GET` | `/get-all` | Barcha xarajatlar ro'yxati (`ExpensesDto`, pagination) |
| `GET` | `/get-one/{id}` | Bitta obunaga tegishli xarajatlar ro'yxati |

Har bir `PaymentHistory` yozuvida to'lov summasi asl valyutada **va** UZS ekvivalentida (`onUZS`, `currencyValue` — o'sha kundagi kurs) saqlanadi, shu sababli tarixiy hisobotlar keyinchalik joriy kursga bog'liq bo'lmaydi.

---

## 8. Valyuta kursi va kesh (Redis)

- `CurrencyService` — berilgan sana uchun UZS kursini qaytaradi.
- Avval **Redis** (`CacheManagerService` orqali, foydalanuvchiga xos kalit: `prefix/{userId}/{key}`) tekshiriladi.
- Redis'da topilmasa, `currency_info` jadvalidan (bazadagi so'nggi ma'lum kurs) qidiriladi.
- U ham bo'lmasa, yangi kurs generatsiya qilinib (**hozirgi build'da CBU.uz integratsiyasi o'rniga vaqtinchalik tasodifiy qiymat — `Random` — generatsiya qilinadi**), bazaga va Redis'ga yoziladi.
- Umumiy Redis konfiguratsiyasi (`RedisCacheManager`) standart TTL sifatida **10 daqiqa** belgilangan, qiymatlar JSON (`GenericJacksonJsonRedisSerializer`) formatida saqlanadi.

> 📌 **Eslatma:** vazifada talab qilingan cbu.uz'dan real vaqtli kurs olish hali ulanmagan — bu keyingi bosqichda `RestClient` + timeout + Redis fallback yondashuvi bilan almashtirilishi rejalashtirilgan.

---

## 9. Bildirishnoma tizimi — Strategy Pattern

`NotificationService` — kanal (`LOG` / `EMAIL`) bo'yicha to'g'ri strategiyani runtime'da tanlaydi:

- **`NotificationStrategy`** — umumiy interfeys (`send(User, subject, message)`, `getChannel()`).
- **`LogNotifier`** — xabarni faqat log'ga yozadi (`@Component`).
- **`EmailNotifier`** — `JavaMailSender` orqali **haqiqiy SMTP xat** yuboradi (`@Service`) — bu simulyatsiya emas, real email integratsiyasi.
- **`NotificationServiceImpl`** — Spring orqali barcha `NotificationStrategy` bean'larini `List<NotificationStrategy>` sifatida oladi, ularni `Map<NotificationChannel, NotificationStrategy>`ga aylantirib, `if/else`siz to'g'ri strategiyani tanlaydi.
- Har bir foydalanuvchi o'z profilida (`User.preferredChannel`) qaysi kanalni afzal ko'rishini belgilaydi.

---

## 10. Avtomatlashtirilgan vazifa (Scheduler)

`PaymentReminderScheduler`:

```java
@Scheduled(cron = "0 0 9 * * *", zone = "Asia/Tashkent")
```

- Har kuni soat **09:00 (Toshkent vaqti)** da ishga tushadi.
- `SubscriptionServiceImpl.findExpiringInTwoDays()` orqali 2 kundan keyin to'lov muddati keladigan obunalarni topadi.
- Har bir foydalanuvchi uchun **alohida `try-catch`** bilan xabar yuboradi — bitta foydalanuvchidagi xatolik qolganlarga ta'sir qilmaydi.
- Xabar `NotificationService.notify()` orqali foydalanuvchining `preferredChannel`iga mos strategiya bilan yetkaziladi.

---

## 11. Hali amalga oshirilmagan / keyingi bosqichlar

Texnik vazifada ko'rsatilgan, lekin joriy build'da hali kutilayotgan qismlar:

- [ ] Excel (`.xlsx`, Apache POI) / CSV formatda yillik xarajatlar hisobotini eksport qilish (`opencsv` kutubxonasi ulangan, lekin hali controller/service darajasida ishlatilmagan)
- [ ] cbu.uz bilan real integratsiya (hozircha `Random` orqali generatsiya)
- [ ] Statistika API (eng qimmat obuna, oylik dinamika, kategoriya bo'yicha guruhlash)
- [ ] `@Version` orqali Optimistic Locking
- [ ] `docker-compose.yml` (PostgreSQL + Redis + ilova bitta buyruq bilan)
- [ ] JUnit 5 + AssertJ test qamrovi
- [ ] `ARCHITECTURE.md` — arxitektura qarorlari izohi

---

## 12. Muallif

**Rabbimqulov Imomali**
GitHub: [github.com/alibackenddev](https://github.com/alibackenddev)
Email: imomalirabbbimqulov@gmail.com
