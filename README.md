# QLSV Android

Project Android Studio cho ứng dụng quản lý sinh viên dùng API do giảng viên cung cấp. Mục tiêu nộp **project Android Studio trước 23/12/2026**. Ứng dụng viết bằng **Java**, giao diện **XML/ViewBinding**, cấu hình Gradle dùng **Kotlin DSL**.

> **Tài liệu dự án:** [Bắt đầu tại đây](docs/README.md) để đọc SRD, SDD, quy trình phát triển theo đặc tả và thông tin tiếp nối.

> **Đọc tiến độ trước khi làm việc:** [Kế hoạch và nhật ký sprint](docs/PROJECT_PLAN.md). File này ghi việc đã làm, việc đang làm, blocker, quyết định và bằng chứng kiểm thử. AI làm việc trong repo cũng cần đọc [AGENTS.md](AGENTS.md).

## Hiện trạng

- Launcher là `LoginActivity`: đăng nhập tài khoản thật, đọc role từ JWT, vào trang chức năng theo role; hỗ trợ đổi mật khẩu và đăng xuất. Token chỉ giữ trong bộ nhớ, 401 đưa về Login.
- Manager có hub phương án A gồm sáu ô ngang hàng. Sprint 3 đã thêm CRUD/avatar Sinh viên và Giáo viên; Lớp có tạo/xóa/phân công GVCN. Sprint 4 đã thêm danh sách, chi tiết và CRUD cho Môn học, Điểm thi và Phân công giảng dạy. Admin có thêm ô Tài khoản để xem danh sách, cấp và thu hồi tài khoản; User chỉ thấy Sinh viên.
- Sinh viên có luồng tìm theo mã/tên, xem hồ sơ, sửa, tạo/xóa và avatar. User được sửa hồ sơ Sinh viên thuộc lớp mình (server kiểm quyền), nhưng không thể thêm/xóa và không đổi mã lớp. SĐT/email Sinh viên được phép bỏ trống. `MainActivity` thử nghiệm cũ còn trong source nhưng không còn là launcher.
- `ApiClient` dùng URL API của thầy; `QlsvApi`/`ApiDtos`/`ApiRepository` tách HTTP khỏi màn hình.
- [Bản mẫu Manager và luồng Sinh viên](docs/prototype/manager-student-flow.html) dùng dữ liệu minh họa, không kết nối API. Manager đã chốt bố cục **A: sáu ô chức năng trên lưới 2 cột**.
- Build và test thành công ngày 11/12/2026: 23 unit test và 25/25 Android test trên Pixel 5 qua. [Bằng chứng kiểm thử 5.2](docs/SPRINT5_VERIFICATION.md) phân biệt test mock, API thật và thao tác UI đã xác minh.
- [Hợp đồng API đã đối chiếu](docs/API_CONTRACT.md) ghi DTO, response GET thật của Manager, quyền và các điểm chưa xác minh.

## Yêu cầu và API

- [Swagger của giảng viên](https://nguyenminhquang-001-site1.gtempurl.com/swagger/index.html); bản JSON ở `/swagger/v1/swagger.json`.
- Tài liệu gốc người dùng cung cấp: `D:/Download/Tài liệu đặc tả kỹ thuật QLSV_V3.docx`. Tài liệu này hiện nằm ngoài repository; các quyết định và điểm chưa rõ được ghi trong [kế hoạch](docs/PROJECT_PLAN.md).
- API dùng JWT. Sau `POST /api/TaiKhoan/login`, các request cần `Authorization: Bearer <token>`; lớp mạng xóa token khi nhận 401 và các màn đã xác thực quay về Login. Không ghi tài khoản, mật khẩu hoặc JWT vào source.
- Sáu module trong Swagger: **Giáo viên, Lớp, Sinh viên, Môn học, Điểm thi, Phân công giảng dạy**. Đặc tả quyền nêu rõ Admin, Manager và User cho các chức năng tài khoản/giáo viên/lớp/sinh viên; quyền ba module học vụ cần kiểm tra thêm với server.
- Admin quản lý tài khoản; Manager không cấp tài khoản. User chỉ thấy chức năng Sinh viên và quyền sửa do server quyết định. Project nộp dùng tài khoản thật, không có chế độ giả lập role. Hiện chưa có tài khoản Admin/User để kiểm thử live; quyền và API tài khoản được kiểm tra bằng test mock.

## Mở và chạy project

1. Mở thư mục gốc này bằng Android Studio và để Gradle sync. Android Studio sẽ tạo `local.properties` cho SDK trên máy; file này không được đưa vào Git.
2. Chọn máy ảo Pixel 5 hoặc thiết bị Android tương thích (`minSdk 26`).
3. Chạy cấu hình `app`, hoặc build và test bằng PowerShell: `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` (cần máy ảo đang chạy cho lệnh cuối).

`:app:assembleDebug :app:testDebugUnitTest` và `:app:connectedDebugAndroidTest` đã báo `BUILD SUCCESSFUL` ngày 11/12/2026 (23 unit, 25 Android test). MockWebServer kiểm tra DTO, Bearer/401/403, quyền và CRUD. Manager đã đăng nhập thật trên Pixel 5: sáu module tải dữ liệu; luồng Sinh viên tìm/xem/sửa liên hệ/xóa, CRUD Môn học/Điểm thi/Phân công giảng dạy, sửa/xóa Giáo viên, phân công GVCN/xóa Lớp và đăng xuất được kiểm tra với API thật. Dữ liệu thử đã dọn; [bằng chứng và giới hạn](docs/SPRINT5_VERIFICATION.md) ghi rõ. UI tạo mới Giáo viên/Sinh viên/Lớp và chọn ảnh đại diện chưa chạy live trong phiên 5.2; API của các chức năng này đã được kiểm tra trực tiếp ở Sprint 3. Admin/User chưa có tài khoản live. Không dùng tài khoản Manager để kiểm thử đổi mật khẩu live nhằm giữ thông tin đăng nhập đã được cấp.

## Cấu trúc và bàn giao

| Vị trí | Mục đích |
| --- | --- |
| `app/src/main/java/com/example/qlsv/` | Android Java: các Activity của Sprint 2, adapter danh sách và lớp `api/`; `MainActivity` thử cũ không còn được điều hướng tới. |
| `app/src/main/res/layout/` | Giao diện XML hiện có. |
| `docs/PROJECT_PLAN.md` | Kế hoạch sprint, trạng thái và nhật ký bàn giao; đọc đầu tiên khi tiếp tục. |
| `docs/prototype/` | Bản mẫu giao diện đã duyệt, chỉ để tham chiếu. |
| `.agents/skills/ui-ux-pro-max/` | Skill tra cứu thiết kế và khả năng sử dụng giao diện. |

**Trạng thái bàn giao:** Sprint 1–5 đã hoàn thành theo [kế hoạch](docs/PROJECT_PLAN.md). Nộp thư mục project Android Studio từ nhánh `main`; trên máy nhận, mở thư mục gốc, để Gradle sync rồi chạy cấu hình `app`. File `local.properties` và thư mục build được tạo trên từng máy và không cần nộp. Các giới hạn kiểm thử Admin/User và một số thao tác UI được ghi trong [biên bản 5.2](docs/SPRINT5_VERIFICATION.md).
