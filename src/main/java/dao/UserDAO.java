package dao;
import entity.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.hibernate.cfg.Configuration;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


//DAO (Data Access Object) - это "посредник" между программой и базой данных. Отделяет бизнес-логику от работы с БД
public class UserDAO {
    private static final Logger logger = LoggerFactory.getLogger(UserDAO.class);
        private static SessionFactory sessionFactory;

    // Статический блок инициализации
    static {
        try {
            logger.info("Инициализация Hibernate SessionFactory...");
            // Создаем конфигурацию Hibernate
            Configuration configuration = new Configuration();
            configuration.configure("hibernate.cfg.xml");

            configuration.addAnnotatedClass(entity.User.class);

            // Строим SessionFactory
            sessionFactory = configuration.buildSessionFactory();

            logger.info("SessionFactory успешно инициализирован");
        } catch (Throwable ex) {
            logger.error("Ошибка инициализации SessionFactory", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    // Добавляем сеттер
    public void setSessionFactory(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }
    //Геттер
    public SessionFactory getSessionFactory() {
        return sessionFactory;
    }


      // CRUD для базы данных

    // CREATE - Создание нового пользователя\
    public Long saveUser(User user) {
        Transaction transaction = null;

        if (sessionFactory == null) {
            logger.error("SessionFactory все еще null!");
            return null;
        }
        try (Session session = getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            Long id = (Long) session.save(user);
            transaction.commit();

            logger.info("Пользователь создан с ID: " + id);
            return id;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.error("Ошибка при создании пользователя: " + e.getMessage());
            return null;
        }
    }


    // READ - Получение пользователя по ID
    public Optional<User> getUserById(Long id) {
         try (Session session = getSessionFactory().openSession()) {
            User user = session.get(User.class, id);

             if (user != null) {
                 logger.debug("Найден пользователь с ID: {}", id);
             } else {
                 logger.warn("Пользователь с ID: {} не найден", id);
             }

             return Optional.ofNullable(user);
        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя: " + e.getMessage());
            return Optional.empty();
        }
    }

    // READ - Получение всех пользователей
    public List<User> getAllUsers() {
        logger.debug("Запрос на получение всех пользователей");

        if (getSessionFactory() == null) {
            logger.error("SessionFactory is null!");
            return List.of();
        }

        try (Session session = getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User", User.class);
            List<User> users = query.list();
            logger.info("Получено {} пользователей", users.size());

            return users;
        } catch (Exception e) {
            logger.error("Ошибка при получении всех пользователей: " + e.getMessage(), e);
            return List.of();
        }
    }
    // READ - Поиск пользователя по email
    public Optional<User> getUserByEmail(String email) {
        logger.debug("Поиск пользователя по email: {}", email);
        try (Session session = getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE email = :email", User.class);
            query.setParameter("email", email);
            User user = query.uniqueResult();

            if (user != null) {
                logger.info("Найден пользователь по email: {} - {}", email, user.getName());
            } else {
                logger.warn("Пользователь с email: {} не найден", email);
            }

            return Optional.ofNullable(user);

        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователя по email: {}", email, e);
            return Optional.empty();
        }
    }

    // UPDATE - Обновление пользователя
    public boolean updateUser(User user) {
        logger.debug("Обновление пользователя с ID: {}", user.getId());
        Transaction transaction = null;

        try (Session session = getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.update(user);
            transaction.commit();
            logger.info("Пользователь с ID: {} успешно обновлен", user.getId());
            return true;
        } catch (Exception e) {
            if (transaction != null) {
            transaction.rollback();
            logger.debug("Транзакция откатана при обновлении пользователя с ID: {}", user.getId());
        }
        logger.error("Ошибка при обновлении пользователя с ID: {}", user.getId(), e);
        return false;
    }
    }

    // DELETE - Удаление пользователя по ID
    public boolean deleteUser(Long id) {
        logger.debug("Запрос на удаление пользователя с ID: {}", id);
        Transaction transaction = null;

        try (Session session = getSessionFactory().openSession()) {
            transaction = session.beginTransaction();

            User user = session.get(User.class, id);
            if (user != null) {
                session.delete(user);
                transaction.commit();

                logger.info("Пользователь удален: {} (ID: {})", user.getName(), id);
                return true;
            } else {
                transaction.rollback();
                logger.warn("Попытка удаления несуществующего пользователя с ID: {}", id);
                return false;
            }

        } catch (Exception e) {
            System.err.println("Ошибка при удалении пользователя: " + e.getMessage());
            return false;
        }
    }

    // Дополнительные полезные методы

    // Проверка существования пользователя по email
    public boolean isEmailExists(String email) {
        logger.debug("Проверка существования email: {}", email);

        try (Session session = getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User WHERE email = :email", Long.class);
            query.setParameter("email", email);
            Long count = query.uniqueResult();

            boolean exists = count != null && count > 0;
            if (exists) {
                logger.debug("Email {} существует в системе", email);
            } else {
                logger.debug("Email {} не найден в системе", email);
            }

            return exists;

        } catch (Exception e) {
            logger.error("Ошибка при проверке существования email: {}", email, e);
            return false;
        }
    }

    // Получение количества пользователей
    public long getUserCount() {
        logger.debug("Запрос на получение количества пользователей");
        try (Session session = getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery("SELECT COUNT(*) FROM User", Long.class);
            Long count = query.uniqueResult();
            long result = count != null ? count : 0;

            logger.info("Общее количество пользователей в системе: {}", result);
            return result;

        } catch (Exception e) {
            logger.error("Ошибка при подсчете количества пользователей", e);
            return 0;
        }
    }

    // Поиск пользователей по имени (частичное совпадение)
    public List<User> findUsersByName(String name) {

        logger.debug("Поиск пользователей по имени: '{}'", name);

        try (Session session = getSessionFactory().openSession()) {
            Query<User> query = session.createQuery("FROM User WHERE name LIKE :name", User.class);
            query.setParameter("name", "%" + name + "%");
            List<User> users = query.list();

            logger.info("Найдено {} пользователей по имени '{}'", users.size(), name);

            if (logger.isDebugEnabled() && !users.isEmpty()) {
                List<String> userNames = users.stream()
                        .map(User::getName)
                        .collect(Collectors.toList());
                logger.debug("Найденные пользователи: {}", userNames);
            }

            return users;

        } catch (Exception e) {
            logger.error("Ошибка при поиске пользователей по имени: '{}'", name, e);
            return List.of();
        }

    }
    // Дополнительный метод для логирования статистики
    public void logUserStatistics() {
        try (Session session = getSessionFactory().openSession()) {
            Long totalUsers = session.createQuery("SELECT COUNT(*) FROM User", Long.class).uniqueResult();
            Long activeUsers = session.createQuery("SELECT COUNT(*) FROM User WHERE active = true", Long.class).uniqueResult();

            logger.info("Статистика пользователей: всего={}, активных={}", totalUsers, activeUsers);

        } catch (Exception e) {
            logger.error("Ошибка при получении статистики пользователей", e);
        }
    }


}
