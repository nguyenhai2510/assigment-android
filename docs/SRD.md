# Tài liệu yêu cầu phần mềm (SRD) — QLSV Android

## 1. Mục đích và trạng thái tài liệu

Tài liệu này mô tả yêu cầu của ứng dụng Android quản lý sinh viên (QLSV) theo đặc tả kỹ thuật giảng viên cung cấp và trạng thái đã xây dựng. Đây là SRD as-built: mỗi yêu cầu được phân biệt là **yêu cầu nguồn**, **đã triển khai**, và **mức xác minh**. Phạm vi là ứng dụng Android Studio Java/XML gọi API QLSV; không bao gồm đặc tả nội bộ hay vận hành của máy chủ.

Nguồn đối chiếu: `README.md`, `docs/API_CONTRACT.md`, `docs/PROJECT_PLAN.md`, `docs/SPRINT5_VERIFICATION.md`, Android manifest/build, mã Java và kiểm thử trong `app/`. Hợp đồng API ghi nhận Swagger/đặc tả và kết quả kiểm tra có ngày 2026-12-09/10; biên bản UI/API ghi nhận kiểm thử ngày 2026-12-11. Tài liệu kỹ thuật gốc nằm ngoài repo; khi thiếu quyền hoặc dữ liệu live, điểm đó được nêu là chưa xác minh chứ không suy đoán.

## 2. Sản phẩm và người dùng

QLSV là ứng dụng Android cần kết nối mạng, dùng API HTTPS và xác thực JWT. Giao diện dùng Java, XML và ViewBinding; lớp truy cập dữ liệu dùng Retrofit. Launcher là màn đăng nhập. Có ba vai trò do claim JWT xác định: **Admin**, **Manager**, **User**. Menu ứng dụng hỗ trợ điều hướng theo vai trò, nhưng API mới là nơi thực thi quyền cuối cùng.

Sáu module nghiệp vụ theo hợp đồng API: Giáo viên, Lớp, Sinh viên, Môn học, Điểm thi và Phân công giảng dạy. Quản lý Tài khoản là chức năng riêng cho Admin, không phải module thứ bảy trong danh sách sáu module.

## 3. Quy tắc vai trò và quyền

| Vai trò | Yêu cầu theo đặc tả/hợp đồng | Hiện thực trong ứng dụng | Xác minh |
| --- | --- | --- | --- |
| Admin | Quản lý tài khoản; cùng Manager quản lý Giáo viên, Lớp; cùng Manager/User xem và cập nhật Sinh viên theo quyền server. | Menu có Tài khoản, Giáo viên, Lớp, Sinh viên và ba module học vụ; có màn danh sách/cấp/thu hồi tài khoản. | Menu và thao tác được kiểm thử mock trên Android. Không có tài khoản Admin để kiểm thử live. Quyền Admin với ba module học vụ chưa được đặc tả rõ. |
| Manager | Quản lý Giáo viên, Lớp; xem Sinh viên và tạo/sửa/xóa theo API; sáu module được hiển thị. Không cấp tài khoản. | Hub sáu ô ngang hàng; CRUD và quy trình tương ứng được nối API. | Login Manager thật, sáu GET và một số CRUD/UI được kiểm tra trên Pixel 5/API thật; xem §7 để biết giới hạn. GET danh sách Tài khoản trả 403. |
| User | Chỉ dùng nghiệp vụ Sinh viên theo phạm vi lớp GVCN được server lọc; chỉ sửa và đổi ảnh Sinh viên thuộc lớp mình, không thêm/xóa. Được đổi mật khẩu khi đã đăng nhập theo hợp đồng. | Menu chỉ hiển thị Sinh viên; không có chức năng thêm/xóa; form chỉnh sửa của User giới hạn theo luồng ứng dụng. | Menu/quyền/error được kiểm thử mock. Không có tài khoản User để xác minh live. Hợp đồng nói server lọc lớp; ứng dụng không tự khẳng định quyền thay server. |

Quyền cho Môn học, Điểm thi và Phân công giảng dạy chưa được nêu đầy đủ trong tài liệu nguồn được đối chiếu. Ứng dụng cung cấp các màn hình này cho Admin/Manager; hành vi của User và quy tắc server theo vai trò chưa được xác minh. Không coi sự hiện diện của nút hoặc kết quả mock là bằng chứng quyền API live.

