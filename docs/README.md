# Bộ tài liệu dự án QLSV

> Trạng thái tài liệu: 22/12/2026. Trước khi tiếp tục, kiểm tra lại Git, API và thiết bị vì các trạng thái có thể đã thay đổi.

## Bắt đầu từ đâu

1. [README dự án](../README.md): mở, chạy và phạm vi ứng dụng.
2. [SRD](SRD.md): yêu cầu, vai trò, tiêu chí nghiệm thu và giới hạn bằng chứng.
3. [SDD](SDD.md): thiết kế hiện thực, luồng dữ liệu và cấu trúc mã.
4. [Quy trình phát triển theo đặc tả](SPEC_DRIVEN_WORKFLOW.md): cách thay đổi một chức năng mà vẫn đồng bộ yêu cầu, thiết kế, mã và kiểm thử.
5. [Kế hoạch và tiến độ](PROJECT_PLAN.md): sprint, issue, lịch sử và trạng thái gần nhất.
6. [Hợp đồng API](API_CONTRACT.md): endpoint, DTO, quyền và các điểm API chưa được xác minh.
7. [Bằng chứng kiểm thử Sprint 5](SPRINT5_VERIFICATION.md): kết quả thật trên Manager/Pixel 5 và giới hạn Admin/User.
8. [Tiếp tục dự án](CONTINUATION.md): điểm xuất phát và bước tiếp theo cho người/AI ở phiên sau.

## Nguồn sự thật khi có khác biệt

- Yêu cầu nghiệp vụ và quyền: tài liệu đặc tả giảng viên tại `D:/Download/Tài liệu đặc tả kỹ thuật QLSV_V3.docx` (không nằm trong repo). SRD ghi lại phần đã đối chiếu.
- Hợp đồng HTTP hiện tại: Swagger của giảng viên và [API_CONTRACT.md](API_CONTRACT.md); nếu server thay đổi, kiểm tra lại trước khi sửa mã.
- Hành vi ứng dụng đã triển khai: `app/src/main/` và các test tương ứng. SDD diễn giải mã, không thay thế mã.
- Bằng chứng đạt: log/test và [SPRINT5_VERIFICATION.md](SPRINT5_VERIFICATION.md). Không suy diễn thao tác live từ test mock.
- Trạng thái công việc: [PROJECT_PLAN.md](PROJECT_PLAN.md) và GitHub Issues; đối chiếu `git status`, nhánh và issue trước khi làm.

## Quy ước

Mỗi thay đổi chức năng phải chỉ rõ mã yêu cầu SRD, phần thiết kế SDD, endpoint/API liên quan, phép kiểm thử và bằng chứng. Không đưa tài khoản, mật khẩu, JWT hay dữ liệu cá nhân thật vào tài liệu hoặc issue. Tài liệu và bản mẫu trong `prototype/` không phải bằng chứng ứng dụng đã chạy.
