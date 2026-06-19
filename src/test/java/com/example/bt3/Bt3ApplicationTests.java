package com.example.bt3;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.bt3.service.TaskAuthorizationService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class Bt3ApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskAuthorizationService taskAuthorizationService;

    @Test
    void shouldAllowOnlyPoToCreateProject() throws Exception {
        mockMvc.perform(post("/api/projects").with(httpBasic("po.lead", "123456")))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/projects").with(httpBasic("dev.alice", "123456")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowOnlyTaskOwnerToUpdateStatus() throws Exception {
        mockMvc.perform(put("/api/tasks/" + TaskAuthorizationService.DEV_TASK_ID + "/status")
                        .with(httpBasic("dev.alice", "123456")))
                .andExpect(status().isOk());

        mockMvc.perform(put("/api/tasks/" + TaskAuthorizationService.DEV_TASK_ID + "/status")
                        .with(httpBasic("qa.bob", "123456")))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAllowCreatorOrPoToDeleteTask() throws Exception {
        mockMvc.perform(delete("/api/tasks/" + TaskAuthorizationService.QA_TASK_ID)
                        .with(httpBasic("sm.lead", "123456")))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/tasks/" + TaskAuthorizationService.QA_TASK_ID)
                        .with(httpBasic("po.lead", "123456")))
                .andExpect(status().isOk());
    }

    @Test
    void shouldContainPreAuthorizeAnalysis() {
        org.assertj.core.api.Assertions.assertThat(taskAuthorizationService.analysis())
                .contains("@PreAuthorize")
                .contains("@Secured");
    }
}
