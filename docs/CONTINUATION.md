# Tiếp tục dự án QLSV

> Ghi ngày 22/12/2026. Tất cả trạng thái dưới đây cần được xác minh lại trước khi hành động vì Git, issue, API và thiết bị có thể đã thay đổi.

## Điểm xuất phát

- Repo: `D:/Workspace/project/AndroidApp/qlsv`, remote `nguyenhai2510/assigment-android`. Kiểm tra `git status -sb`, commit, remote, issue trước khi sửa.
- Mốc người dùng nêu: nộp project Android Studio trước 23/12/2026. Không có yêu cầu nộp báo cáo Word ở phạm vi này.
- Đọc [mục lục](README.md), [SRD](SRD.md), [SDD](SDD.md), [quy trình đặc tả](SPEC_DRIVEN_WORKFLOW.md), [kế hoạch](PROJECT_PLAN.md), [hợp đồng API](API_CONTRACT.md) và [bằng chứng 5.2](SPRINT5_VERIFICATION.md).
- Sprint 1–5 được ghi hoàn thành theo tiêu chí ở kế hoạch; lần cuối trước bộ tài liệu này, build sạch có 23 unit test và 25 Android test trên Pixel 5; Manager được kiểm thử live. Cần chạy lại nếu mã, API hoặc môi trường thay đổi.
- Admin/User chưa có credential để kiểm thử live. Không dùng Manager để suy ra quyền hai role đó.
- Có thay đổi IDE cục bộ của người dùng trong `.idea/misc.xml` và `.idea/markdown.xml` vào lúc bắt đầu phiên tài liệu; giữ nguyên nếu chúng vẫn tồn tại.

## Việc đã làm trong phiên tài liệu

Bổ sung tài liệu để người mới hoặc AI mới tiếp tục theo đặc tả: SRD, SDD, quy trình, mục lục và handoff. README gốc đã được viết lại thành hướng dẫn mở/chạy project, chức năng theo vai trò, mức xác minh và bản đồ tài liệu. Không thay đổi mã ứng dụng. Xác nhận Git và API trước khi tiếp tục.

## Bước tiếp theo

1. Kiểm tra trạng thái Git và đọc các tài liệu theo thứ tự trên.
2. Nếu chỉ cần nộp, sync/build/chạy trên máy nhận theo README; tránh thử xóa dữ liệu thật.
3. Nếu có thay đổi yêu cầu, mở một mục SRD trước, cập nhật thiết kế và mã theo [quy trình](SPEC_DRIVEN_WORKFLOW.md).
4. Ghi rõ giới hạn kiểm thử Admin/User và các form chưa chạy live khi bàn giao.

## Kỹ năng gợi ý

- `mattpocock-skills:writing-for-agents` khi sửa AGENTS.md hoặc tài liệu điều hướng cho AI.
- `mattpocock-skills:codebase-design` cho quyết định cấu trúc mã.
- `mattpocock-skills:diagnosing-bugs` khi build, API hoặc UI lỗi.
- `ui-ux-pro-max` khi sửa màn hình Android.
- `mattpocock-skills:handoff` khi chuyển phiên mới.
