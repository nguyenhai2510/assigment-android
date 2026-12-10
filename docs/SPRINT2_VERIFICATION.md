# Xác minh Sprint 2 — đăng nhập, Manager, Sinh viên

Kiểm tra ngày 2026-12-09 trên Android Emulator **Pixel_5 (Android 12)**. Bản app nộp dùng tài khoản thật; token chỉ nằm trong bộ nhớ tiến trình. Test Android dùng claim giả trong mã test để kiểm tra nhánh Admin/User khi chưa có tài khoản tương ứng, không thêm bộ chuyển role vào app.

## Build và test

- `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:connectedDebugAndroidTest --console=plain --no-daemon`: **BUILD SUCCESSFUL**.
- Unit test: **6/6**, 0 failure, 0 error; gồm mapping API, JWT role, Bearer/401, body đổi mật khẩu.
- Android test trên Pixel 5: **5/5**, 0 failure, 0 error. Bốn test Sprint 2 kiểm tra hub Manager, hub Admin, menu User và 401 quay về Login.

## Luồng với API thật trên Pixel 5

| Kiểm tra | Kết quả |
| --- | --- |
| Đăng nhập Manager | Mở hub sau login; claim role `manager` do JWT server trả về. Không suy role từ username. |
| Hub phương án A | Sáu ô ngang hàng theo lưới hai cột; ảnh màn hình được kiểm tra trực tiếp trên Pixel 5. |
| Điều hướng module | Giáo viên mở danh sách thật. Các module khác dùng cùng lớp GET và màn danh sách đọc; CRUD thuộc Sprint 3–4. |
| Tải, lỗi, thử lại | Khi tắt mạng trên máy ảo, màn module hiện thông báo lỗi và nút “Thử lại”; bật mạng và bấm lại thì danh sách tải thành công. |
| Tìm Sinh viên | Danh sách thật tải được; tìm theo mã cho đúng một bản ghi thử. Tìm tên không dấu `Nguyen` trả về 18 kết quả lúc kiểm tra. Từ khóa không có kết quả hiện trạng thái rỗng. |
| Hồ sơ và sửa liên hệ | Tạo một bản ghi thử riêng qua API (HTTP 201), tìm trong app, xem hồ sơ, sửa điện thoại/email bằng app; GET chi tiết sau PUT và UI khi quay lại đều hiển thị giá trị mới. |
| Dọn dữ liệu thử | DELETE bản ghi thử trả HTTP 200; GET lại cả hai ID thử của các lượt kiểm tra trả 404. Không sửa hồ sơ sinh viên thật. |
| Đổi mật khẩu | Màn mở và báo lỗi khi bỏ trống mật khẩu hiện tại; MockWebServer xác nhận endpoint, Bearer và ba field request. Không thay mật khẩu thật của Manager. |
| Đăng xuất | Quay về Login và xóa phiên trong bộ nhớ. |

## Giới hạn đã biết

- Không có tài khoản Admin/User thật để kiểm thử server live; nhánh giao diện đã được kiểm tra bằng Android test. Quyền server của hai role này sẽ tiếp tục được xác minh khi có tài khoản hợp lệ.
- Quản lý Tài khoản, CRUD đầy đủ của sáu module và upload ảnh thuộc Sprint 3–5. Màn module ngoài Sinh viên hiện hiển thị danh sách đọc.
- `MainActivity` thử nghiệm cũ còn trong source để tham chiếu nhưng không còn là launcher hoặc màn điều hướng của app.
