# Kiểm thử SubSprint 5.2

> Trạng thái 2026-12-11: **Đang làm**. Người dùng xác nhận tài khoản Manager đăng nhập được. Chưa có bằng chứng chạy lại ứng dụng và API thật trên Pixel 5 trong phiên này vì môi trường công cụ Windows lỗi `CreateProcessWithLogonW failed: 3`. Không ghi tài khoản, mật khẩu hoặc token vào file này.

## Bằng chứng đã có trước phiên này

- Ngày 2026-12-10: `clean :app:assembleDebug :app:testDebugUnitTest` thành công, 23 unit test.
- Ngày 2026-12-10: `:app:connectedDebugAndroidTest` thành công, 25 Android test trên Pixel 5.
- MockWebServer kiểm tra DTO, route, body, Bearer, 400/401/403/404; Android test kiểm tra menu theo ba role và form học vụ. Đây là bằng chứng mock, chưa thay cho kiểm thử API thật.
- Admin và User chưa có tài khoản thật; không ghi nhận hai role này là đã kiểm thử live.

## Luồng cần xác minh trên Pixel 5 với Manager

| Bước | Thao tác và kết quả cần thấy | Kết quả |
| --- | --- | --- |
| 1 | Chạy app, đăng nhập bằng tài khoản Manager được cấp; mở hub sáu chức năng, không thấy quản lý tài khoản. | Chưa chạy |
| 2 | Mở từng danh sách Sinh viên, Giáo viên, Lớp, Môn học, Điểm thi, Phân công giảng dạy; dữ liệu tải từ API, không lỗi giải mã hoặc văng app. | Chưa chạy |
| 3 | Tìm một Sinh viên bằng mã/tên, mở hồ sơ, sửa SĐT/email trên bản ghi thử; tải lại và thấy giá trị mới. | Chưa chạy |
| 4 | Với dữ liệu thử riêng, tạo/xem/sửa/xóa Giáo viên và Sinh viên; kiểm tra upload avatar, ảnh hiển thị sau tải lại. | Chưa chạy |
| 5 | Tạo Lớp thử và phân công GVCN bằng Giáo viên thử; tải lại thấy mã GVCN, sau đó dọn Lớp. | Chưa chạy |
| 6 | Tạo/xem/sửa/xóa Môn học thử. Tạo/xem/sửa/xóa Điểm thi theo cặp Sinh viên–Môn học thử; kiểm tra điểm lần 2 để trống nếu API cho phép. | Chưa chạy |
| 7 | Tạo/xem/sửa/xóa Phân công giảng dạy với Giáo viên, Môn học và Lớp thử; màn hình dùng id do server cấp khi sửa/xóa. | Chưa chạy |
| 8 | Dọn bản ghi thử theo thứ tự phụ thuộc: Phân công giảng dạy, Điểm thi, Sinh viên, Lớp, Môn học, Giáo viên. Tải lại danh sách để xác nhận đã xóa. | Chưa chạy |
| 9 | Đăng xuất và xác nhận trở về màn đăng nhập. | Chưa chạy |

Chỉ thao tác trên bản ghi thử do nhóm tạo và nhận diện rõ. Nếu API từ chối một bước, ghi HTTP, thông báo trên màn hình, endpoint và dữ liệu thử liên quan; không suy đoán là đã thành công. Không đăng token hoặc dữ liệu cá nhân vào issue/screenshot.

## Điều kiện đóng 5.2

1. Ghi ngày, thiết bị, phiên bản/commit, kết quả thực tế của từng bước cần thiết ở bảng trên.
2. Ghi lỗi còn tồn tại hoặc sửa mã rồi chạy lại kiểm thử liên quan.
3. Nêu rõ Admin/User vẫn chỉ có bằng chứng mock nếu chưa được cấp tài khoản thật.
4. Cập nhật `docs/PROJECT_PLAN.md` và issue #19 cùng bằng chứng; chỉ sau đó mới đánh dấu Hoàn thành.
