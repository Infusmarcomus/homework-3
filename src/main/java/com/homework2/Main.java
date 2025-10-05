package com.homework2;

import dao.UserDAO;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import service.UserService;
import entity.User;
import util.HibernateUtil;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.List;




public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final UserService userService = new UserService();

    public static void main(String[] args) {
        SessionFactory sessionFactory = null;

        try {
            // Инициализация Hibernate
            sessionFactory = HibernateUtil.getSessionFactory();

            // Создаем UserDAO и внедряем зависимость
            UserDAO userDao = new UserDAO();
            userDao.setSessionFactory(sessionFactory);

            // Тестируем подключение
            long count = userDao.getUserCount();
            System.out.println("Количество пользователей: " + count);

            // Запускаем меню
            System.out.println("--- Меню пользователя ---");
            showMainMenu();

        } catch (Exception e) {
            System.err.println("Ошибка при запуске приложения: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Закрываем SessionFactory в самом конце
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                HibernateUtil.shutdown();
                System.out.println("Hibernate закончил работу корректно");
            }
        }
    }
    private static void showMainMenu() {
        while (true) {
            System.out.println("\n--- ГЛАВНОЕ МЕНЮ ---");
            System.out.println("1. Зарегистрировать пользователя");
            System.out.println("2. Найти пользователя по ID");
            System.out.println("3. Показать всех пользователей");
            System.out.println("4. Обновить email пользователя");
            System.out.println("5. Удалить пользователя");
            System.out.println("6. Найти пользователей по имени");
            System.out.println("7. Статистика");
            System.out.println("8. Какая DB");
            System.out.println("9. Выход");

            System.out.print("Выберите действие: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> registerUser();
                case "2" -> findUserById();
                case "3" -> showAllUsers();
                case "4" -> updateUserEmail();
                case "5" -> deleteUser();
                case "6" -> findUsersByName();
                case "7" -> userService.showUserStatistics();
                case "8" -> {
                    showPostgreSQLInfo();
                    checkDatabase();
                }
                case "9" -> {
                    System.out.println("Работа приложения закончена.");
                    return;
                }
                default -> System.out.println("Неправильный выбор.");
            }
        }
    }

    // Регистрация пользователя
    private static void registerUser() {
        try {
            System.out.print("Введите имя: ");
            String name = scanner.nextLine();

            System.out.print("Введите email: ");
            String email = scanner.nextLine();

            System.out.print("Введите возраст: ");
            String ageInput = scanner.nextLine();
            Integer age = ageInput.isEmpty() ? null : Integer.parseInt(ageInput);

            Long userId = userService.registerUser(name, email, age);
            System.out.println("Пользователь зарегистрирован с ID: " + userId);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Поиск пользователя по ID
    private static void findUserById() {
        try {
            System.out.print("Введите ID пользователя: ");
            Long id = Long.parseLong(scanner.nextLine());

            User user = userService.findUserById(id);
            displayUserInfo(user);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }


    // Посмотретьт всех пользователей
    private static void showAllUsers() {
        try {
            List<User> users = userService.getAllUsers();
            displayUsersList(users);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Обновление email пользователя
    private static void updateUserEmail() {
        try {
            System.out.print("Введите ID пользователя: ");
            Long id = Long.parseLong(scanner.nextLine());

            System.out.print("Введите новый email: ");
            String newEmail = scanner.nextLine();

            userService.updateUserEmail(id, newEmail);
            System.out.println("Email успешно обновлен");

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Удаление пользователя
    private static void deleteUser() {
        try {
            System.out.print("Введите ID пользователя для удаления: ");
            Long id = Long.parseLong(scanner.nextLine());

            boolean deleted = userService.deleteUser(id);
            if (deleted) {
                System.out.println("Пользователь успешно удален");
            }

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Поиск пользователя по имени
    private static void findUsersByName() {
        try {
            System.out.print("Введите имя для поиска: ");
            String name = scanner.nextLine();

            List<User> users = userService.findUsersByName(name);
            displayUsersList(users);

        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ ОТОБРАЖЕНИЯ
    private static void displayUserInfo(User user) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        System.out.println("\n--- ИНФОРМАЦИЯ О ПОЛЬЗОВАТЕЛЕ ---");
        System.out.println("ID: " + user.getId());
        System.out.println("Имя: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Возраст: " + (user.getAge() != null ? user.getAge() + " лет" : "не указан"));
        System.out.println("Дата регистрации: " + user.getCreated_at());
        System.out.println("Последнее обновление: " +
                (user.getUpdated_at() != null ? user.getUpdated_at().format(formatter) : "не указано"));
    }


    //Показать всех пользователей список, и если список пустой выдает false
    private static void displayUsersList(List<User> users) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
        
        if (users.isEmpty()) {
            System.out.println("Пользователи не найдены");
            return;
        }

        //Вывод пользователей
        System.out.println("\n--- СПИСОК ПОЛЬЗОВАТЕЛЕЙ (" + users.size() + ") ---");
        for (User user : users) {
            String name = user.getName() != null ? user.getName() : "не указано";
            String email = user.getEmail() != null ? user.getEmail() : "не указано";
            Integer age = user.getAge() != null ? user.getAge() : 0;
            System.out.printf("ID: %d | Имя: %-15s | Email: %-20s  | Возраст: %2d%n | Дата регистрации: %s%n",
                    user.getId(), user.getName(), user.getEmail(), user.getAge(), user.getCreated_at().format(formatter));
        }
    }

    // Чисто ля проверки database postgresql или H2 память личная, какая юзается
    public static void checkDatabase() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Узнаем какая база данных
            String database = session.createNativeQuery(
                    "SELECT version()", String.class
            ).uniqueResult();

            System.out.println("--- ИНФОРМАЦИЯ О БАЗЕ ДАННЫХ ---");
            System.out.println(database);

            if (database.contains("PostgreSQL")) {
                System.out.println("Используется PostgreSQL");
            } else if (database.contains("H2")) {
                System.out.println("Используется H2 (в памяти)");
            }
        }
    }

    public static void showPostgreSQLInfo() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Показать все таблицы
            List<String> tables = session.createNativeQuery(
                    "SELECT table_name FROM information_schema.tables " +
                            "WHERE table_schema = 'public' ORDER BY table_name", String.class
            ).list();

            System.out.println("--- ТАБЛИЦЫ В POSTGRESQL ---");
            tables.forEach(System.out::println);

            // Показать данные из users
            if (tables.contains("users")) {
                List<Object[]> users = session.createNativeQuery(
                        "SELECT id, name, email, age, created_at FROM users", Object[].class
                ).list();

                System.out.println("\n--- ДАННЫЕ В ТАБЛИЦЕ users ---");
                for (Object[] user : users) {
                    System.out.printf("ID: %s | Имя: %s | Email: %s | Возраст: %s | Создан: %s%n", user);
                }
            }
        }
    }
}