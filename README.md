# Книгозбірня

Каталог книг із відгуками. Spring Boot, Java 21, Thymeleaf, Spring Security, PostgreSQL 16 та Flyway.

## Запуск у Docker

Задайте DB_PASSWORD та APP_ADMIN_PASSWORD у середовищі (різні випадкові значення від 16 символів). Виконайте з кореня:

```sh
docker compose up --build -d
```

Відкрийте http://127.0.0.1:18751/books . Реєстрація створює читача USER. Для керування книгами та відгуками увійдіть як admin із паролем APP_ADMIN_PASSWORD. Після 24 годин відгук видалити не можна. Зупинка без видалення даних: `docker compose down`.

## Перевірка та збірка

```sh
mvn -B test
mvn clean package -pl web -am
docker build -f web/Dockerfile -t book-catalog .
```

Тести використовують окрему H2. GitHub Actions перевіряє всі модулі та зберігає JAR. Модуль core містить сервіси та порти, persistence реалізує їх через JPA, web надає HTML і JSON.

## Render

Гілка main, Docker Context '.', Dockerfile 'web/Dockerfile', Health Check Path '/actuator/health'. База і вебсервіс мають бути в одному регіоні. Налаштуйте через Environment:

* SPRING_DATASOURCE_URL у форматі jdbc:postgresql://HOST:5432/DB із внутрішнім хостом Render
* SPRING_DATASOURCE_USERNAME і SPRING_DATASOURCE_PASSWORD
* APP_ADMIN_PASSWORD для локального облікового запису admin
* PORT задає Render. Без PORT застосунок слухає 8080.

Не додавайте значення секретів до репозиторію. Для сповіщення про книги задайте APP_MAIL_ADMIN, RESEND_API_KEY і MAIL_FROM. Підтвердження реєстрації через пошту вмикається окремо через APP_CONFIRM=true та APP_BASE_URL за наявності доступного поштового сервісу. За замовчуванням листи вимкнено.
