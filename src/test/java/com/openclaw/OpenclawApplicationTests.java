package com.openclaw;

import com.openclaw.controller.SkillController;
import com.openclaw.service.SkillService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SkillController.class)
@AutoConfigureMockMvc
class OpenclawApplicationTests {

    @Autowired(required = false)
    private MockMvc mockMvc;

    @MockBean
    private SkillService skillService;

    @Test
    void healthCheckReturnsUp() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.service").value("openclaw_skill_All"));
    }

    @Test
    void testAllEndpointReturnsThreeDatabases() throws Exception {
        Map<String, Object> mockResult = new LinkedHashMap<>();
        mockResult.put("mysql",     mockDbResult("success", 0));
        mockResult.put("oracle",    mockDbResult("success", 0));
        mockResult.put("sqlserver", mockDbResult("success", 0));
        when(skillService.getAllData()).thenReturn(mockResult);

        mockMvc.perform(get("/api/test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mysql").exists())
                .andExpect(jsonPath("$.oracle").exists())
                .andExpect(jsonPath("$.sqlserver").exists());
    }

    @Test
    void testMysqlEndpointReturnsSuccessStatus() throws Exception {
        when(skillService.getMySQLData()).thenReturn(mockDbResult("success", 3));

        mockMvc.perform(get("/api/test/mysql"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.count").value(3));
    }

    @Test
    void testOracleEndpointReturnsErrorWhenConnectionFails() throws Exception {
        Map<String, Object> errorResult = new LinkedHashMap<>();
        errorResult.put("status", "error");
        errorResult.put("message", "Connection refused");
        when(skillService.getOracleData()).thenReturn(errorResult);

        mockMvc.perform(get("/api/test/oracle"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testSqlserverEndpointReturnsSuccessStatus() throws Exception {
        when(skillService.getSqlServerData()).thenReturn(mockDbResult("success", 2));

        mockMvc.perform(get("/api/test/sqlserver"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void testCodeMatnameReturnsSuccessStatus() throws Exception {
        Map<Object, Object> mockResult = new LinkedHashMap<>();
        mockResult.put("status", "success");
        mockResult.put("count", 0);
        mockResult.put("data", new ArrayList<>());
        when(skillService.queryWuLiaoInfo(any(), any())).thenReturn(mockResult);

        mockMvc.perform(get("/api/querywuliaoinfo?matcode=BC011292&matname=18mm山灰中纤板P2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    private Map<String, Object> mockDbResult(String status, int count) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", status);
        result.put("count", count);
        result.put("data", new ArrayList<>());
        return result;
    }
}
