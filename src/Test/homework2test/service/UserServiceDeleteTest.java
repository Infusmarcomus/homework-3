package homework2test.service;

import dao.UserDAO;
import entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.UserService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceDeleteTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("deleteUser: успешно удаляет пользователя, если он существует")
    void deleteUser_shouldReturnTrue_whenUserExistsAndDeleted() {
        // Arrange
        Long userId = 1L;
        User user = new User("Артур", "artur@test.com", 25);
        user.setId(userId);

        // Мокаем поведение DAO!
        when(userDAO.getUserById(userId)).thenReturn(Optional.of(user));
        when(userDAO.deleteUser(userId)).thenReturn(true);

        // Act
        boolean result = userService.deleteUser(userId);

        // Assert
        assertTrue(result, "Метод должен вернуть true, если удаление прошло успешно");

        // Проверяем порядок взаимодействий
        verify(userDAO).getUserById(userId);
        verify(userDAO).deleteUser(userId);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("deleteUser: бросает RuntimeException, если не удалось удалить пользователя")
    void deleteUser_shouldThrow_whenDaoDeleteFails() {
        // Arrange
        Long userId = 1L;
        User user = new User("Иван", "ivan@test.com", 33);
        user.setId(userId);

        // DAO возвращает пользователя, но deleteUser = false
        when(userDAO.getUserById(userId)).thenReturn(Optional.of(user));
        when(userDAO.deleteUser(userId)).thenReturn(false);

        // Act + Assert
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.deleteUser(userId)
        );

        assertTrue(ex.getMessage().contains("Не удалось"), "Сообщение должно говорить о неудачном удалении");

        verify(userDAO).getUserById(userId);
        verify(userDAO).deleteUser(userId);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("deleteUser: бросает RuntimeException, если пользователь не найден")
    void deleteUser_shouldThrow_whenUserNotFound() {
        // Arrange
        Long userId = 999L;

        // DAO возвращает пустой Optional
        when(userDAO.getUserById(userId)).thenReturn(Optional.empty());

        // Act + Assert
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.deleteUser(userId)
        );

        assertTrue(ex.getMessage().contains("не найден"), "Сообщение должно указывать, что пользователь не найден");

        verify(userDAO).getUserById(userId);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("deleteUser: бросает IllegalArgumentException, если ID некорректный")
    void deleteUser_shouldThrow_whenIdInvalid() {
        // Arrange
        Long userId = 0L;

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.deleteUser(userId)
        );

        assertTrue(ex.getMessage().contains("ID"), "Сообщение должно содержать слово ID");
        verifyNoInteractions(userDAO);
    }
}
