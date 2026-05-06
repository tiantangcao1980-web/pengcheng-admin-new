package com.pengcheng.system.todo.service;

import com.pengcheng.common.exception.BusinessException;
import com.pengcheng.system.todo.entity.Todo;
import com.pengcheng.system.todo.mapper.TodoMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TodoService")
class TodoServiceTest {

    @Mock
    private TodoMapper todoMapper;

    private TodoService service;

    @BeforeEach
    void setUp() {
        service = new TodoService(todoMapper);
    }

    @Test
    @DisplayName("updateTodo: 保留原 owner，忽略请求体 userId 篡改")
    void updateTodoPreservesExistingOwner() {
        Todo existing = todo(10L, 7L);
        when(todoMapper.selectById(10L)).thenReturn(existing);

        Todo request = todo(10L, 999L);
        request.setStatus(1);
        request.setTitle("开始跟进客户");

        service.updateTodo(request, 7L);

        ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
        verify(todoMapper).updateById(captor.capture());
        assertThat(captor.getValue().getId()).isEqualTo(10L);
        assertThat(captor.getValue().getUserId()).isEqualTo(7L);
        assertThat(captor.getValue().getStatus()).isEqualTo(1);
    }

    @Test
    @DisplayName("updateTodo: 非 owner 不可更新")
    void updateTodoRejectsForeignTodo() {
        when(todoMapper.selectById(10L)).thenReturn(todo(10L, 8L));

        assertThatThrownBy(() -> service.updateTodo(todo(10L, 7L), 7L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);

        verify(todoMapper, never()).updateById(org.mockito.ArgumentMatchers.any(Todo.class));
    }

    @Test
    @DisplayName("completeTodo: 非 owner 不可完成")
    void completeTodoRejectsForeignTodo() {
        when(todoMapper.selectById(10L)).thenReturn(todo(10L, 8L));

        assertThatThrownBy(() -> service.completeTodo(10L, 7L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);

        verify(todoMapper, never()).updateById(org.mockito.ArgumentMatchers.any(Todo.class));
    }

    @Test
    @DisplayName("completeTodo: owner 完成时写入完成状态和完成时间")
    void completeTodoUpdatesOwnedTodo() {
        when(todoMapper.selectById(10L)).thenReturn(todo(10L, 7L));

        service.completeTodo(10L, 7L);

        ArgumentCaptor<Todo> captor = ArgumentCaptor.forClass(Todo.class);
        verify(todoMapper).updateById(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(2);
        assertThat(captor.getValue().getCompletedAt()).isNotNull();
    }

    @Test
    @DisplayName("cancelTodo: 缺失待办返回 400")
    void cancelTodoRejectsMissingTodo() {
        when(todoMapper.selectById(10L)).thenReturn(null);

        assertThatThrownBy(() -> service.cancelTodo(10L, 7L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(400);

        verify(todoMapper, never()).updateById(org.mockito.ArgumentMatchers.any(Todo.class));
    }

    @Test
    @DisplayName("deleteTodo: 非 owner 不可删除")
    void deleteTodoRejectsForeignTodo() {
        when(todoMapper.selectById(10L)).thenReturn(todo(10L, 8L));

        assertThatThrownBy(() -> service.deleteTodo(10L, 7L))
                .isInstanceOf(BusinessException.class)
                .extracting("code")
                .isEqualTo(403);

        verify(todoMapper, never()).deleteById(10L);
    }

    @Test
    @DisplayName("deleteTodo: owner 可删除")
    void deleteTodoDeletesOwnedTodo() {
        when(todoMapper.selectById(10L)).thenReturn(todo(10L, 7L));

        service.deleteTodo(10L, 7L);

        verify(todoMapper).deleteById(10L);
    }

    private static Todo todo(Long id, Long userId) {
        Todo todo = new Todo();
        todo.setId(id);
        todo.setUserId(userId);
        todo.setTitle("跟进客户");
        todo.setStatus(0);
        return todo;
    }
}
