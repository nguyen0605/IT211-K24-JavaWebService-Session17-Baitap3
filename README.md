# BT3 - Phân quyền nâng cao cho hệ thống quản lý dự án

## Phân tích lựa chọn annotation

Với yêu cầu "chỉ người tạo task hoặc PO mới được xóa task", nên ưu tiên `@PreAuthorize`.

- `@Secured`: chỉ kiểm tra vai trò tĩnh, ví dụ `ROLE_PO`, `ROLE_SM`.
- `@PreAuthorize`: hỗ trợ SpEL, đọc tham số đầu vào như `taskId`, truy cập `authentication.name`, và gọi bean service để kiểm tra dữ liệu thực tế.

Do đó:

- Tạo project: `@PreAuthorize("hasRole('PO')")`
- Quản lý sprint: `@PreAuthorize("hasRole('SM')")`
- Cập nhật trạng thái task: `@PreAuthorize("(hasRole('DEV') or hasRole('QA')) and @taskAuthorizationService.isTaskOwner(#taskId, authentication.name)")`
- Xóa task: `@PreAuthorize("@taskAuthorizationService.isTaskCreator(#taskId, authentication.name) or hasRole('PO')")`