## 4. Yêu cầu chức năng

### 4.1 Đăng nhập, phiên và tài khoản

- **FR-AUTH-01:** Cho phép gửi tên đăng nhập/mật khẩu tới `POST /api/TaiKhoan/login`, đọc token và role từ JWT, rồi mở giao diện phù hợp. **Đã triển khai;** login Manager thật đã trả 200 và mở Home trên Pixel 5. Admin/User chưa thử live.
- **FR-AUTH-02:** Các request đã xác thực gửi `Authorization: Bearer <token>`. Token giữ trong bộ nhớ phiên; không lưu cứng trong mã nguồn. **Đã triển khai;** Bearer được kiểm tra bằng mock và Manager live.
- **FR-AUTH-03:** Khi server trả 401, xóa phiên và yêu cầu đăng nhập lại; khi 403, báo không đủ quyền. **Đã triển khai và có test mock**; chưa có bằng chứng live với Admin/User.
- **FR-AUTH-04:** Người dùng đã đăng nhập có thể gửi yêu cầu đổi mật khẩu bằng mật khẩu cũ, mới và xác nhận tới endpoint đặc tả. Màn hình/endpoint có trong app; kết quả đổi mật khẩu live chưa kiểm tra.
- **FR-ACC-01:** Admin xem danh sách tài khoản, cấp tài khoản gắn mã Giáo viên/username/mật khẩu/vai trò, và thu hồi theo mã Giáo viên. **Đã triển khai;** test mock kiểm tra body/Bearer/403; Admin live chưa xác minh. Manager không được cấp hoặc thấy màn quản lý tài khoản.

### 4.2 Sáu module

- **FR-TEA-01 Giáo viên:** liệt kê, tìm/lọc, xem chi tiết, tạo, sửa, xóa; hỗ trợ ảnh đại diện. Theo đặc tả, Admin/Manager được phép. Các endpoint/API CRUD-avatar đã kiểm tra trực tiếp ở Sprint 3; phiên UI ngày 11/12 xác minh sửa và xóa, chưa xác minh tạo và upload avatar từ UI.
- **FR-CLS-01 Lớp:** liệt kê, tạo lớp, phân công giáo viên chủ nhiệm (GVCN), xóa lớp. Không có endpoint sửa thông tin lớp tổng quát trong hợp đồng. Theo đặc tả, Admin/Manager được phép. API tạo lớp và phân công đã có bằng chứng; UI phân công và xóa đã xác minh, UI tạo lớp chưa xác minh live.
- **FR-STU-01 Sinh viên:** tìm theo mã/tên, xem hồ sơ, tạo, cập nhật, xóa và tải ảnh đại diện. Admin/Manager được tạo/sửa/xóa. User chỉ sửa thông tin Sinh viên thuộc lớp được server cho phép và đổi ảnh, không tạo/xóa; User không đổi mã lớp. SĐT/email có thể để trống. Tìm, xem, sửa liên hệ, xóa đã xác minh từ UI Manager; tạo và upload ảnh có bằng chứng API riêng nhưng chưa chạy live qua UI trong phiên 5.2.
- **FR-SUB-01 Môn học:** liệt kê, xem chi tiết, tạo, sửa, xóa theo API. **Đã triển khai**; CRUD giao diện đã kiểm tra live với Manager, dữ liệu thử được xác nhận và dọn.
- **FR-GRD-01 Điểm thi:** liệt kê, xem, tạo, sửa, xóa; khóa bản ghi là cặp `maSV`–`maMH`, hai điểm có thể null theo Swagger. Ứng dụng chọn Sinh viên/Môn học và khóa cặp mã khi sửa. **Đã triển khai**; CRUD UI live với Manager, bao gồm điểm lần 2 null khi tạo và giá trị sửa được GET xác nhận. Không đặt thang điểm/giới hạn cục bộ khi nguồn không công bố.
- **FR-ASG-01 Phân công giảng dạy:** liệt kê, xem, tạo, sửa, xóa; chọn Giáo viên, Môn học, Lớp từ API; dùng `id` do server cấp cho xem/sửa/xóa. **Đã triển khai**; CRUD UI live với Manager và GET xác nhận kết quả.

