# QLSV Android

Ứng dụng quản lý sinh viên cho Android Studio, viết bằng **Java**, giao diện **XML/ViewBinding** và dùng API HTTPS do giảng viên cung cấp. Gradle dùng **Kotlin DSL**. Project này là ứng dụng Android; máy chủ và cơ sở dữ liệu không nằm trong repository.

> **Trạng thái ghi nhận ngày 22/12/2026:** Sprint 1–5 đã hoàn thành theo [kế hoạch](docs/PROJECT_PLAN.md). Lần kiểm thử ứng dụng được ghi nhận gần nhất là 11/12/2026; xem [bằng chứng và giới hạn](docs/SPRINT5_VERIFICATION.md). Trước khi tiếp tục hoặc nộp, kiểm tra lại Git, khả năng truy cập API và khả năng build trên máy nhận.

## Bắt đầu nhanh

1. Clone [repository](https://github.com/nguyenhai2510/assigment-android) hoặc mở thư mục project này bằng Android Studio.
2. Để Android Studio đồng bộ Gradle và cài Android SDK mà project yêu cầu. Nếu máy chưa có `local.properties`, Android Studio có thể tạo file này theo đường dẫn SDK cục bộ; file không được đưa vào Git.
3. Khởi động máy ảo Pixel 5 hoặc một thiết bị Android tương thích (`minSdk 26`). Chọn cấu hình chạy `app`.
4. Đăng nhập bằng tài khoản API được cấp riêng. Ứng dụng không có tài khoản mẫu hay chế độ giả lập vai trò. Thiết bị cần truy cập được API HTTPS của giảng viên.

Có thể chạy từng bước kiểm tra từ PowerShell ở thư mục gốc:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Lệnh thứ hai cần máy ảo/thiết bị đang chạy. Nếu Gradle sync hoặc build lỗi trên máy mới, kiểm tra SDK, JDK do Android Studio chọn và kết nối tải dependency trước khi thay đổi mã ứng dụng.

## Chức năng hiện có

| Vai trò | Giao diện và thao tác ứng dụng |
| --- | --- |
| **Manager** | Trang chính dạng lưới 2 cột với sáu chức năng: Giáo viên, Lớp, Sinh viên, Môn học, Điểm thi và Phân công giảng dạy. Có các luồng danh sách/chi tiết và thao tác theo từng module; không có quản lý tài khoản. |
| **Admin** | Các chức năng như Manager và thêm Tài khoản để xem, cấp, thu hồi tài khoản. Quyền thực tế vẫn do API kiểm tra. |
| **User** | Trang chính chỉ hiện Sinh viên; có luồng xem và sửa hồ sơ theo phạm vi mà API cho phép, không có tạo/xóa. |

Ứng dụng mở ở `LoginActivity`, đọc vai trò từ JWT để điều hướng, hỗ trợ đổi mật khẩu và đăng xuất. Token được giữ trong bộ nhớ phiên; phản hồi 401 làm mất phiên và đưa người dùng về màn đăng nhập. Việc hiện/ẩn nút trên app hỗ trợ điều hướng, còn server quyết định quyền cuối cùng.

Các thao tác chính theo module:

- **Giáo viên, Sinh viên:** danh sách, tìm kiếm, chi tiết, tạo/sửa/xóa và ảnh đại diện. User chỉ có luồng sửa Sinh viên trong phạm vi server cho phép.
- **Lớp:** danh sách, tạo/xóa và phân công giáo viên chủ nhiệm; API hiện không có thao tác sửa thông tin lớp tổng quát.
- **Môn học:** danh sách, chi tiết và CRUD theo mã môn học.
- **Điểm thi:** danh sách, chi tiết và CRUD theo cặp mã Sinh viên–Môn học; điểm có thể để trống theo hợp đồng API.
- **Phân công giảng dạy:** danh sách, chi tiết và CRUD; sửa/xóa dùng `id` do server cấp.
- **Tài khoản:** xem danh sách, cấp và thu hồi, chỉ dành cho Admin trong giao diện.

Ma trận yêu cầu, quyền và tiêu chí nghiệm thu nằm trong [SRD](docs/SRD.md). Endpoint, DTO và các điểm chưa xác minh nằm trong [API contract](docs/API_CONTRACT.md). [Swagger của giảng viên](https://nguyenminhquang-001-site1.gtempurl.com/swagger/index.html) là nguồn tham khảo API trực tiếp; trạng thái server có thể thay đổi.

## Mức độ xác minh

| Bằng chứng | Kết quả đã ghi nhận | Giới hạn |
| --- | --- | --- |
| Build và kiểm thử tự động ngày 11/12/2026 | Build sạch thành công; 23 unit test và 25/25 Android test trên Pixel 5. | Test với mock không chứng minh mọi quyền hay thao tác trên server thật. |
| API thật với Manager | Đăng nhập, sáu danh sách và các thao tác thử được ghi trong [biên bản 5.2](docs/SPRINT5_VERIFICATION.md). | Kết quả phản ánh server tại thời điểm kiểm tra. |
| Giao diện thật với Manager trên Pixel 5 | Mở sáu module; tìm/xem/sửa liên hệ/xóa Sinh viên; CRUD Môn học, Điểm thi, Phân công giảng dạy; sửa/xóa Giáo viên; phân công GVCN/xóa Lớp; đăng xuất. | UI tạo mới Sinh viên/Giáo viên/Lớp và chọn/upload avatar chưa được thử live trong phiên 5.2. |
| Admin và User | Điều hướng, quyền và một số lời gọi được kiểm tra bằng test mock. | Chưa có tài khoản thật để kiểm thử hai vai trò trên API live. |

Dữ liệu thử của phiên kiểm thử live đã được dọn theo biên bản. Chức năng đổi mật khẩu đã có giao diện và test liên quan nhưng chưa được thử live bằng tài khoản được cấp. Không coi prototype hoặc kiểm thử mock là bằng chứng thao tác thật.

## Cấu trúc project

| Đường dẫn | Nội dung |
| --- | --- |
| `app/src/main/java/com/example/qlsv/` | Activity, adapter và helper giao diện. `LoginActivity` là launcher; `MainActivity` thử nghiệm cũ còn trong source nhưng không phải điểm khởi chạy. |
| `app/src/main/java/com/example/qlsv/api/` | Retrofit client, endpoint, repository, DTO, JWT/session và xử lý lỗi HTTP. |
| `app/src/main/res/layout/` | Giao diện XML được dùng qua ViewBinding. |
| `app/src/test/` | Unit test và MockWebServer. |
| `app/src/androidTest/` | Kiểm thử giao diện trên thiết bị. |
| `docs/` | Yêu cầu, thiết kế, hợp đồng API, kế hoạch và bằng chứng. |
| `docs/prototype/` | Bản mẫu UI dùng dữ liệu minh họa; không gọi API. |

Thiết kế hiện thực và luồng dữ liệu được mô tả trong [SDD](docs/SDD.md).

## Đọc tài liệu và tiếp tục phát triển

- [Mục lục tài liệu](docs/README.md): thứ tự đọc và nguồn sự thật khi tài liệu khác nhau.
- [SRD](docs/SRD.md): yêu cầu, vai trò, phạm vi và tiêu chí nghiệm thu.
- [SDD](docs/SDD.md): kiến trúc hiện có, luồng phiên, điều hướng và các quyết định thiết kế.
- [Quy trình theo đặc tả](docs/SPEC_DRIVEN_WORKFLOW.md): cập nhật yêu cầu → thiết kế/API → mã/test → bằng chứng/tiến độ.
- [Kế hoạch sprint](docs/PROJECT_PLAN.md) và [thông tin tiếp nối](docs/CONTINUATION.md): trạng thái được ghi nhận, việc cần kiểm tra trước khi làm.
- [AGENTS.md](AGENTS.md): hướng dẫn dành cho AI làm việc trong repository.

Tài liệu kỹ thuật gốc của giảng viên ở `D:/Download/Tài liệu đặc tả kỹ thuật QLSV_V3.docx`, ngoài repository. Khi thay đổi chức năng hoặc quyền, đối chiếu tài liệu gốc, Swagger, hành vi API và mã hiện tại; ghi rõ điều đã xác minh và điều còn giả định. Không đưa tài khoản, mật khẩu, JWT hoặc dữ liệu cá nhân thật vào source, test, tài liệu hay issue.

## Bàn giao project

Phạm vi người dùng đã chốt là **project Android Studio**, không phải báo cáo Word. Mốc nộp đã thông báo là **23/12/2026**. Người nhận có thể clone nhánh `main`, mở thư mục gốc bằng Android Studio, đồng bộ Gradle rồi chạy cấu hình `app`. `local.properties`, thư mục `build/` và các file máy cá nhân được tạo trên từng máy, không cần đưa vào bản nộp. Trước khi trình bày theo vai trò Admin/User, cần có tài khoản thật để xác minh riêng trên server.
