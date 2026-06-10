package com.openclaw;

import com.openclaw.service.InsertConsumableXxlService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * insertConsumableXxl 表的集成自测（连接真实 SQL Server 数据库）
 */
@SpringBootTest
class InsertConsumableXxlIntegrationTest {

    @Autowired
    private InsertConsumableXxlService service;

    /** 测试1：查询表结构是否正常 */
    @Test
    void testGetTableColumns_shouldReturnColumnsSuccessfully() {
        Map<String, Object> result = service.getTableColumns();
        System.out.println("=== 表结构查询结果 ===");
        System.out.println("status: " + result.get("status"));
        System.out.println("count:  " + result.get("count"));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> columns = (List<Map<String, Object>>) result.get("columns");
        if (columns != null) {
            columns.forEach(col -> System.out.println("  字段: " + col));
        }

        assertEquals("success", result.get("status"), "表结构查询应成功，实际: " + result.get("message"));
        assertNotNull(result.get("columns"), "columns 不应为 null");
    }

    /** 测试2：新增数据后回滚，验证 insert 逻辑正确 */
    @Test
    @Transactional("sqlserverTransactionManager")
    @Rollback
    void testInsertData_shouldInsertSuccessfullyAndRollback() {
        Map<String, Object> result = service.insertData(
                "TestDocType",
                "ST001",
                "测试仓库",
                "自动化测试备注",
                "MAT001",
                5.0
        );
        System.out.println("=== 新增数据结果 ===");
        result.forEach((k, v) -> System.out.println("  " + k + ": " + v));

        assertEquals("success", result.get("status"), "插入应成功，实际: " + result.get("message"));
        assertNotNull(result.get("uniqueCodeAnzhuang"), "uniqueCodeAnzhuang 不应为 null");
        assertEquals(1, result.get("affectedRows"), "应影响 1 行");
    }

    /** 测试3：查询接口（stcode + matcode），验证返回格式正确 */
    @Test
    void testQueryByStcodeAndMatcode_shouldReturnSuccessFormat() {
        Map<String, Object> result = service.queryByStcodeAndMatcode("ST001", "MAT001");
        System.out.println("=== 查询结果 ===");
        System.out.println("status: " + result.get("status"));
        System.out.println("count:  " + result.get("count"));
        System.out.println("data:   " + result.get("data"));

        assertEquals("success", result.get("status"), "查询应成功，实际: " + result.get("message"));
        assertNotNull(result.get("count"), "count 不应为 null");
        assertNotNull(result.get("data"), "data 不应为 null");
    }

    /** 测试4：DocType=内部领用出库 → 调用 sp_create1304form_claw，测后回滚 */
    @Test
    @Transactional("sqlserverTransactionManager")
    @Rollback
    void testInsertBatch_internalOut_shouldCallSp1304AndRollback() {
        List<Map<String, Object>> items = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("DocType", "内部领用出库");
        item.put("stcode", "");
        item.put("stname", "板材仓(泗阳)");
        item.put("HDMemo", "呆滞原因");
        item.put("matcode", "BC022696");
        item.put("Digit", 91);
        items.add(item);

        Map<String, Object> result = service.insertBatch(items);
        System.out.println("=== [内部领用出库] 批量插入 + sp_create1304form_claw ===");
        result.forEach((k, v) -> System.out.println("  " + k + ": " + v));

        assertEquals("success", result.get("status"), "插入应成功，实际错误: " + result.get("message"));
        assertEquals(1, result.get("totalRows"), "应插入 1 行");
        assertNotNull(result.get("rowid"), "rowid 不应为 null");
        System.out.println("=== 通过：rowid=" + result.get("rowid") + " ，存储过程 sp_create1304form_claw 已调用，数据回滚中 ===");
    }

    /** 测试6：DocType=领料退回 → 调用 sp_create1105form_claw，测后回滚 */
    @Test
    @Transactional("sqlserverTransactionManager")
    @Rollback
    void testInsertBatch_return_shouldCallSp1105AndRollback() {
        List<Map<String, Object>> items = new ArrayList<>();
        Map<String, Object> item = new HashMap<>();
        item.put("DocType", "领料退回");
        item.put("stcode", "");
        item.put("stname", "板材仓(泗阳)");
        item.put("HDMemo", "退回测试备注");
        item.put("matcode", "BC022696");
        item.put("Digit", 10);
        items.add(item);

        Map<String, Object> result = service.insertBatch(items);
        System.out.println("=== [领料退回] 批量插入 + sp_create1105form_claw ===");
        result.forEach((k, v) -> System.out.println("  " + k + ": " + v));

        assertEquals("success", result.get("status"), "插入应成功，实际错误: " + result.get("message"));
        assertEquals(1, result.get("totalRows"), "应插入 1 行");
        assertNotNull(result.get("rowid"), "rowid 不应为 null");
        System.out.println("=== 通过：rowid=" + result.get("rowid") + " ，存储过程 sp_create1105form_claw 已调用，数据回滚中 ===");
    }

    /** 测试5：stcode 和 matcode 同时为空时应返回 error */
    @Test
    void testQueryByStcodeAndMatcode_bothEmpty_shouldReturnError() {
        Map<String, Object> result = service.queryByStcodeAndMatcode("", "");
        System.out.println("=== 空参数校验结果 ===");
        System.out.println("status:  " + result.get("status"));
        System.out.println("message: " + result.get("message"));

        assertEquals("error", result.get("status"), "空参数时应返回 error");
    }
}
