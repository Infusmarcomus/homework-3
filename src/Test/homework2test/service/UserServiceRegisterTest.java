package homework2test.service;

import dao.UserDAO;
import entity.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import service.UserService;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;



@ExtendWith(MockitoExtension.class)  // Включаем Mockito к JUnit 5
class UserServiceRegisterTest {

    /** registerUser
     * МЕТОД РЕГИСТРАЦИИ ПОЛЬЗОВАТЕЛЯ!
     * */
    private static final Logger log = LoggerFactory.getLogger(UserServiceRegisterTest.class);

    @Mock
    private UserDAO userDAO;  // Мокаем зависимость, не трогаем реальную БД

    @InjectMocks
    private UserService userService;  // Внедряем моки в UserService

    @Captor // каптор для перехвата аргументов (чтобы проверить, что сохраняем правильно)
    private ArgumentCaptor<User> userCaptor;

    @Test
    @DisplayName("registerUser: сохраняет нового пользователя, если email валиден и не занят")
    void registerUser_shouldSaveUser_whenValidData() {
        // Arrange (подготовка входных данных и поведения моков)
        String name = "Артур";
        String email = "artur@test.com";
        Integer age = 15;
        log.info("1. Тест: registerUser — создаём пользователя name='{}', email='{}', age={}", name, email, age);

        // Говорим мок-DAO: на вызов isEmailExists(email) верни false (email свободен)
        when(userDAO.isEmailExists(email)).thenReturn(false);
        // и при сохранении возвращай ID (имитация записи в базу)
        when(userDAO.saveUser(any(User.class))).thenReturn(1L);

        // Act (выполняем действие)
        Long userId = userService.registerUser(name, email, age);
        log.debug("2. Метод registerUser() вернул userId={}", userId);

        // Assert (проверка)
        assertNotNull(userId, "ID не должен быть null");
        assertEquals(1L, userId);

        // Проверяем, что DAO был вызван правильно
        verify(userDAO).isEmailExists(email);

        // Захватываем объект, который передали в saveUser
        verify(userDAO).saveUser(userCaptor.capture());
        User savedUser = userCaptor.getValue();
        log.info("3. Сохранён пользователь: name='{}', email='{}', age={}",
                savedUser.getName(), savedUser.getEmail(), savedUser.getAge());

        // Проверяем, что сервис создал правильного юзера
        assertEquals(name, savedUser.getName());
        assertEquals(email, savedUser.getEmail());
        assertEquals(age, savedUser.getAge());

        // Никаких лишних вызовов DAO быть не должно
        verifyNoMoreInteractions(userDAO);
    }


    @Test
    @DisplayName("registerUser: должен выбросить исключение, если email уже существует")
    void registerUser_shouldThrow_whenEmailExists() {
        // Arrange
        String name = "Bob";
        String email = "bob@example.com";
        Integer age = 30;

        when(userDAO.isEmailExists(email)).thenReturn(true);

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(name, email, age)
        );

        assertTrue(ex.getMessage().contains("уже существует"));

        // Проверяем, что вызвали только проверку email
        verify(userDAO).isEmailExists(email);
        verifyNoMoreInteractions(userDAO);
    }

    @Test
    @DisplayName("registerUser: должен выбросить исключение, если email некорректный")
    void registerUser_shouldThrow_whenEmailInvalid() {
        // Arrange
        String name = "Ivan";
        String email = "ivan"; // нет @
        Integer age = 20;

        // Act + Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(name, email, age)
        );

        assertTrue(ex.getMessage().contains("Некорректный формат"));

        // DAO не должен вызываться вообще
        verifyNoInteractions(userDAO);
    }
    @Test
    @DisplayName("registerUser: должен выбросить исключение, если имя пустое")
    void registerUser_shouldThrow_whenNameEmpty() {
        // Arrange
        String name = " ";
        String email = "test@example.com";
        Integer age = 22;

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(name, email, age));

        // Никаких вызовов DAO
        verifyNoInteractions(userDAO);
    }

}
