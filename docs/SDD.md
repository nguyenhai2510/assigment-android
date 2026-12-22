# Software Design Document (SDD) — QLSV Android

**Trạng thái:** tài liệu mô tả hiện trạng mã nguồn (as-built), không phải thiết kế mục tiêu.
**Phạm vi:** ứng dụng Android Java trong `app/`; API phía máy chủ nằm ngoài repository.

## 1. Mục tiêu và phạm vi

QLSV là ứng dụng Android để đăng nhập bằng tài khoản thật và quản lý thông tin học vụ thông qua API QLSV. Ứng dụng cung cấp các luồng Giáo viên, Lớp, Sinh viên, Môn học, Điểm thi, Phân công giảng dạy và quản lý tài khoản dành cho Admin. Giao diện được xây dựng bằng Activity, XML và ViewBinding. Không có cơ sở dữ liệu cục bộ làm nguồn dữ liệu chính: các danh sách và thao tác CRUD đi qua API.

## 2. Nền tảng và khởi chạy

- Gradle multi-project có duy nhất `:app`; build scripts dùng Kotlin DSL, dependency versions tập trung ở `gradle/libs.versions.toml`.
- Namespace/application ID: `com.example.qlsv`; Java source/target 11; min SDK 26, target SDK 37, compile SDK 37; version 1 / `1.0`.
- AndroidX AppCompat/Activity, Material, ConstraintLayout, SwipeRefreshLayout, Retrofit 2.11 + Gson, Glide 4.16; JUnit 4, MockWebServer, AndroidX test và Espresso.
- `viewBinding` bật. Manifest cấp `INTERNET`, tắt cleartext traffic. `LoginActivity` là exported launcher; các màn hình còn lại không exported.
- `MainActivity` còn trong source nhưng không phải launcher. Không có khai báo navigation framework trong module; điều hướng dùng explicit `Intent` giữa Activity.

## 3. Kiến trúc ứng dụng

```mermaid
flowchart TD
    UI[Activity + XML/ViewBinding] --> R[ApiRepository]
    R --> A[QlsvApi / Retrofit]
    A --> I[OkHttp interceptor]
    I --> API[QLSV HTTPS API]
    I <--> S[SessionManager: token + AuthClaims]
    R --> RES[ApiResult / ApiError]
    RES --> UI
    UI -->|Intent| UI
```

| Thành phần | Trách nhiệm thực tế |
|---|---|
| `com.example.qlsv` | Activity, adapters, tìm kiếm, avatar helper và lớp kiểm tra phiên `AuthenticatedActivity`. Mỗi màn hình sở hữu phần điều phối UI của mình. |
| `com.example.qlsv.api` | `ApiClient` tạo Retrofit/OkHttp dùng chung; `QlsvApi` khai báo endpoint typed; `ApiRepository` cung cấp lời gọi bất đồng bộ qua `enqueue`; `ApiResult` và `ApiError` chuẩn hóa kết quả; `SessionManager` giữ phiên; `AuthClaims` đọc claim JWT. |
| `com.example.qlsv.api.dto` | `ApiDtos` chứa request/response DTO riêng cho transport API, với kiểu tham chiếu cho trường có thể null. |
| `com.example.qlsv.model` | Model `SinhVien` dùng bởi luồng API cũ `ApiService`; package này cùng `ApiService` còn tồn tại song song với DTO/repository mới. |
| `com.example.qlsv.adapter` | Adapter Sinh viên dùng bởi màn hình/list flow tương ứng. Một số danh sách khác dựng `ArrayAdapter` trực tiếp trong Activity. |
| `res/layout` và `res/values` | Layout XML, nội dung, màu và theme. ViewBinding cung cấp binding theo layout. |

UI gọi repository; repository chuyển Retrofit callback thành `ApiResult<T>`. Callback được Retrofit trả về trên main thread mặc định. Chưa có lớp domain/use-case hoặc ViewModel chung; trạng thái và điều phối tải/lỗi chủ yếu nằm tại Activity. Không có cache/repository persistence ngoài bộ nhớ phiên.

## 4. Mạng, dữ liệu, phiên và lỗi

`ApiClient` dùng base URL HTTPS trong source và một `Retrofit` singleton. Gson được cấu hình `serializeNulls()`, nên các DTO có trường null có thể gửi explicit JSON null. Interceptor bỏ qua login; nếu có token thì thêm `Authorization: Bearer <token>`. Khi request đã gắn phiên trả 401, interceptor gọi `clearIfCurrent(token)` để tránh response phiên cũ xóa phiên đăng nhập mới.

