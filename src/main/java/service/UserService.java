package service;
import dao.UserDAO;
import entity.User;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
/*
 * UserService - сервисный слой, содержащий бизнес-логику приложения
 * Отделяет презентационный слой (Main) от слоя доступа к данным (DAO)
 */
public class UserService {

    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    //этот конструктор для тестов чтобы мок мог внедриться
    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }
    // 1. РЕГИСТРАЦИЯ ПОЛЬЗОВАТЕЛЯ
    public Long registerUser(String name, String email, Integer age) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email не может быть пустым");
        }

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Некорректный формат email");
        }
        // Валидация входных данных
        validateUserData(name, email, age);

        // Проверка уникальности email
        if (userDAO.isEmailExists(email)) {
            throw new IllegalArgumentException("Пользователь с email " + email + " уже существует");
        }

        // Создание и сохранение пользователя
        User user = new User(name, email, age);
        Long userId = userDAO.saveUser(user);

        if (userId == null) {
            throw new RuntimeException("Не удалось зарегистрировать пользователя");
        }

        return userId;

    }


    // 2. ПОИСК ПОЛЬЗОВАТЕЛЯ ПО ID
    public User findUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("ID пользователя должно быть положительным числом");
        }

        Optional<User> userOpt = userDAO.getUserById(id);
        return userOpt.orElseThrow(() ->
                new RuntimeException("Пользователь с ID " + id + " не найден")
        );
    }

    // 3. ПОЛУЧЕНИЕ ВСЕХ ПОЛЬЗОВАТЕЛЕЙ
    public List<User> getAllUsers() {
        List<User> users = userDAO.getAllUsers();

        if (users.isEmpty()) {
            System.out.println("В базе данных нет пользователей");
        }
        return users;
    }

    // 4. ОБНОВЛЕНИЕ EMAIL ПОЛЬЗОВАТЕЛЯ
    public void updateUserEmail(Long userId, String newEmail) {
        // Валидация
        if (newEmail == null || newEmail.trim().isEmpty()) {
            throw new IllegalArgumentException("Email не может быть пустым");
        }

        if (!isValidEmail(newEmail)) {
            throw new IllegalArgumentException("Некорректный формат email");
        }

        // Поиск пользователя
        User user = findUserById(userId);

        String oldEmail = user.getEmail(); // ← сохраняем старый email для лога
        LocalDateTime beforeUpdate = user.getUpdated_at(); // ← запоминаем время до обновления

        // Проверка что email не занят другим пользователем
        Optional<User> existingUser = userDAO.getUserByEmail(newEmail);
        if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
            throw new IllegalArgumentException("Email " + newEmail + " уже занят другим пользователем");
        }

        // Обновление
        user.setEmail(newEmail);
        boolean updated = userDAO.updateUser(user);

        if (!updated) {
            throw new RuntimeException("Не удалось обновить email пользователя");
        }

        // Логирование успешного обновления
        System.out.println("✅ Email пользователя " + user.getName() + " обновлен: "
                + oldEmail + " → " + newEmail);
        System.out.println("🕐 Время обновления: " + user.getUpdated_at());
    }

    // 5. УДАЛЕНИЕ ПОЛЬЗОВАТЕЛЯ С ПОДТВЕРЖДЕНИЕМ
    public boolean deleteUser(Long userId) {
        User user = findUserById(userId);

        System.out.println("Будет удален пользователь: " + user.getName() + " (" + user.getEmail() + ")");

        boolean deleted = userDAO.deleteUser(userId);
        if (!deleted) {
            throw new RuntimeException("Не удалось удалить пользователя с ID " + userId);
        }

        return true;
    }

    // 6. ПОИСК ПОЛЬЗОВАТЕЛЕЙ ПО ИМЕНИ
    public List<User> findUsersByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя для поиска не может быть пустым");
        }

        List<User> users = userDAO.findUsersByName(name.trim());
        if (users.isEmpty()) {
            System.out.println("Пользователи с именем содержащим '" + name + "' не найдены");
        }

        return users;
    }

    // 7. СТАТИСТИКА ПОЛЬЗОВАТЕЛЕЙ
    public void showUserStatistics() {
        long userCount = userDAO.getUserCount();
        List<User> allUsers = userDAO.getAllUsers();

        System.out.println("\n=== СТАТИСТИКА ПОЛЬЗОВАТЕЛЕЙ ===");
        System.out.println("Всего пользователей: " + userCount);

        if (userCount > 0) {
            // Средний возраст
            double averageAge = allUsers.stream()
                    .filter(user -> user.getAge() != null)
                    .mapToInt(User::getAge)
                    .average()
                    .orElse(0.0);
            System.out.printf("Средний возраст: %.1f лет%n", averageAge);

            // Количество пользователей по возрастным группам
            long youngUsers = allUsers.stream()
                    .filter(user -> user.getAge() != null && user.getAge() < 18)
                    .count();
            long adultUsers = allUsers.stream()
                    .filter(user -> user.getAge() != null && user.getAge() >= 18 && user.getAge() < 60)
                    .count();
            long seniorUsers = allUsers.stream()
                    .filter(user -> user.getAge() != null && user.getAge() >= 60)
                    .count();

            System.out.println("Моложе 18 лет: " + youngUsers);
            System.out.println("18-59 лет: " + adultUsers);
            System.out.println("60 лет и старше: " + seniorUsers);

            // Самый старый и самый молодой
            allUsers.stream()
                    .filter(user -> user.getAge() != null)
                    .max((u1, u2) -> Integer.compare(u1.getAge(), u2.getAge()))
                    .ifPresent(oldest ->
                            System.out.println("Самый старший: " + oldest.getName() + " (" + oldest.getAge() + " лет)"));

            allUsers.stream()
                    .filter(user -> user.getAge() != null)
                    .min((u1, u2) -> Integer.compare(u1.getAge(), u2.getAge()))
                    .ifPresent(youngest ->
                            System.out.println("Самый младший: " + youngest.getName() + " (" + youngest.getAge() + " лет)"));
        }
    }

    // 8. ПРОВЕРКА СУЩЕСТВОВАНИЯ EMAIL
    public boolean isEmailExists(String email) {
        return userDAO.isEmailExists(email);
    }

    // 9. ПОЛУЧЕНИЕ КОЛИЧЕСТВА ПОЛЬЗОВАТЕЛЕЙ
    public long getUserCount() {
        return userDAO.getUserCount();
    }

    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ ВАЛИДАЦИИ

    private void validateUserData(String name, String email, Integer age) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }

        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email не может быть пустым");
        }

        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Некорректный формат email");
        }

        if (age != null && (age < 0 || age > 120)) {
            throw new IllegalArgumentException("Возраст должен быть от 0 до 120 лет");
        }
    }

    private boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.length() >= 3;
    }

    // 10. ОБНОВЛЕНИЕ ВСЕХ ДАННЫХ ПОЛЬЗОВАТЕЛЯ
    public void updateUser(Long userId, String newName, String newEmail, Integer newAge) {
        User user = findUserById(userId);

        if (newName != null && !newName.trim().isEmpty()) {
            user.setName(newName.trim());
        }

        if (newEmail != null && !newEmail.trim().isEmpty()) {
            if (!isValidEmail(newEmail)) {
                throw new IllegalArgumentException("Некорректный формат email");
            }

            // Проверка уникальности нового email
            Optional<User> existingUser = userDAO.getUserByEmail(newEmail);
            if (existingUser.isPresent() && !existingUser.get().getId().equals(userId)) {
                throw new IllegalArgumentException("Email " + newEmail + " уже занят");
            }

            user.setEmail(newEmail.trim());
        }

        if (newAge != null) {
            if (newAge < 0 || newAge > 120) {
                throw new IllegalArgumentException("Возраст должен быть от 0 до 120 лет");
            }
            user.setAge(newAge);
        }

        boolean updated = userDAO.updateUser(user);
        if (!updated) {
            throw new RuntimeException("Не удалось обновить данные пользователя");
        }
    }
}