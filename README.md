# demowebshopTests - набор автотестов

[![Java](https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk)](https://adoptium.net/)
[![Selenide](https://img.shields.io/badge/Selenide-6.19.0-2C3E50?logo=selenium)](https://selenide.org/)
[![JUnit5](https://img.shields.io/badge/JUnit5-5.10.0-25A162?logo=junit5)](https://junit.org/junit5/)
[![Allure](https://img.shields.io/badge/Allure-2.27.0-1C8B9C?logo=allure)](https://allurereport.org/)


## О проекте

Этот репозиторий - демонстрация подхода к промышленной автоматизации UI-тестирования на примере публичного стенда/
интернет-магазина demowebshop.

### Цель
- Чистые, поддерживаемые тесты
- Интеграция Allure для прозрачной отчётности (включая комментарии и демонстрацию подхода с Disable Reason)
- Поднимать локальный CI/CD стенд (TeamCity + Selenoid в Docker)
- Готовить тесты к запуску в контейнерной среде
- Применение RestAssured для тестирования API
- Оптимизация тестов с заготовкой данных

---

## Технологический стек

| Компонент | Технология | Назначение |
|-----------|------------|------------|
| Язык | Java 17 | Основной язык |
| Сборка | Gradle | Управление зависимостями и сборка |
| Фреймворк | Selenide | Лаконичные UI-тесты |
| Тестовый раннер | JUnit 5 | Запуск, параметризация |
| Отчётность | Allure | Шаги, вложения, отчёты |
| Инфраструктура | Docker + Selenoid | Запуск браузеров в контейнерах |
| CI | TeamCity | Автоматический прогон |

---

## Ключевые фишки

### 1. Документированные шаги для Allure

Пример кода:
```java
 @Step("Открыть страницу входа")
 public void openLoginPage() { ... }

 @Step("Ввести логин {username} и пароль, нажать вход")
 public void login(String username, String password) { ... }
```

Allure-отчёт превращается в интерактивный сценарий, понятный даже нетехническому члену команды.

### 2. Page Object + Selenide-стиль

Пример кода:
```java
 $("#username").setValue(username);
 $("#password").setValue(password);
 $("button[type=submit]").click();
```
Читается как документация, не падает от race conditions.

### 3. Готовность к CI/CD

Настроены:
- Запуск в контейнерах (Selenoid)
- Генерация Allure-отчётов (локально, в локальном TeamCity и удаленном GitHub Pages)
- Поддержка параллельного запуска тестов


### 4. Подробный и понятный Allure-отчет:
<img width="2044" height="1151" alt="image" src="https://github.com/user-attachments/assets/8c5aa6bc-881f-44b0-abcb-caa2d0d3dfda" />


Живой пример отчета собранный в Github Pages: https://vmaft.github.io/demowebshopTests/

---

### Структура проекта
```text
src/test/java/
├── api/                        # Клиенты API и обработчики ответов
│   ├── Login.java              # Методы для API авторизации
│   ├── Registration.java       # Методы для API регистрации
│   └── RegistrationResponseHandler.java  # Кастомный обработчик ответа регистрации
│
├── config/                                 # Конфигурация фреймворка
│   └── DemoWebShopConfiguration.java     # Настройки BaseURI, портов и таймаутов
│
├── dto/                        # Модели данных и провайдеры
│   ├── enums/                  # Перечисления (роли, статусы и т.д.)
│   ├── users/                  # Классы моделей пользователей (RegisteredUser и др.)
│   ├── DefaultUserProvider.java      # Провайдер стандартных тестовых данных
│   ├── RandomUserProvider.java       # Генератор случайных пользователей
│   └── RegisteredUserProvider.java   # Провайдер зарегистрированных пользователей
│
├── pages/                      # Page Object Model (для UI или гибридных тестов)
│   ├── components/             # Переиспользуемые компоненты страниц
│   ├── UserLoginPage.java      # Объект страницы входа
│   └── UserRegistrationPage.java     # Объект страницы регистрации
│
├── tests/                      # Тестовые классы
│   ├── data/                   # Дата-провайдеры и тестовые данные для параметризации
│   ├── BaseTest.java           # Базовый класс с общей настройкой (@Before/@After)
│   ├── UserLoginTests.java     # Тесты авторизации
│   └── UserRegistrationTests.java    # Тесты регистрации
│
└── utils/                      # Вспомогательные утилиты
└── (утилитарные классы)
```
>  Примечание: структура находится в процессе наполнения - репозиторий активно развивается.

---


## Обратная связь

Задачи, баги и идеи по развитию - в Issues этого репозитория: https://github.com/VMaft/demowebshopTests/issues

---

## Контакты

Telegram: https://t.me/VadimirMakarov
GitHub: https://github.com/VMaft

---

Если вам заходит подход - ставьте звёздочку, это лучшая благодарность :)
