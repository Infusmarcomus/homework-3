package entity;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
// Создаю класс и приватные поля
@Entity  // указывает что это сущность БД
@Table(name = "users")  //имя таблицы в БД
public class User {
    @Id  //
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Автоинкремент// первичный ключ
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    @NotBlank(message = "Имя не может быть пустым")
    private String name;

    @Column(name = "email", unique = true, nullable = false, length = 150)
    @NotBlank(message = "Имя не может быть пустым")
    @Email(message = "Некорректный формат email")           // Проверка формата
    private String email;

    @Column(name = "age")
    @Min(value = 0, message = "Возраст не может быть отрицательным")
    @Max(value = 150, message = "Возраст должен быть реалистичным")
    private Integer age;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime created_at;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updated_at;

    // Создаю конструкторы для user
    public User() {
    }
    //id не указываю т.к стандартная практика что id генерируется системой или БД
    public User(String name, String email, Integer age) {
        this.name = name;
        this.email = email;
        this.age = age;
        this.created_at = LocalDateTime.now();
    }
    // Создаю геттеры и сеттеры, т.к поля приватные, чтобы получать к ним доступ из других классов
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    public String getEmail() {
        return email;
    }
    public Integer getAge() {
        return age;
    }
    public LocalDateTime getCreated_at() {
        return created_at;
    }
    public LocalDateTime getUpdated_at() { return updated_at; }

    // Сеттеры (при изменении updatedAt обновится автоматически)

    public void setId(Long id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
       }

    public void setEmail(String email) {
        this.email = email;
       }

    public void setAge(Integer age) {
        this.age = age;
        }


            //Преобразовываю различные форматы к string
            @Override
            public String toString() {
                return String.format("User{id=%d, name='%s', email='%s', age=%d, created_at=%s}",
                        id, name, email, age, created_at);
            }
        }


