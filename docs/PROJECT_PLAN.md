# Kế hoạch và tiến độ Android QLSV

> Cập nhật lần cuối: 2026-12-22 (tài liệu; trạng thái triển khai giữ theo bằng chứng 11/12) · Mốc nộp: 2026-12-23 · Phạm vi nộp: project Android Studio.

## Đọc trước khi tiếp tục

- **Bộ tài liệu mới (22/12/2026):** [mục lục](README.md), [SRD](SRD.md), [SDD](SDD.md), [quy trình theo đặc tả](SPEC_DRIVEN_WORKFLOW.md), [tiếp nối](CONTINUATION.md). Tài liệu mô tả hiện trạng; không bổ sung chức năng Android hay bằng chứng chạy mới.

- **Việc đang tập trung:** Sprint 1–5 đã hoàn thành; project Android Studio sẵn sàng bàn giao theo phạm vi đã chốt.
- **Bước kế tiếp:** nộp project Android Studio từ nhánh `main` trước hạn 23/12/2026; mở thư mục gốc và để Gradle sync khi chuyển sang máy khác.
- **Nguồn yêu cầu:** `D:/Download/Tài liệu đặc tả kỹ thuật QLSV_V3.docx` và [Swagger API](https://nguyenminhquang-001-site1.gtempurl.com/swagger/index.html). Khi khác nhau, kiểm tra hành vi API hiện tại và ghi quyết định tại đây.
- **Không đưa thông tin đăng nhập hoặc JWT vào repository.** Admin/User chưa có tài khoản để kiểm thử trên server thật; kiểm thử live CRUD/avatar cần đăng nhập Manager trực tiếp trên máy ảo.

## Hiện trạng đã xác minh

| Hạng mục | Trạng thái | Bằng chứng / giới hạn |
| --- | --- | --- |
| Bố cục Manager A | Hoàn thành bản mẫu | Lưới 2 cột, sáu module ngang hàng; người dùng đã chọn phương án A. |
| Luồng Sinh viên mẫu | Hoàn thành bản mẫu | [manager-student-flow.html](prototype/manager-student-flow.html): chức năng → tìm → hồ sơ → sửa liên hệ; dùng dữ liệu minh họa, không gọi API. |
| UI UX Pro Max | Đã cài | `.agents/skills/ui-ux-pro-max/`; tra cứu UX từ thư mục dự án đã chạy thành công. |
| Android hiện có | Sprint 5 hoàn thành | Login/JWT role, hub Manager A, CRUD hồ sơ/lớp và ba module học vụ; Admin có quản lý tài khoản. `MainActivity` thử cũ không còn là launcher. |
| Kết nối API | Sprint 3 tích hợp | `ApiRepository` dùng JWT trong bộ nhớ; CRUD/ảnh hai nhóm hồ sơ và thao tác Lớp đã nối endpoint. 401 xóa phiên và UI về Login. |
| API của thầy | Đã đối chiếu và thử Manager | `/swagger/v1/swagger.json` HTTP 200, 20 path/36 operation. Ngày 2026-12-09, CRUD Sinh viên/Giáo viên, tạo/xóa Lớp, phân công GVCN và upload hai avatar trên bản ghi tạm đều trả 2xx; dọn bản ghi rồi GET hồ sơ trả 404. Đây là kiểm thử API trực tiếp, chưa chứng minh toàn bộ thao tác UI mutation trên Pixel 5. |
| Build Android hiện tại | Thành công trên Pixel 5 | `clean :app:assembleDebug :app:testDebugUnitTest` BUILD SUCCESSFUL (23 unit test); `:app:connectedDebugAndroidTest` BUILD SUCCESSFUL (25 Android test, Pixel 5) ngày 2026-12-11. |

AI tiếp theo cần xem `git status` trước khi sửa và giữ nguyên những thay đổi không thuộc subsprint mình làm.

## Tổng thể sprint

| Sprint | Kết quả cuối sprint | Trạng thái | Issue cha |
| --- | --- | --- | --- |
| 1. Nền tảng và hợp đồng API | Build gốc, hợp đồng API, lớp kết nối chung | Hoàn thành | [#1](https://github.com/nguyenhai2510/assigment-android/issues/1) |
| 2. Đăng nhập và Manager | Đăng nhập thật, hub A, luồng Sinh viên đầu tiên | Hoàn thành | [#2](https://github.com/nguyenhai2510/assigment-android/issues/2) |
| 3. Hồ sơ và lớp | Sinh viên, Giáo viên, Lớp theo quyền Manager | Hoàn thành | [#3](https://github.com/nguyenhai2510/assigment-android/issues/3) |
| 4. Học vụ | Môn học, Điểm thi, Phân công giảng dạy | Hoàn thành | [#4](https://github.com/nguyenhai2510/assigment-android/issues/4) |
| 5. Phân quyền và bàn giao | Admin/User, kiểm thử, project nộp | Hoàn thành | [#5](https://github.com/nguyenhai2510/assigment-android/issues/5): 5.1–5.3 đạt tiêu chí và có bằng chứng; Admin/User live chưa có tài khoản. |

## Chi tiết subsprint

**Trạng thái hợp lệ:** `Chưa bắt đầu`, `Đang làm`, `Bị chặn`, `Hoàn thành`. Công việc bản mẫu ở trên là phần chuẩn bị, không tính là Android đã triển khai.

| Mã | Kết quả và điều kiện hoàn thành | Phụ thuộc | Trạng thái | Bằng chứng / Issue |
| --- | --- | --- | --- | --- |
| **1.1** | Giữ thay đổi hiện có; build project gốc thành công; thiết lập `gh` và issue cha/con trong `nguyenhai2510/assigment-android`. | — | Hoàn thành | [#6](https://github.com/nguyenhai2510/assigment-android/issues/6): `:app:assembleDebug` BUILD SUCCESSFUL (35 tasks); `gh` xác thực đúng repo; 5 issue cha + 15 issue con đã tạo. |
| **1.2** | Đối chiếu Swagger và đặc tả; ghi DTO, response thực tế, quyền, các điểm chưa xác minh. Dùng đăng nhập Manager và GET để kiểm tra response nếu cần. | 1.1 | Hoàn thành | [#7](https://github.com/nguyenhai2510/assigment-android/issues/7); [API_CONTRACT.md](API_CONTRACT.md): Swagger 20 path/36 operation; login Manager 200, GET sáu module 200, danh sách tài khoản 403, response và giới hạn đã ghi. |
| **1.3** | Thay URL cũ; tạo DTO/repository, Bearer interceptor và xử lý lỗi mạng, 400/401/403/404. Không lưu token lâu dài. | 1.2 | Hoàn thành | [#8](https://github.com/nguyenhai2510/assigment-android/issues/8); `:app:testDebugUnitTest :app:assembleDebug` BUILD SUCCESSFUL, 2 test mock server qua; URL, Bearer/401, DTO sáu module và ánh xạ lỗi đã triển khai. |
| **2.1** | Login thật, đọc role từ JWT, đổi mật khẩu, đăng xuất; 401 quay lại Login. Không suy role từ username. | 1.3 | Hoàn thành | [#9](https://github.com/nguyenhai2510/assigment-android/issues/9); login Manager live, đổi mật khẩu mock + UI validation, logout live; Android test Admin/Manager/User và 401 qua. Xem [bằng chứng](SPRINT2_VERIFICATION.md). |
| **2.2** | Trang Manager A có sáu module ngang hàng, điều hướng và trạng thái tải/rỗng/lỗi trên Pixel 5. | 2.1 | Hoàn thành | [#10](https://github.com/nguyenhai2510/assigment-android/issues/10); sáu ô 2 cột, điều hướng module, GET Giáo viên live; lỗi mạng/thử lại và trạng thái rỗng đã kiểm tra trên Pixel 5. |
| **2.3** | Tìm Sinh viên theo mã/tên → danh sách → hồ sơ → sửa số điện thoại/email → tải lại từ API. | 2.2 | Hoàn thành | [#11](https://github.com/nguyenhai2510/assigment-android/issues/11); tìm mã và tên không dấu, GET hồ sơ, PUT liên hệ bản ghi thử, UI/GET tải lại giá trị mới; DELETE dọn và GET 404. |
| **3.1** | Sinh viên: thêm/sửa/xóa có xác nhận, avatar; model và form dùng các trường API `ngaySinh`, `dienThoai`, `email`. | 2.3 | Hoàn thành | [#12](https://github.com/nguyenhai2510/assigment-android/issues/12); sửa ba lỗi review ngày 2026-12-10: User mở form sửa đầy đủ Sinh viên hiện có, server quyết định quyền theo lớp; SĐT/email Sinh viên được để trống và JSON gửi `null`; bản nháp form được giữ khi Activity tạo lại. `:app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (15 unit + 16 Android test, Pixel 5). API thật với bản ghi tạm trước đó: POST 201, GET 200, PUT 200, upload 200, DELETE 200, GET sau dọn 404. Chưa kiểm thử mutation đầy đủ từ UI thật. |
| **3.2** | Giáo viên: danh sách, chi tiết, CRUD, avatar và phản hồi lỗi dữ liệu. | 2.1 | Hoàn thành | [#13](https://github.com/nguyenhai2510/assigment-android/issues/13); build + test Pixel 5 qua. `TeacherListActivity` (tìm kiếm, ảnh, tải lại), chi tiết/form CRUD/avatar, ánh xạ lỗi dữ liệu. API thật với bản ghi tạm: POST 201, GET 200, PUT 200, upload 200, DELETE 200, GET sau dọn 404. Chi tiết Giáo viên thật đã mở trên Pixel 5; chưa thử toàn bộ mutation từ UI. |
| **3.3** | Lớp: danh sách, tạo/xóa và phân công giáo viên chủ nhiệm bằng endpoint tương ứng. | 3.2 | Hoàn thành | [#14](https://github.com/nguyenhai2510/assigment-android/issues/14); build + 14 unit test + 15 Android test trên Pixel 5 qua. `ModuleListActivity` hiển thị GVCN, tạo/xóa/phân công có xác nhận và phản hồi lỗi; `ClassModuleTest` + MockWebServer 400/404. API thật với lớp tạm: POST 201, phân công 200, DELETE 200. Chưa thử toàn bộ mutation từ UI thật. |
| **4.1** | Môn học: danh sách, chi tiết và CRUD. | 2.2 | Hoàn thành | [#15](https://github.com/nguyenhai2510/assigment-android/issues/15); `ModuleListActivity` mở danh sách/chi tiết, `SubjectFormActivity` tạo/sửa, xác nhận xóa; MockWebServer kiểm tra 5 endpoint, body/Bearer/lỗi 400. `:app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (17 unit + 18 Android test, Pixel 5). API thật từ chối đăng nhập Manager ngày 2026-12-10; chưa thử mutation live. |
| **4.2** | Điểm thi: danh sách và CRUD; cặp `maSV`–`maMH` xác định bản ghi khi xem/sửa/xóa. | 3.1, 4.1 | Hoàn thành | [#16](https://github.com/nguyenhai2510/assigment-android/issues/16); `ModuleListActivity` mở danh sách/chi tiết; `GradeFormActivity` chọn Sinh viên/Môn học từ API, lưu điểm nullable, khóa cặp mã khi sửa, xóa có xác nhận. MockWebServer kiểm tra 5 endpoint, cặp route, body/Bearer/null/404. `:app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (19 unit + 22 Android test, Pixel 5). Chưa kiểm thử live do đăng nhập Manager bị từ chối trong lần thử 4.1. |
| **4.3** | Phân công giảng dạy: danh sách và CRUD; chọn giáo viên, môn, lớp từ dữ liệu thật; dùng `id` API cho sửa/xóa. | 3.2, 3.3, 4.1  | Hoàn thành | [#17](https://github.com/nguyenhai2510/assigment-android/issues/17); `ModuleListActivity` mở danh sách/chi tiết; `AssignmentFormActivity` nạp Giáo viên/Môn học/Lớp từ API để chọn, lưu body ba mã; sửa/xóa dùng `id` server. MockWebServer kiểm tra 5 endpoint, body/Bearer/403. `:app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest` BUILD SUCCESSFUL (21 unit + 25 Android test, Pixel 5). Chưa kiểm thử mutation live vì đăng nhập Manager gần nhất bị từ chối. |
| **5.1** | Admin có quản lý tài khoản; User chỉ thấy thao tác Sinh viên được đặc tả. Kiểm tra menu/quyền và xử lý 403; app nộp không có đổi role giả lập. | 2.1–4.3 | Hoàn thành | [#18](https://github.com/nguyenhai2510/assigment-android/issues/18): `AccountListActivity` + GET/POST/DELETE tài khoản; menu Admin có ô Tài khoản, Manager/User không có. `:app:assembleDebug :app:testDebugUnitTest` BUILD SUCCESSFUL (23 unit); `:app:connectedDebugAndroidTest` BUILD SUCCESSFUL (25 Android test, Pixel 5), mock kiểm tra Bearer, body và 403. Chưa thử Admin live vì không có tài khoản. |
| **5.2** | Test mapping DTO, Bearer/401, phân quyền và lỗi bằng mock; chạy luồng Manager với API thật trên Pixel 5. Ghi rõ phần Admin/User chưa thể xác minh live. | 5.1 | Hoàn thành | [#19](https://github.com/nguyenhai2510/assigment-android/issues/19), [bằng chứng](SPRINT5_VERIFICATION.md): `clean :app:assembleDebug :app:testDebugUnitTest` BUILD SUCCESSFUL (23 unit); `:app:connectedDebugAndroidTest` BUILD SUCCESSFUL (25/25 Pixel 5). Login Manager, sáu module, tìm/xem/sửa/xóa Sinh viên, CRUD Môn học/Điểm thi/Phân công giảng dạy, sửa/xóa Giáo viên, phân công GVCN/xóa Lớp và logout đã chạy với API thật; dữ liệu thử dọn sạch. Admin/User chỉ kiểm tra bằng mock; UI tạo mới Giáo viên/Sinh viên/Lớp và avatar chưa chạy live. |
| **5.3** | Build sạch; kiểm tra không có mật khẩu/token; README đúng thực tế; kiểm tra repository và đóng issue hoàn tất trước hạn nộp. | 5.2 | Hoàn thành | [#20](https://github.com/nguyenhai2510/assigment-android/issues/20): build sạch của 5.2 trên mã app hiện tại; báo cáo XML ghi 23/23 unit và 25/25 Android test Pixel 5, 0 lỗi. Từ commit mã đã build đến nay chỉ thay đổi README/tài liệu. Quét source chính và lịch sử không thấy tài khoản Manager/JWT thật; SessionManager giữ token trong bộ nhớ, không có body logger; local.properties và build được Git ignore. Gradle wrapper, launcher Login, README và nhánh main đã đối chiếu. |

## Quy tắc thiết kế và API

- Android dùng **Java + XML/ViewBinding**, Gradle Kotlin DSL. Tổ chức luồng `UI → repository → Retrofit`; giữ mã nghiệp vụ và xử lý HTTP ra khỏi view khi triển khai.
- Manager và Admin có sáu module theo Swagger. User được hiển thị các chức năng Sinh viên/đổi mật khẩu theo ma trận trong đặc tả; quyền của ba module học vụ chưa được đặc tả đầy đủ, nên 403 từ server là kết quả có thẩm quyền.
- Token JWT có thời hạn theo đặc tả; app gắn `Authorization: Bearer …` và yêu cầu đăng nhập lại khi nhận 401.
- Chỉ dùng tài khoản thật. Admin/User được kiểm thử bằng mock cho tới khi có tài khoản hợp lệ; không ghi nhận là đã kiểm thử trên server thật.
- CRUD thử trên server dùng dữ liệu thử nhận diện được và dọn lại sau kiểm tra. Kết quả lỗi hoặc quyền trái kỳ vọng phải được ghi vào nhật ký dưới đây.
- Không gọi MCP Figma. Bản mẫu HTML là tài liệu tham chiếu giao diện; mã Android là sản phẩm nộp.

## Cách cập nhật file này

1. **Khi bắt đầu hoặc kết thúc một subsprint, hoặc gặp blocker:** sửa trạng thái dòng subsprint, trạng thái sprint tổng thể, `Việc đang tập trung` và `Bước kế tiếp` ở đầu file trong cùng lượt làm việc.
2. **Khi đánh dấu Hoàn thành:** điền bằng chứng kiểm tra vào cột cuối: lệnh build/test và kết quả, thao tác trên máy ảo, commit/PR hoặc issue. Mã đã viết nhưng chưa kiểm tra vẫn là `Đang làm`.
3. **Khi Bị chặn:** ghi nguyên nhân, việc đã thử và điều kiện mở chặn vào nhật ký. Không tự suy đoán rằng tài khoản Admin/User hoặc API mới đã có.
4. **Khi có quyết định mới hoặc API thay đổi:** cập nhật mục Quyết định/Nhật ký; sửa tiêu chí subsprint liên quan nếu cần. Ghi ngày cập nhật thật ở đầu file, giữ các mốc cũ trong nhật ký.
5. **GitHub Issues:** một issue cha mỗi sprint và issue con mỗi subsprint đã được tạo, liên kết vào bảng. `docs/agents/issue-tracker.md` quy định cách dùng `gh`; CLI có tại `%LOCALAPPDATA%\\Microsoft\\WinGet\\Links\\gh.exe` nếu PowerShell hiện tại chưa nhận `gh` từ PATH. File này là bản đọc nhanh trạng thái; issue chứa chi tiết thực hiện.

## Quyết định và nhật ký

| Ngày | Quyết định / sự kiện | Tác động |
| --- | --- | --- |
| 2026-12-09 | Người dùng chốt bố cục Manager A, sáu module ngang hàng. | 2.2 triển khai theo bản mẫu này. |
| 2026-12-09 | Chỉ dùng tài khoản thật cho ba role; không thêm chế độ Demo role. | 5.1–5.2 dùng mock để kiểm tra Admin/User khi chưa có credential. |
| 2026-12-09 | Chỉ nộp project Android Studio; không tiếp tục quyển báo cáo hoặc MCP Figma. | Các sprint tập trung vào mã và kiểm thử Android. |
| 2026-12-09 | Tạo kế hoạch và README để bàn giao qua các AI. | Sprint 1.1 là bước triển khai kế tiếp. |
| 2026-12-09 | Sprint 1.1: build gốc thành công; `gh` đã xác thực đúng repo; tạo 5 issue cha và 15 issue con. | Hoàn thành 1.1; bắt đầu 1.2. |
| 2026-12-09 | Sprint 1.2: đối chiếu đặc tả, Swagger và response Manager thật; không gọi mutation. | Hoàn thành 1.2; 1.3 triển khai kết nối theo dữ liệu thực tế. |
| 2026-12-09 | Sprint 1.3: thêm lớp API có kiểu dữ liệu riêng, giữ token trong bộ nhớ và xóa khi 401; bỏ body logging. Build và 2 test mock server qua. | Hoàn thành Sprint 1; Sprint 2.1 sẽ nối UI đăng nhập và thay dần màn thử cũ. |
| 2026-12-09 | Sprint 2: login thật và JWT role; hub Manager A; tìm/xem/sửa liên hệ Sinh viên với API thật. Build + 6 unit test + 5 Android test qua trên Pixel 5; bản ghi thử được dọn. | Hoàn thành 2.1–2.3; tiếp tục Sprint 3.1. Admin/User chỉ kiểm thử bằng Android test vì chưa có tài khoản live. |
| 2026-12-09 | Sprint 3.1: chốt phân quyền `USER` chỉ sửa SĐT/Email qua `EditContactActivity` còn Manager/Admin dùng `RecordFormActivity`; bổ sung dropdown `Mã lớp` (`GET /api/Lop`), DatePicker `YYYY-MM-DD`, thumbnail danh sách Sinh viên. | Build + unit test + Android test trên Pixel 5 qua; live CRUD/avatar chờ phiên đăng nhập Manager trực tiếp trên máy ảo. |
| 2026-12-09 | Sprint 3.2: tách `TeacherListActivity` + `TeacherListAdapter` (tìm kiếm không dấu, thumbnail, SwipeRefresh), sửa layout `TeacherDetailActivity`, nâng cấp `ApiError` đọc `ValidationProblemDetails` (`errors`) và `409`. | Build + 12 unit test + 14 Android test trên Pixel 5 qua; đóng #12 và #13. Sẵn sàng sang Sprint 3.3 (Lớp). |
| 2026-12-10 | Sprint 3.3: nâng cấp quản lý Lớp trong `ModuleListActivity` (`SwipeRefreshLayout`, `dialog_class_create.xml` với `TextInputLayout` + lỗi nội tuyến, hiển thị tên GVCN, đánh dấu GVCN hiện tại khi phân công, xác nhận xóa/phân công). | Build + 14 unit test + 15 Android test trên Pixel 5 qua; đóng #14 và #3 (hoàn thành Sprint 3). Chuyển sang Sprint 4.1 (Môn học). |
| 2026-12-10 | Bổ sung bằng chứng Sprint 3 từ API thật bằng tài khoản Manager trong phiên tạm, không lưu credential/token: tạo/sửa/xóa Sinh viên và Giáo viên, upload hai avatar, tạo/xóa Lớp và phân công GVCN đều 2xx; GET sau dọn hồ sơ trả 404. | Xác nhận hợp đồng endpoint mutation; chưa thay thế kiểm thử thao tác UI thật trên Pixel 5. |
| 2026-12-10 | Sửa ba lỗi review Sprint 3.1: thay quyết định `USER` chỉ sửa liên hệ ở dòng nhật ký 2026-12-09 bằng quyền sửa hồ sơ Sinh viên thuộc lớp mình theo đặc tả; giữ mã lớp hiện có vì User không có quyền `GET /api/Lop`. Cho phép SĐT/email Sinh viên là `null` và lưu bản nháp khi Activity tạo lại. | Build + 15 unit test + 16 Android test Pixel 5 qua; Sprint 3 trở lại Hoàn thành, tiếp tục 4.1. |


| 2026-12-10 | Sprint 4.1: triển khai danh sách, chi tiết và CRUD Môn học; 17 unit + 18 Android test qua trên Pixel 5. Lần đăng nhập Manager để kiểm tra live trả lỗi tài khoản/mật khẩu nên không gọi mutation. | Hoàn thành 4.1 theo tiêu chí build/mock/Pixel 5; API live cần kiểm tra lại khi có phiên hợp lệ. Tiếp tục 4.2. |



| 2026-12-10 | Sprint 4.2: triển khai danh sách/chi tiết và CRUD Điểm thi theo cặp mã Sinh viên–Môn học; hai điểm nullable theo Swagger, không tự đặt thang điểm vì API chưa công bố. Build + 19 unit + 22 Android test qua trên Pixel 5. | Hoàn thành 4.2 theo tiêu chí build/mock/Pixel 5; live API chưa kiểm thử do thiếu phiên Manager hợp lệ. Tiếp tục 4.3. |



| 2026-12-10 | Sprint 4.3: hoàn thiện CRUD Phân công giảng dạy, chọn ba danh mục API và dùng id server cho chi tiết/sửa/xóa. Build + 21 unit + 25 Android test qua trên Pixel 5. | Hoàn thành Sprint 4 theo tiêu chí build/mock/Pixel 5; các mutation học vụ chưa kiểm thử live do không có phiên Manager hợp lệ. Tiếp tục Sprint 5.1. |
| 2026-12-10 | Sprint 5.1: thêm quản lý tài khoản Admin (danh sách/cấp/thu hồi), chặn vào màn đối với Manager/User; 23 unit test và 25 Android test qua. Login Manager live thử lại trả HTTP 400; người dùng xác nhận chưa có tài khoản mới. | Hoàn thành 5.1 bằng mock/Pixel 5. 5.2 bị chặn riêng ở kiểm thử Manager live; Admin/User cũng chưa thể xác minh live. Tiếp tục phần bàn giao không phụ thuộc credential. |
| 2026-12-10 | Sprint 5.3: `clean :app:assembleDebug :app:testDebugUnitTest` BUILD SUCCESSFUL; `:app:connectedDebugAndroidTest` 25/25 qua trên Pixel 5. Quét nguồn chính không thấy tài khoản đã cấp, mật khẩu hoặc JWT mẫu; README cập nhật; project được commit/push lên `main` (`9250afb`). | Phần build và repository đạt. Chưa đóng 5.3 vì phụ thuộc bằng chứng Manager live của 5.2. |
| 2026-12-10 | Kiểm tra lại login Manager: API trả 400 với body `{ "error": "Tài khoản hoặc mật khẩu không chính xác!" }`. | Xác nhận blocker là thông tin đăng nhập bị từ chối, không phải lỗi mạng hoặc điều hướng Android. Cần giảng viên cấp lại/đặt lại tài khoản để tiếp tục 5.2. |
| 2026-12-11 | Người dùng xác nhận tài khoản Manager đăng nhập được. Môi trường công cụ của phiên này lỗi `CreateProcessWithLogonW failed: 3`, nên chưa thể tự chạy lại ứng dụng/API trên Pixel 5. | Gỡ nguyên nhân chặn do credential theo thông tin người dùng; 5.2 chuyển sang Đang làm. Chưa đánh dấu live test hoàn thành cho tới khi có bằng chứng thao tác thực tế. |
| 2026-12-11 | Sprint 5.2: build sạch và 23 unit test qua; API Manager login 200, sáu GET 200, tài khoản 403; CRUD Môn học, Điểm thi, Phân công giảng dạy trên dữ liệu tạm và dọn dữ liệu thành công. Máy ảo Pixel 5 không khởi chạy được từ phiên lệnh hiện tại. | Đã có bằng chứng API thật cho ba module học vụ; 5.2 vẫn Đang làm vì chưa chạy luồng UI live. Xem docs/SPRINT5_VERIFICATION.md. |
| 2026-12-11 | Sprint 5.2: Pixel 5 đã chạy; 25/25 Android test và 23 unit test qua. Đăng nhập Manager thật, mở sáu module; thao tác UI với dữ liệu thử ở Sinh viên, Giáo viên, Lớp, Môn học, Điểm thi, Phân công giảng dạy; GET API xác nhận giá trị và dọn 13/13 bản ghi cùng hai Lớp thử. Đăng xuất về Login. | Hoàn thành 5.2 theo tiêu chí trong kế hoạch; Admin/User và một số form tạo mới/avatar chưa có bằng chứng UI live, ghi rõ trong docs/SPRINT5_VERIFICATION.md. Chuyển sang 5.3. |
| 2026-12-11 | Sprint 5.3: đối chiếu báo cáo 23 unit + 25 Android test (0 lỗi); mã app không đổi sau build sạch 5.2; quét source/lịch sử không thấy credential Manager/JWT thật, kết quả chuỗi số ở test chỉ là dữ liệu SĐT giả. Kiểm tra Gradle wrapper, Login launcher, file máy cá nhân được ignore, README và nhánh main. | Hoàn thành 5.3 và Sprint 5. Project Android Studio sẵn sàng bàn giao; Admin/User live cùng một số thao tác tạo mới/avatar UI vẫn là giới hạn đã công khai trong tài liệu 5.2. |
| 2026-12-22 | Viết lại README theo hiện trạng project và bộ SRD/SDD: hướng dẫn chạy, vai trò, bằng chứng kiểm thử, giới hạn và bàn giao; cập nhật tài liệu tiếp nối. | Chỉ thay đổi tài liệu, không chạy lại build hay API live. Cần đối chiếu môi trường thực tế trước khi nộp. |
