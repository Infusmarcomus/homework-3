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
class UserServiceUpdateTest {

    @Mock
    private UserDAO userDAO;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("updateUserEmail: успешно обновляет email, если новый email валиден и свободен")
    void updateUserEmail_shouldUpdate_whenValidAndUnique() {
        // Arrange!
        Long userId = 1L;
        String oldEmail = "old@mail.com";
        String newEmail = "new@mail.com";

        User user = new User("Артур", oldEmail, 25);
        user.setId(userId);

        // Сценарий: пользователь найден, новый email не занят
        when(userDAO.getUserById(userId)).thenReturn(Optional.of(user));
        when(userDAO.getUserByEmail(newEmail)).thenReturn(Optional.empty());
        when(userDAO.updateUser(any(User.class))).thenReturn(true);

        // Act
        userService.updateUserEmail(userId, newEmail);

        // Assert
        assertEquals(newEmail, user.getEmail(), "Email должен быть обновлён");
        verify(userDAO).getUserById(userId);
        verify(userDAO).getUserByEmail(newEmail);
        verify(userDAO).updateUser(user);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("updateUserEmail: бросает IllegalArgumentException, если email пустой")
    void updateUserEmail_shouldThrow_whenEmailEmpty() {
        // Arrange
        Long userId = 1L;
        String newEmail = " ";

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUserEmail(userId, newEmail)
        );

        assertTrue(ex.getMessage().contains("пуст"), "Ожидаем сообщение о пустом email");
        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("updateUserEmail: бросает IllegalArgumentException, если email некорректного формата")
    void updateUserEmail_shouldThrow_whenEmailInvalid() {
        // Arrange
        Long userId = 1L;
        String newEmail = "invalid"; // нет '@'

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUserEmail(userId, newEmail)
        );

        assertTrue(ex.getMessage().contains("Некорректный"), "Ожидаем сообщение о некорректном формате");
        verifyNoInteractions(userDAO);
    }

    @Test
    @DisplayName("updateUserEmail: бросает IllegalArgumentException, если новый email занят другим пользователем")
    void updateUserEmail_shouldThrow_whenEmailAlreadyTaken() {
        // Arrange
        Long userId = 1L;
        String oldEmail = "old@mail.com";
        String newEmail = "used@mail.com";

        User currentUser = new User("Артур", oldEmail, 25);
        currentUser.setId(userId);

        User anotherUser = new User("Иван", newEmail, 30);
        anotherUser.setId(2L);

        when(userDAO.getUserById(userId)).thenReturn(Optional.of(currentUser));
        when(userDAO.getUserByEmail(newEmail)).thenReturn(Optional.of(anotherUser));

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUserEmail(userId, newEmail)
        );

        assertTrue(ex.getMessage().contains("занят"), "Ожидаем сообщение о занятом email");

        verify(userDAO).getUserById(userId);
        verify(userDAO).getUserByEmail(newEmail);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("updateUserEmail: бросает RuntimeException, если не удалось обновить пользователя")
    void updateUserEmail_shouldThrow_whenUpdateFails() {
        // Arrange
        Long userId = 1L;
        String oldEmail = "old@mail.com";
        String newEmail = "new@mail.com";

        User user = new User("Артур", oldEmail, 25);
        user.setId(userId);

        when(userDAO.getUserById(userId)).thenReturn(Optional.of(user));
        when(userDAO.getUserByEmail(newEmail)).thenReturn(Optional.empty());
        when(userDAO.updateUser(any(User.class))).thenReturn(false); // имитация сбоя при обновлении

        // Act + Assert
        RuntimeException ex = assertThrows(
                RuntimeException.class,
                () -> userService.updateUserEmail(userId, newEmail)
        );

        assertTrue(ex.getMessage().contains("Не удалось"), "Ожидаем сообщение о неудачном обновлении");

        verify(userDAO).getUserById(userId);
        verify(userDAO).getUserByEmail(newEmail);
        verify(userDAO).updateUser(user);
        verifyNoMoreInteractions(userDAO);
    }
}
