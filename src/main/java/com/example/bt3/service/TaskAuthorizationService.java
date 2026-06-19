package com.example.bt3.service;

import com.example.bt3.model.TaskRecord;
import jakarta.annotation.PostConstruct;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service("taskAuthorizationService")
public class TaskAuthorizationService {

    private final Map<UUID, TaskRecord> tasks = new ConcurrentHashMap<>();

    public static final UUID DEV_TASK_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UUID QA_TASK_ID = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @PostConstruct
    void init() {
        tasks.put(DEV_TASK_ID, new TaskRecord(DEV_TASK_ID, "dev.alice", "dev.alice"));
        tasks.put(QA_TASK_ID, new TaskRecord(QA_TASK_ID, "qa.bob", "sm.lead"));
    }

    public boolean isTaskOwner(UUID taskId, String username) {
        TaskRecord task = tasks.get(taskId);
        return task != null && task.ownerUsername().equals(username);
    }

    public String getTaskCreator(UUID taskId) {
        TaskRecord task = tasks.get(taskId);
        return task == null ? null : task.creatorUsername();
    }

    public boolean isTaskCreator(UUID taskId, String username) {
        String creator = getTaskCreator(taskId);
        return creator != null && creator.equals(username);
    }

    public String analysis() {
        return """
                Trong yêu cầu xóa task theo người tạo, nên ưu tiên @PreAuthorize thay vì @Secured.
                @Secured chỉ phù hợp cho kiểm tra vai trò tĩnh như ROLE_PO hoặc ROLE_SM.
                @PreAuthorize mạnh hơn vì hỗ trợ SpEL, đọc tham số đầu vào như taskId và gọi service để kiểm tra dữ liệu thực tế.
                Vì điều kiện xóa task phụ thuộc vào người tạo task, đây là kiểm tra động ở cấp dữ liệu, nên @PreAuthorize là lựa chọn đúng.
                """;
    }
}
