package com.pengcheng.system.collab;

import com.pengcheng.common.annotation.DataScope;
import com.pengcheng.system.calendar.mapper.CalendarEventMapper;
import com.pengcheng.system.doc.mapper.DocMapper;
import com.pengcheng.system.doc.mapper.DocSpaceMapper;
import com.pengcheng.system.doc.mapper.DocVersionMapper;
import com.pengcheng.system.meeting.mapper.MeetingNotificationMapper;
import com.pengcheng.system.smarttable.mapper.SmartTableMapper;
import com.pengcheng.system.smarttable.mapper.SmartTableRecordMapper;
import com.pengcheng.system.todo.mapper.TodoMapper;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证协作办公（system 端）相关 Mapper 都补上了 @DataScope。
 *
 * <p>对应 collab-checklist §13 P0/P1 项；批次 2 任务 F2 范围，与批次 2 任务 A2 不重复。
 */
class CollabDataScopeAnnotationTest {

    private void hasScope(Class<?> mapper, String method) throws Exception {
        Method m = null;
        for (Method candidate : mapper.getMethods()) {
            if (candidate.getName().equals(method)) {
                m = candidate;
                break;
            }
        }
        assertThat(m).as("%s.%s missing", mapper.getSimpleName(), method).isNotNull();
        DataScope ds = m.getAnnotation(DataScope.class);
        assertThat(ds).as("%s.%s @DataScope missing", mapper.getSimpleName(), method).isNotNull();
        boolean any = !ds.userAlias().isEmpty() || !ds.deptAlias().isEmpty()
                || !ds.allianceAlias().isEmpty() || !ds.projectAlias().isEmpty();
        assertThat(any).isTrue();
    }

    @Test
    void calendarEventMapper_findScopedByRange() throws Exception {
        hasScope(CalendarEventMapper.class, "findScopedByRange");
    }

    @Test
    void todoMapper_listScoped() throws Exception {
        hasScope(TodoMapper.class, "listScoped");
    }

    @Test
    void docMapper_listMine() throws Exception {
        hasScope(DocMapper.class, "listMine");
    }

    @Test
    void docSpaceMapper_listScoped() throws Exception {
        hasScope(DocSpaceMapper.class, "listScoped");
    }

    @Test
    void docVersionMapper_listOwnHistory() throws Exception {
        hasScope(DocVersionMapper.class, "listOwnHistory");
    }

    @Test
    void smartTableMapper_listScoped() throws Exception {
        hasScope(SmartTableMapper.class, "listScoped");
    }

    @Test
    void smartTableRecordMapper_listMine() throws Exception {
        hasScope(SmartTableRecordMapper.class, "listMine");
    }

    @Test
    void meetingNotificationMapper_listMine() throws Exception {
        hasScope(MeetingNotificationMapper.class, "listMine");
    }
}