### 4.3 Xử lý dữ liệu và lỗi

- **FR-ERR-01:** Hiển thị trạng thái tải/lỗi phù hợp; diễn giải lỗi HTTP đã nhận diện (400, 401, 403, 404; lỗi validation nếu có). **Có xử lý và test mock**; nội dung lỗi phụ thuộc response server.
- **FR-IMG-01:** Hiển thị ảnh theo `anhURI`, ghép đường dẫn tương đối với origin API và không ghép lặp URL tuyệt đối; hỗ trợ chọn/tải ảnh theo endpoint upload. **Đã có mã và test hỗ trợ ảnh/API;** tải ảnh/avatar live qua UI chưa được xác minh trong phiên 5.2.

## 5. Yêu cầu phi chức năng và ràng buộc

| ID | Yêu cầu/giới hạn | Hiện trạng và bằng chứng |
| --- | --- | --- |
| NFR-01 Nền tảng | Ứng dụng Android, minSdk 26; Java 11 source/target, XML/ViewBinding. | Khai báo trong `app/build.gradle.kts`; Pixel 5 dùng trong kiểm thử. |
| NFR-02 Kết nối | Gọi API HTTPS; cần quyền INTERNET; không cho cleartext traffic. | Manifest đặt `usesCleartextTraffic=false`; base URL HTTPS theo API contract. |
| NFR-03 Bảo vệ phiên | Không nhúng credential/JWT vào repository hoặc log body; session token chỉ trong bộ nhớ. | Có kiểm tra bàn giao và test; 401 xóa phiên. Đây không phải khẳng định kiểm toán bảo mật tổng thể. |
| NFR-04 Tách lớp | UI tách khỏi HTTP/repository/DTO; kiểu dữ liệu API dùng chung. | Các lớp `api/`, DTO, repository, activities và adapters hiện diện trong source. |
| NFR-05 Kiểm thử | Build và regression test phải chạy trên emulator phù hợp; mock không thay thế API thật. | 23 unit test và 25 Android test trên Pixel 5 thành công ngày 11/12/2026; kiểm tra live được mô tả riêng dưới đây. |
| NFR-06 Tính sẵn sàng | Nghiệp vụ cần mạng/API hoạt động và role được cấp; dữ liệu/role bị server từ chối thì app không thể cam kết hoàn tất. | Không có chế độ offline/demo role; lỗi server/auth phụ thuộc hệ thống ngoài app. |

## 6. Ngoài phạm vi

- Thay đổi, triển khai hoặc vận hành API/server, database, chính sách tài khoản và phân quyền backend.
- Chức năng offline, đồng bộ nền, phân tích/báo cáo ngoài màn hình module, hoặc giả lập role/demo.
- Bằng chứng kiểm thử live cho Admin/User khi không có tài khoản được cấp.
- Xác nhận các quy tắc chưa được công bố như thang điểm, chi tiết lỗi/response ngoài các trường đã quan sát, hoặc quyền học vụ cho mọi role.
- Bản mẫu HTML trong `docs/prototype/` là tham chiếu UI dùng dữ liệu minh họa, không thuộc ứng dụng chạy và không gọi API.

## 7. Tiêu chí nghiệm thu và bằng chứng