`ApiRepository.login` xóa phiên hiện hành trước khi gọi login. Khi thành công, kiểm tra body/token, giải mã payload JWT để lấy role, `FullName`, `Avatar` và hạn `exp`, rồi lưu token và claims trong `SessionManager`. Đây là parse claim phía client để điều khiển hiển thị; không xác minh chữ ký JWT. API/server vẫn là nguồn có thẩm quyền cho xác thực và phân quyền. Token không được lưu bền vững.

Các lỗi HTTP được ánh xạ thành `ApiError.Kind`: 400/409 dữ liệu, 401 phiên, 403 quyền, 404 không thấy dữ liệu, 5xx máy chủ, lỗi I/O mạng và unknown. Body lỗi đọc các key `error`, `message`, `errors` hoặc `title` nếu có; còn lại dùng thông báo dự phòng tiếng Việt. `AuthenticatedActivity` chặn màn hình nếu token hoặc claims vắng mặt; lỗi 401 dọn phiên và xóa back stack để quay về Login. Các màn hình thường hiển thị lỗi bằng Toast hoặc panel có nút thử lại. Mã không cấu hình OkHttp logging interceptor.

```mermaid
sequenceDiagram
    participant L as LoginActivity
    participant R as ApiRepository
    participant O as Retrofit/OkHttp
    participant S as SessionManager
    participant H as HomeActivity
    L->>R: login(userName, password)
    R->>S: clear()
    R->>O: POST /api/TaiKhoan/login (không Bearer)
    O-->>R: token response
    R->>S: setToken + setClaims
    R-->>L: ApiResult success
    L->>H: mở HomeActivity
    Note over O,S: request có token nhận 401 → clearIfCurrent
    Note over H: onStart/401 kiểm tra phiên → Login và clear task
```

## 5. Phân quyền và điều hướng

`HomeActivity` đọc `AuthClaims.Role` và tạo ô module tương ứng:

| Role | Ô trên trang chính |
|---|---|
| Manager | Giáo viên, Lớp, Sinh viên, Môn học, Điểm thi, Phân công giảng dạy |
| Admin | Sáu ô như Manager, cộng Tài khoản |
| User | Chỉ Sinh viên |

Manager hub dùng lưới hai cột. Ô Giáo viên, Sinh viên, Tài khoản mở màn hình chuyên biệt; các module khác truyền key sang `ModuleListActivity`. `ModuleListActivity` tự kết thúc nếu role User mở trực tiếp. UI chỉ giảm khả năng đi tới thao tác không phù hợp; server vẫn phải xác định quyền. Đặc tả/hợp đồng API hiện tại chưa mô tả đầy đủ quyền cho Môn học, Điểm thi và Phân công giảng dạy.

## 6. Module và luồng CRUD

- **Giáo viên:** danh sách/tìm kiếm, chi tiết, form tạo/sửa/xóa và upload avatar. Dùng `TeacherListActivity`, `TeacherDetailActivity`, `RecordFormActivity` (kind Giáo viên) và API `/api/GiaoVien`.
- **Sinh viên:** danh sách có tìm mã/tên, chi tiết, form tạo/sửa/xóa, cập nhật liên hệ, upload avatar. Có `StudentListActivity`, `StudentDetailActivity` và các helper/adapters/model cũ. API `/api/SinhVien`; cập nhật hồ sơ User bị giới hạn theo quyền/lớp ở server.
- **Lớp:** danh sách, tạo, xóa và phân công GVCN trong `ModuleListActivity`; không có chỉnh sửa tổng quát hay GET chi tiết lớp trong API đã đối chiếu. Tạo dùng route body `lop` trong khi response có `maLop`.
- **Môn học:** danh sách trong `ModuleListActivity`; chi tiết và form riêng (`SubjectDetailActivity`, `SubjectFormActivity`); CRUD theo `maMH`.
- **Điểm thi:** danh sách/chi tiết và `GradeFormActivity`; mã bản ghi là cặp `maSV` + `maMH`; điểm lần 1/lần 2 nullable theo API contract đã đối chiếu.
- **Phân công giảng dạy:** danh sách/chi tiết/form riêng; form nạp giáo viên, môn và lớp để chọn. Sửa/xóa dùng `id` do server cấp; request chỉ chứa `maGV`, `maMH`, `lop`.
- **Tài khoản:** `AccountListActivity` cho Admin xem/cấp/thu hồi tài khoản; endpoint danh sách trả 403 cho Manager theo kiểm tra ghi trong `docs/API_CONTRACT.md`.
- **Tài khoản cá nhân:** `ChangePasswordActivity` gửi endpoint đổi mật khẩu; logout xóa phiên và quay lại Login.

