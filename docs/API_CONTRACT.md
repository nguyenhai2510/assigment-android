# Hợp đồng API QLSV — đối chiếu bước đầu

> Kiểm tra ngày 2026-12-09. Nguồn: `D:/Download/Tài liệu đặc tả kỹ thuật QLSV_V3.docx` và [Swagger JSON](https://nguyenminhquang-001-site1.gtempurl.com/swagger/v1/swagger.json). Tài liệu này ghi phần **đã xác minh** và **chưa xác minh** để tránh suy diễn khi viết Android.

## Kết quả đã xác minh

- Swagger JSON trả HTTP 200, tên `QLSV API`, có 20 path và 36 operation. Base URL hiện dùng: `https://nguyenminhquang-001-site1.gtempurl.com/`.
- Swagger khai báo header `Authorization` theo scheme `Bearer`; đặc tả yêu cầu giá trị `Bearer <token>` trên API cần đăng nhập. Token có hiệu lực 2 giờ theo đặc tả; chưa đo thực tế.
- `GET /api/SinhVien` không có token trả **401 Unauthorized** khi kiểm tra ngày 2026-12-09.
- Swagger chỉ liệt kê response **200** cho từng operation và **không khai báo schema response**. Đặc tả có ví dụ lỗi 400 `{error}` và upload ảnh `{anhURI}`; các response này chưa được thử live.
- Login bằng tài khoản Manager thật trả HTTP 200 và object `{message, token}`. JWT có claim role tên `http://schemas.microsoft.com/ws/2008/06/identity/claims/role` với giá trị `manager`; có các claim `FullName`, `Avatar`, `exp`, `iss`, `aud`. Không ghi token hoặc thông tin cá nhân vào tài liệu hay log.
- GET bằng token Manager trả 200 cho cả sáu module; `GET /api/TaiKhoan/danh-sach` trả **403**, phù hợp ma trận quyền.
- Với bản ghi Sinh viên thử riêng ngày 2026-12-09: `POST /api/SinhVien` trả 201, `PUT /api/SinhVien/{maSV}` từ app cập nhật liên hệ thành công, GET chi tiết trả giá trị mới, `DELETE` dọn bản ghi thử trả 200. Không có xác minh live cho role Admin hoặc User.

### Response GET thực tế với Manager

Số lượng chỉ là ảnh chụp dữ liệu lúc kiểm tra, **không phải điều kiện cố định** của app. Tất cả sáu response là mảng JSON.

| GET | HTTP | Số bản ghi lúc kiểm tra | Trường của một phần tử |
| --- | --- | ---: | --- |
| `/api/GiaoVien` | 200 | 12 | `maGV`, `hoTen`, `hocHam`, `hocVi`, `email`, `dienThoai`, `anhURI`, `ngayTao` |
| `/api/Lop` | 200 | 8 | `maLop`, `namNhapHoc`, `maGV`, `ngayTao` |
| `/api/SinhVien` | 200 | 62 | `maSV`, `hoTen`, `ngaySinh`, `lop`, `dienThoai`, `email`, `anhURI`, `ngayTao` |
| `/api/MonHoc` | 200 | 11 | `maMH`, `tenMon`, `soTinchi`, `ngayTao` |
| `/api/DiemThi` | 200 | 19 | `maSV`, `maMH`, `diemLan1`, `diemLan2`, `ngayCapNhat` |
| `/api/PhanCongGD` | 200 | 5 | `id`, `maGV`, `maMH`, `lop`, `ngayPhanCong` |

Lưu ý mapping: lớp trả `maLop` dù body tạo lớp dùng `lop`; phân công giảng dạy trả `id` dù DTO request không có; các DTO response có trường ngày tạo/cập nhật mà Swagger chưa mô tả.

## Endpoint và quyền theo đặc tả

| Nhóm | Endpoint | Quyền được đặc tả | Ghi chú |
| --- | --- | --- | --- |
| Tài khoản | `POST /api/TaiKhoan/login` | Công khai | Body `LoginDto`; ví dụ response `{message, token}`. |
| Tài khoản | `POST /api/TaiKhoan/doi-mat-khau` | Đã đăng nhập | Body `ChangePasswordDto`. |
| Tài khoản | `GET /api/TaiKhoan/danh-sach`, `POST /api/TaiKhoan/cap-tai-khoan`, `DELETE /api/TaiKhoan/{maGV}/thu-hoi` | Admin | Manager không cấp tài khoản User. |
| Giáo viên | `GET`, `POST /api/GiaoVien`; `GET`, `PUT`, `DELETE /api/GiaoVien/{maGV}`; `POST /api/GiaoVien/{maGV}/upload-avatar` | Admin, Manager | Upload `multipart/form-data`, key `file`, JPEG/PNG. |
| Lớp | `GET`, `POST /api/Lop`; `DELETE /api/Lop/{lop}`; `PUT /api/Lop/{lop}/phan-cong-gvcn` | Admin, Manager | Tạo lớp dùng `lop`, `namNhapHoc`; phân công GVCN dùng `maGV`. Không có endpoint sửa thông tin lớp tổng quát. |
| Sinh viên | `GET /api/SinhVien`, `GET /api/SinhVien/{maSV}`; `PUT /api/SinhVien/{maSV}`; `POST /api/SinhVien/{maSV}/upload-avatar` | Admin, Manager, User | Server tự lọc theo lớp GVCN đối với User; User chỉ sửa và đổi ảnh sinh viên thuộc lớp mình. |
| Sinh viên | `POST /api/SinhVien`, `DELETE /api/SinhVien/{maSV}` | Admin, Manager | User không được thêm/xóa. |
| Môn học | `GET`, `POST /api/MonHoc`; `GET`, `PUT`, `DELETE /api/MonHoc/{maMH}` | **Chưa nêu trong đặc tả** | Swagger có endpoint; cần xác minh 403 theo role. |
| Điểm thi | `GET`, `POST /api/DiemThi`; `GET`, `PUT`, `DELETE /api/DiemThi/{maSV}/{maMH}` | **Chưa nêu trong đặc tả** | Khóa định danh trên route là cặp `maSV`–`maMH`. |
| Phân công giảng dạy | `GET`, `POST /api/PhanCongGD`; `GET`, `PUT`, `DELETE /api/PhanCongGD/{id}` | **Chưa nêu trong đặc tả** | Sửa/xóa dùng `id` do server cấp; DTO tạo/sửa không có `id`. |

## DTO request từ Swagger

| DTO | Trường |
| --- | --- |
| `LoginDto` | `userName: string`, `passWord: string` |
| `ChangePasswordDto` | `oldPassword: string`, `newPassword: string`, `confirmPassword: string` |
| `TaiKhoanCreateDto` | `maGV: string`, `userName: string`, `passWord: string`, `vaiTro: string` |
| `GiaoVienDto` | `maGV: string`, `hoTen: string`, `hocHam: string`, `hocVi: string`, `email: string`, `dienThoai: string` |
| `LopCreateDto` | `lop: string`, `namNhapHoc: integer` |
| `PhanCongGvcnDto` | `maGV: string` |
| `SinhVienDto` | `maSV: string`, `hoTen: string`, `ngaySinh: string`, `lop: string`, `dienThoai: string`, `email: string`, `anhURI: string` |
| `MonHocDto` | `maMH: string`, `tenMon: string`, `soTinchi: integer` |
| `DiemThiDto` | `maSV: string`, `maMH: string`, `diemLan1: number`, `diemLan2: number` |
| `PhanCongGiangDayDto` | `maGV: string`, `maMH: string`, `lop: string` |

`SinhVienDto.anhURI` có trong Swagger schema nhưng body POST mẫu ở đặc tả không truyền ảnh; upload dùng endpoint riêng. Các trường nullable và required chưa nên suy từ type Swagger: cần xem metadata `required` và response thực tế trước khi ràng buộc form.

Kiểm tra lại Swagger ngày 2026-12-10: `DiemThiDto.diemLan1` và `diemLan2` có `nullable: true`; route chi tiết/sửa/xóa dùng hai tham số bắt buộc `maSV` và `maMH`. Swagger không công bố thang điểm hoặc giới hạn giá trị, nên Android kiểm tra số hữu hạn và để server xử lý quy tắc nghiệp vụ.

## Quy tắc xử lý ở Android

- Header Bearer chỉ gắn sau login; không đưa tài khoản, mật khẩu hay JWT vào source hoặc log.
- 401: xóa phiên trong bộ nhớ và về Login. 403: thông báo không đủ quyền. 400: đọc `error` nếu có. 404: thông báo dữ liệu không còn tồn tại. 200/201: đọc `message` nếu có.
- Đường dẫn ảnh `anhURI` là tương đối theo đặc tả; ghép với origin API khi hiển thị. Không ghép hai lần nếu server trả URL tuyệt đối.
- Menu theo ma trận quyền đã nêu; server vẫn là nguồn quyết định cuối cùng. Không cho User thêm/xóa sinh viên hoặc truy cập quản lý tài khoản bằng UI.

## Chưa xác minh và việc tiếp theo

1. GET chi tiết Sinh viên trả object với cùng field như danh sách; `ngaySinh` thực tế là chuỗi timestamp ISO dài 19 ký tự (kiểm tra 2026-12-09), trong khi đặc tả ghi request `YYYY-MM-DD`. Khi sửa liên hệ, giữ nguyên chuỗi GET để server xử lý; form tạo mới sẽ theo đặc tả.
2. Response chi tiết các module ngoài Sinh viên, upload ảnh và body lỗi 400/404 chưa thử. Không suy cấu trúc từ Swagger vì thiếu response schema.
3. Quyền Admin/User và quyền ba module học vụ với hai role đó chưa thể xác minh live vì chưa có tài khoản. Manager GET cả ba module học vụ đều trả 200.
4. Bước 1.3 dùng các field đã đo để viết DTO/repository và xử lý HTTP; kiểm tra response mutation trong sprint tương ứng với dữ liệu thử có thể dọn lại.