| Mã | Tiêu chí nghiệm thu | Kết quả hiện có | Phân loại bằng chứng |
| --- | --- | --- | --- |
| AC-01 | Ứng dụng cài/build được, mở ở Login; menu đổi theo role được nhận. | Build thành công; launcher là `LoginActivity`; menu Admin/Manager/User kiểm tra qua Android tests. | Build + Android test; menu role là mock/test, chỉ Manager login live. |
| AC-02 | Request có Bearer; 401 kết thúc phiên; 403 được xử lý. | Kiểm tra route/header/session/error. | MockWebServer; API Manager thật xác nhận 403 trên danh sách tài khoản. |
| AC-03 | Admin có thao tác quản lý tài khoản; Manager không thấy/quản lý tài khoản. | Màn hình và chặn quyền đã viết; Manager thật nhận 403 từ API tài khoản. | Admin UI bằng mock; Manager UI và 403 live. |
| AC-04 | Manager mở được sáu module và thao tác học vụ CRUD được server phản ánh. | Sáu danh sách mở được; CRUD Môn học, Điểm thi, Phân công giảng dạy đã thao tác UI; GET xác nhận và bản ghi thử được dọn. | Pixel 5 + API thật. |
| AC-05 | Quyền User giới hạn cập nhật Sinh viên trong phạm vi được server cho phép, không thêm/xóa. | Menu/luồng được kiểm tra bằng test; không có role live. | Android test/mock; chưa xác minh User live. |
| AC-06 | Các thao tác Sinh viên/Giáo viên/Lớp cơ bản hoạt động và dữ liệu tạm có thể dọn. | Sinh viên tìm/xem/sửa liên hệ/xóa; Giáo viên sửa/xóa; Lớp phân công GVCN/xóa đã chạy UI. API tạo Sinh viên/Giáo viên/Lớp và upload avatar có bằng chứng riêng Sprint 3. | UI+API thật cho thao tác nêu; UI tạo mới và upload avatar chưa xác minh trong phiên 5.2. |
| AC-07 | Unit và Android regression tests đạt. | `clean :app:assembleDebug :app:testDebugUnitTest` BUILD SUCCESSFUL (23 unit); `:app:connectedDebugAndroidTest` BUILD SUCCESSFUL (25/25 Pixel 5), 11/12/2026. | Build/test tự động; không phải bằng chứng quyền Admin/User live. |

## 8. Gaps và rủi ro còn lại

1. Không có Admin/User credential để xác minh login, role claim, CRUD tài khoản và quyền User trên backend thật. Các kết quả tương ứng chỉ là test/mock.
2. Quyền Admin/User trên ba module học vụ chưa được nêu đầy đủ trong tài liệu nguồn; cần xác nhận với đặc tả/server trước khi coi hành vi là yêu cầu ổn định.
3. UI tạo mới Giáo viên/Sinh viên/Lớp và UI chọn/upload avatar chưa chạy live trong phiên xác minh cuối; API và test mock có bằng chứng riêng.
4. Một số response/error server không có schema Swagger; API contract ghi rõ các trường quan sát được và các route/response chưa kiểm tra. Không coi đó là cam kết giao diện API.
5. Hợp đồng token 2 giờ đến từ tài liệu; thời hạn chưa được đo live. Chưa có yêu cầu offline hoặc cam kết hiệu năng định lượng trong nguồn được rà soát.

## 9. Traceability

- `FR-AUTH-*`, `FR-ACC-01`, quyền role: `docs/API_CONTRACT.md` mục endpoint/quyền và quy tắc Android; `LoginActivity`, `HomeActivity`, `ChangePasswordActivity`, `AccountListActivity`, `SessionManager`, `AuthClaims`, `ApiClient`; test API/auth và `Sprint2NavigationTest`.
- `FR-TEA-01`, `FR-CLS-01`, `FR-STU-01`, `FR-IMG-01`: API contract; `Teacher*Activity`, `Student*Activity`, `EditContactActivity`, `RecordFormActivity`, `ModuleListActivity`, `AvatarSupport`; `Sprint3FormTest`, `ClassModuleTest`, `AvatarSupportTest`; `docs/SPRINT5_VERIFICATION.md`.
- `FR-SUB-01`, `FR-GRD-01`, `FR-ASG-01`: `Subject*Activity`, `Grade*Activity`, `Assignment*Activity`, DTO/repository/API; `SubjectApiTest`, `GradeApiTest`, `AssignmentApiTest` và Android form tests; verification 5.2.
- `FR-ERR-01`, `NFR-02`–`NFR-04`: `ApiError`, `ApiResult`, `ApiRepository`, `ApiClient`, `AndroidManifest.xml`, `app/build.gradle.kts`; `ApiRepositoryTest` và test API theo module.
- Bằng chứng tổng hợp và giới hạn: `README.md`, `docs/PROJECT_PLAN.md`, `docs/SPRINT5_VERIFICATION.md`.
