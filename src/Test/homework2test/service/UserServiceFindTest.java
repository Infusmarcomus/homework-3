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
class UserServiceFindTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private UserService userService;

    /** registerUser
     * МЕТОД ПОИСКА ПОЛЬЗОВАТЕЛЯ!
     * */
    @Test
    @DisplayName("findUserById: возвращает пользователя, если ID валиден и пользователь найден")
    void findUserById_shouldReturnUser_whenExists() {
        // Arrange
        Long id = 42L;
        User fromDao = new User("Артур", "artur@test.com", 25);

        when(userDAO.getUserById(id)).thenReturn(Optional.of(fromDao));

        // Act
        User result = userService.findUserById(id);

        // Assert
        assertNotNull(result, "Ожидаем, что метод вернёт пользователя");
        assertSame(fromDao, result, "Сервис должен вернуть объект из DAO без изменений");

        verify(userDAO).getUserById(id);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("findUserById: бросает IllegalArgumentException, если ID == null")
    void findUserById_shouldThrow_whenIdIsNull() {
        // Arrange
        Long id = null;

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.findUserById(id)
        );
        assertTrue(ex.getMessage().contains("ID"), "Сообщение должно содержать 'ID'");

        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("findUserById: бросает IllegalArgumentException, если ID <= 0")
    void findUserById_shouldThrow_whenIdIsNonPositive() {
        // Arrange
        Long id = 0L;

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.findUserById(id)
        );
        assertTrue(ex.getMessage().contains("ID"), "Сообщение должно содержать 'ID'");

        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("findUserById: бросает RuntimeException, если пользователь не найден")
    void findUserById_shouldThrow_whenUserNotFound() {
        // Arrange
        Long id = 777L;
        when(userDAO.getUserById(id)).thenReturn(Optional.empty());

        // Act + Assert
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.findUserById(id)
        );
        assertTrue(ex.getMessage().contains("не найден"), "Сообщение должно содержать 'не найден'");

        verify(userDAO).getUserById(id);
        verifyNoMoreInteractions(userDAO);
    }
}
