# Quy trình phát triển theo đặc tả

> Áp dụng cho các thay đổi tiếp theo của project Android QLSV. Tài liệu này mô tả quy trình làm việc, không tuyên bố các chức năng mới đã hoàn thành.

## Chuỗi truy vết

```text
Yêu cầu giảng viên / phản hồi người dùng
  → SRD: mã yêu cầu, vai trò, dữ liệu, tiêu chí chấp nhận
  → API_CONTRACT: endpoint, DTO, HTTP, quyền, ví dụ thực tế
  → SDD: màn hình, điều hướng, luồng xử lý, trạng thái lỗi
  → Java/XML + test
  → bằng chứng build, mock, API thật, UI thật
  → PROJECT_PLAN + issue + README/handoff
```

## Thực hiện một thay đổi

1. **Khảo sát:** đọc `AGENTS.md`, `README.md`, [mục lục tài liệu](README.md), `git status` và issue liên quan. Kiểm tra dữ liệu yêu cầu trong tài liệu giảng viên. Phân biệt yêu cầu đã xác nhận với giả định.
2. **Đặc tả:** thêm hoặc sửa mục có mã trong [SRD](SRD.md). Ghi actor, tiền điều kiện, thao tác, dữ liệu hợp lệ, quyền, lỗi và tiêu chí chấp nhận quan sát được. Nếu API chưa rõ, ghi câu hỏi hoặc phép kiểm tra vào [API_CONTRACT](API_CONTRACT.md).
3. **Thiết kế:** cập nhật [SDD](SDD.md) cho màn hình/luồng, DTO, điểm gọi repository, xử lý lỗi và quyền. Chỉ đưa ra quyết định có thể đối chiếu với API và mã hiện tại.
4. **Triển khai:** sửa mã Java/XML/Gradle theo thiết kế. Giữ token trong bộ nhớ theo hiện trạng; không ghi thông tin đăng nhập vào repo. Kiểm quyền ở UI để dẫn đường, đồng thời xử lý 401/403 từ server.
5. **Xác minh:** chạy test phù hợp với thay đổi. Với logic DTO/HTTP dùng unit test và MockWebServer; với điều hướng/form dùng Android test trên thiết bị; với hành vi API thật chỉ ghi đạt khi có kết quả live. Ghi rõ thiết bị, ngày, commit, bước, dữ liệu thử và kết quả. Dọn bản ghi thử theo phụ thuộc.
6. **Bàn giao:** cập nhật [PROJECT_PLAN](PROJECT_PLAN.md), issue và tài liệu chịu ảnh hưởng trong cùng lượt thay đổi. Chỉ đóng mục khi tiêu chí chấp nhận có bằng chứng. Kiểm tra `git diff` và không đưa file máy cá nhân hoặc secret vào commit.

## Mẫu đặc tả chức năng mới

```text
ID: FR-xx
Nguồn: trang/mục của đặc tả hoặc yêu cầu người dùng
Vai trò: Admin / Manager / User
Mục tiêu và tiền điều kiện:
Luồng chính:
Luồng lỗi / trạng thái rỗng:
Dữ liệu và quy tắc:
Endpoint / DTO:
Thiết kế màn hình và lớp chịu trách nhiệm:
Tiêu chí chấp nhận:
Bằng chứng: chưa chạy | mock | API thật | UI thật
```

## Quy tắc về bằng chứng

| Mức | Kết luận được phép ghi |
| --- | --- |
| Mô tả/thiết kế | Có đặc tả; chưa chứng minh mã chạy. |
| Unit hoặc Android test với mock | Hành vi ứng dụng đúng với dữ liệu giả lập đã kiểm tra. |
| Gọi API thật | Endpoint, DTO và quyền hoạt động ở thời điểm kiểm tra; chưa khẳng định UI. |
| UI thật trên Pixel 5 với API thật | Luồng thao tác cụ thể đã chạy trên thiết bị ở thời điểm kiểm tra. |

Không nâng mức bằng chứng theo suy đoán. Nếu API hoặc quyền thay đổi, mở lại yêu cầu và cập nhật cả SRD, SDD, test lẫn biên bản.

## Quyết định còn mở

- Chưa có tài khoản Admin/User thật cho kiểm thử live.
- UI tạo mới Sinh viên/Giáo viên/Lớp và chọn/upload avatar chưa có bằng chứng live ở Sprint 5.2.
- Các quyền học vụ ngoài phạm vi Manager đã xác minh cần đối chiếu server trước khi mở rộng.
