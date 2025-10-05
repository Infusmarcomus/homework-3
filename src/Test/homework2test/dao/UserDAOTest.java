package homework2test.dao;

import dao.UserDAO;
import entity.User;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers // используем Testcontainers
@TestMethodOrder(MethodOrderer.OrderAnnotation.class) // чтобы тесты шли по порядку
class UserDAOTest {
    // говорим создать докеру контейнер постгреса1
    @Container
    private static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test_user")
                    .withPassword("test_pass");

    private static UserDAO userDAO;

    @BeforeAll //Настраивает Hibernate под контейнер
    static void setUp() {
        // Старт контейнера
        postgres.start();

        // Настраиваем Hibernate для тестовой БД
        Configuration configuration = new Configuration();
        configuration.setProperty("hibernate.connection.driver_class", "org.postgresql.Driver");
        configuration.setProperty("hibernate.connection.url", postgres.getJdbcUrl());
        configuration.setProperty("hibernate.connection.username", postgres.getUsername());
        configuration.setProperty("hibernate.connection.password", postgres.getPassword());
        configuration.setProperty("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        configuration.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        configuration.setProperty("hibernate.show_sql", "true");
        configuration.addAnnotatedClass(User.class);

        SessionFactory sessionFactory = configuration.buildSessionFactory();

        userDAO = new UserDAO();
        userDAO.setSessionFactory(sessionFactory);
    }

    @AfterAll // Останавливает и удаляет контейнер
    static void tearDown() {
        postgres.stop();
    }


    // ===============   saveUser() Tests   =================

    @Test
    @Order(1)
    @DisplayName("saveUser: сохраняет пользователя в БД")
    void saveUser_shouldPersistUser() {
        User user = new User("Артур", "artur@test.com", 25);
        Long id = userDAO.saveUser(user);

        assertNotNull(id, "ID должен быть не null после сохранения");
        Optional<User> found = userDAO.getUserById(id);
        assertTrue(found.isPresent(), "Пользователь должен быть найден в базе");
        assertEquals("Артур", found.get().getName());
    }

        // ===============   getUserById() Tests   ==============

    @Test
    @Order(2)
    @DisplayName("getUserById: возвращает сохранённого пользователя")
    void getUserById_shouldReturnUser() {
        User user = new User("Иван", "ivan@test.com", 30);
        Long id = userDAO.saveUser(user);

        Optional<User> found = userDAO.getUserById(id);
        assertTrue(found.isPresent());
        assertEquals("Иван", found.get().getName());
    }

        // ===============   getAllUsers() Tests   ==============

    @Test
    @Order(3)
    @DisplayName("getAllUsers: возвращает список всех пользователей")
    void getAllUsers_shouldReturnAll() {
        List<User> users = userDAO.getAllUsers();
        assertFalse(users.isEmpty(), "Список пользователей не должен быть пустым");
        assertTrue(users.size() >= 2, "Ожидаем хотя бы 2 пользователя");
    }

    // ===============   updateUser() Tests   ===============


    @Test
    @Order(4)
    @DisplayName("updateUser: обновляет данные пользователя")
    void updateUser_shouldUpdateFields() {
        User user = new User("Ольга", "olga@test.com", 20);
        Long id = userDAO.saveUser(user);
        user.setId(id);

        user.setName("Ольга Иванова");
        boolean updated = userDAO.updateUser(user);

        assertTrue(updated, "updateUser должен вернуть true");
        Optional<User> updatedUser = userDAO.getUserById(id);
        assertTrue(updatedUser.isPresent());
        assertEquals("Ольга Иванова", updatedUser.get().getName());
    }

       // ===============   deleteUser() Tests   ===============

    @Test
    @Order(5)
    @DisplayName("deleteUser: удаляет пользователя по ID")
    void deleteUser_shouldRemoveUser() {
        User user = new User("Досвидания", "delete@test.com", 40);
        Long id = userDAO.saveUser(user);

        boolean deleted = userDAO.deleteUser(id);
        assertTrue(deleted, "Метод должен вернуть true");

        Optional<User> found = userDAO.getUserById(id);
        assertFalse(found.isPresent(), "Пользователь должен быть удалён");
    }

    // ===============   isEmailExists() Tests   ============


    @Test
    @Order(6)
    @DisplayName("isEmailExists: возвращает true, если email уже есть в БД")
    void isEmailExists_shouldReturnTrue_whenEmailExists() {
        // Arrange
        User user = new User("Сергей", "sergey@test.com", 33);
        userDAO.saveUser(user);

        // Act
        boolean exists = userDAO.isEmailExists("sergey@test.com");

        // Assert
        assertTrue(exists, "Метод должен вернуть true для существующего email");
    }

    @Test
    @Order(7)
    @DisplayName("isEmailExists: возвращает false, если email не найден")
    void isEmailExists_shouldReturnFalse_whenEmailNotExists() {
        // Act
        boolean exists = userDAO.isEmailExists("unknown@test.com");

        // Assert
        assertFalse(exists, "Метод должен вернуть false для несуществующего email");
    }


    // ===============   findUsersByName() Tests   ==========

    @Test
    @Order(8)
    @DisplayName("findUsersByName: возвращает пользователей по частичному совпадению имени")
    void findUsersByName_shouldReturnMatchingUsers() {
        // Arrange
        userDAO.saveUser(new User("Алексей", "a1@test.com", 22));
        userDAO.saveUser(new User("Александр", "a2@test.com", 23));
        userDAO.saveUser(new User("Мария", "masha@test.com", 20));

        // Act
        List<User> result = userDAO.findUsersByName("Алекс");

        // Assert
        assertFalse(result.isEmpty(), "Список не должен быть пустым");
        assertTrue(result.stream().allMatch(u -> u.getName().contains("Алекс")),
                "Все найденные пользователи должны содержать 'Алекс' в имени");
    }

    @Test
    @Order(9)
    @DisplayName("findUsersByName: возвращает пустой список, если совпадений нет")
    void findUsersByName_shouldReturnEmpty_whenNoMatches() {
        // Act
        List<User> result = userDAO.findUsersByName("НесуществующееИмя");

        // Assert
        assertNotNull(result, "Метод должен возвращать непустой список (возможно, пустой)");
        assertTrue(result.isEmpty(), "Если совпадений нет — возвращаем пустой список");
    }

}