Các màn danh sách gọi lại tải khi resume; một số hỗ trợ swipe-to-refresh, loading, empty, error và retry. Mutation thường tải lại danh sách hoặc chi tiết sau kết quả thành công. Xác nhận trước khi xóa được triển khai ở các màn phù hợp.

## 7. Quyết định thiết kế và lý do

1. **Activity/XML/ViewBinding:** phù hợp cấu trúc Android Studio hiện tại và phạm vi nộp; không đưa thêm framework điều hướng hoặc DI.
2. **Retrofit + Gson tập trung:** endpoint và DTO typed ở một nơi; repository giúp màn hình không tự tạo request HTTP. Phương thức repository vẫn là callback đơn giản, chưa phải kiến trúc nhiều tầng đầy đủ.
3. **Phiên trong process memory:** tránh ghi JWT bền vững vào thiết bị; khi process bị hủy người dùng đăng nhập lại. 401 làm phiên mất hiệu lực ngay ở mạng và UI.
4. **Role từ JWT cho điều hướng:** hỗ trợ menu theo role do server cấp, không suy role từ username. Giải mã claim client không thay thế kiểm tra quyền máy chủ.
5. **DTO riêng và khóa API đúng hình dạng:** các khóa kép (điểm), ID server (phân công) và field null phản ánh hợp đồng API thay vì ép tất cả module vào một model CRUD chung.

## 8. Kiểm thử và bằng chứng

- Unit tests ở `app/src/test/java/com/example/qlsv/` kiểm tra logic tìm kiếm, model/helper và API. Nhóm `api/` dùng JUnit + MockWebServer để kiểm tra DTO, route/body, Bearer, login, phiên/401 và ánh xạ lỗi.
- Instrumented tests ở `app/src/androidTest/java/com/example/qlsv/` dùng AndroidX Test/Espresso cho điều hướng, form và hành vi UI.
- Theo `docs/PROJECT_PLAN.md` và `docs/SPRINT5_VERIFICATION.md`, ngày 2026-12-11 build/test đã thành công: 23 unit test và 25 Android test trên Pixel 5. Manager thật đã kiểm tra các danh sách và một phần CRUD UI/API; Admin/User chỉ có bằng chứng mock do chưa có tài khoản thật.
- Tài liệu kiểm thử phân biệt kiểm thử trực tiếp API với kiểm thử thao tác qua UI; thao tác tạo mới Giáo viên/Sinh viên/Lớp và upload avatar chưa chạy live từ UI trong lần xác minh 5.2. Không nên suy ra test live bao phủ tất cả màn hình.

## 9. Ràng buộc và giới hạn đã biết

- API ngoài repository, phụ thuộc kết nối mạng và response/server đang hoạt động; không có offline mode.
- Token/claims chỉ còn trong bộ nhớ process; parse JWT payload không xác thực chữ ký ở client.
- API contract ghi rõ một số response schema/quyền chưa xác minh, nhất là quyền ba module học vụ với Admin/User. UI có thể hiển thị thao tác mà server từ chối 403.
- API có shape không đồng nhất (ví dụ `lop` khi tạo, `maLop` khi đọc; `id` phân công; điểm nullable). DTO phải theo contract quan sát được.
- Có đường code cũ `MainActivity`, `ApiService`, `SinhVien` song song với kiến trúc repository/DTO hiện hành; cần tránh nhầm chúng là launcher hay đường mạng chính cho các module mới.
- Cấu hình SDK/AGP tương đối mới theo version catalog; máy build cần Android SDK tương thích, JDK và Gradle wrapper phù hợp. Không có bằng chứng SDD này xác minh build trên mọi máy.

## 10. Source of truth

- Cấu hình build: `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `gradle/libs.versions.toml`, Gradle wrapper.
- Manifest/điều hướng: `app/src/main/AndroidManifest.xml`, Activity Java trong `app/src/main/java/com/example/qlsv/`.
- HTTP/phiên/DTO: `api/ApiClient.java`, `api/QlsvApi.java`, `api/ApiRepository.java`, `api/SessionManager.java`, `api/AuthClaims.java`, `api/ApiError.java`, `api/dto/ApiDtos.java`.
- API và quyền đã đối chiếu: `docs/API_CONTRACT.md`; yêu cầu/trạng thái/bằng chứng: `docs/PROJECT_PLAN.md`, `docs/SPRINT5_VERIFICATION.md`, `README.md`.
- Giao diện: `app/src/main/res/layout/` và Activity/ViewBinding tương ứng. Không dùng `docs/prototype/` làm bằng chứng chức năng: đó là prototype minh họa, không gọi API.
