# 🍔 Food Ordering Application

A **Food Ordering Application** built with **Java, Spring Boot, PostgreSQL, HTML, CSS, and JavaScript**. The application provides RESTful APIs and a responsive web interface for managing customers, restaurants, menus, orders, order items, and payments.

---

## 🚀 Features

### 👤 Customer Management

* Create and manage customers
* Retrieve customer details
* Update customer information
* Delete customers
* Input validation and exception handling

### 🏪 Restaurant Management

* Add and manage restaurants
* Retrieve restaurant information
* Update restaurant details
* Delete restaurants

### 🍕 Menu Management

* Add menu items
* View available menu items
* Update menu item details
* Delete menu items
* Manage item pricing and availability

### 🛒 Order Management

* Create customer orders
* Add items to orders
* Calculate order information
* Track order status
* Validate order-related operations

### 💳 Payment Management

* Process and manage payments
* Track payment status
* Support different payment methods
* Associate payments with orders

### 🛡️ Exception Handling

* Global exception handling
* Custom exceptions
* Duplicate data validation
* ID-not-found handling
* Invalid data and invalid order handling
* Consistent API response structure

---

## 🏗️ Architecture

The application follows a layered **Spring Boot architecture**:

```text
                    ┌──────────────────────┐
                    │     Frontend UI      │
                    │ HTML / CSS / JS      │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │      Controller      │
                    │     REST APIs        │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │       Service        │
                    │ Business Logic       │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │     Repository       │
                    │ Spring Data JPA      │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │     PostgreSQL       │
                    │      Database        │
                    └──────────────────────┘
```

---

## 🛠️ Tech Stack

| Technology          | Purpose                       |
| ------------------- | ----------------------------- |
| ☕ Java              | Backend development           |
| 🌱 Spring Boot      | Application framework         |
| 🌐 Spring Web       | REST API development          |
| 🗄️ Spring Data JPA | Database interaction          |
| 🐘 PostgreSQL       | Relational database           |
| 🖥️ HTML5           | Frontend structure            |
| 🎨 CSS3             | Frontend styling              |
| ⚡ JavaScript        | Frontend functionality        |
| 🐳 Docker           | Containerization              |
| 🔧 Maven            | Build & dependency management |
| 📦 Git & GitHub     | Version control               |

---

## 📁 Project Structure

```text
Food-Ordering-Application
│
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── README.md
├── LICENSE
├── .gitignore
│
└── src
    └── main
        ├── java
        │   └── com.foodordering
        │       │
        │       ├── FoodOrderingApplication.java
        │       │
        │       ├── controller
        │       │   ├── CustomerController.java
        │       │   ├── MenuItemController.java
        │       │   ├── OrderController.java
        │       │   ├── OrderItemController.java
        │       │   ├── PaymentController.java
        │       │   └── RestaurantController.java
        │       │
        │       ├── entity
        │       │   ├── Customer.java
        │       │   ├── MenuItem.java
        │       │   ├── Order.java
        │       │   ├── OrderItem.java
        │       │   ├── OrderStatus.java
        │       │   ├── Payment.java
        │       │   ├── PaymentMethod.java
        │       │   ├── PaymentStatus.java
        │       │   └── Restaurant.java
        │       │
        │       ├── exception
        │       │   ├── DuplicateDataException.java
        │       │   ├── GlobalExceptionHandler.java
        │       │   ├── IdNotFoundException.java
        │       │   ├── InvalidDataException.java
        │       │   └── InvalidOrderException.java
        │       │
        │       ├── repository
        │       │   ├── CustomerRepository.java
        │       │   ├── MenuItemRepository.java
        │       │   ├── OrderItemRepository.java
        │       │   ├── OrderRepository.java
        │       │   ├── PaymentRepository.java
        │       │   └── RestaurantRepository.java
        │       │
        │       ├── response
        │       │   └── ResponseStructure.java
        │       │
        │       └── service
        │           ├── CustomerService.java
        │           ├── MenuItemService.java
        │           ├── OrderItemService.java
        │           ├── OrderService.java
        │           ├── PaymentService.java
        │           └── RestaurantService.java
        │
        └── resources
            │
            ├── application.properties
            │
            └── static
                └── frontend
                    ├── index.html
                    ├── customer.html
                    ├── restaurant.html
                    ├── menu.html
                    ├── order.html
                    ├── payment.html
                    │
                    ├── css
                    │   └── style.css
                    │
                    └── js
                        ├── customer.js
                        ├── restaurant.js
                        ├── menu.js
                        ├── order.js
                        └── payment.js
```

---

## 🔄 Application Workflow

```text
Customer
   │
   ▼
Browse Restaurants
   │
   ▼
View Menu
   │
   ▼
Select Menu Items
   │
   ▼
Create Order
   │
   ▼
Calculate Order
   │
   ▼
Make Payment
   │
   ▼
Track Order Status
```

---

## 🔌 REST API Modules

The backend exposes REST APIs for:

```text
/api/customers
/api/restaurants
/api/menu-items
/api/orders
/api/order-items
/api/payments
```

Typical operations include:

```text
GET     → Retrieve data
POST    → Create data
PUT     → Update data
DELETE  → Delete data
```

---

## ⚙️ Prerequisites

Make sure the following are installed:

* Java 21+
* Maven
* PostgreSQL
* Git
* Docker *(optional)*

Verify Java:

```bash
java -version
```

Verify Maven:

```bash
mvn -version
```

---

## 🗄️ Database Configuration

Create a PostgreSQL database and configure the connection in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/food_ordering
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

> Replace the database username and password with your local PostgreSQL credentials.

---

## ▶️ Running the Application

### Option 1 — Using Maven

Clone the repository:

```bash
git clone https://github.com/Gokuldharsan12/Food-Ordering-Application.git
```

Navigate into the project:

```bash
cd Food-Ordering-Application
```

Run the application:

```bash
mvn spring-boot:run
```

The application will start on the configured server port.

---

### Option 2 — Using Docker

Build the application:

```bash
docker compose build
```

Start the containers:

```bash
docker compose up
```

Run in detached mode:

```bash
docker compose up -d
```

Stop the application:

```bash
docker compose down
```

---

## 🌐 Frontend

The project includes a web-based frontend built using:

```text
HTML
CSS
JavaScript
```

Frontend modules include:

* Customer
* Restaurant
* Menu
* Order
* Payment

The frontend communicates with the Spring Boot REST APIs using JavaScript.

---

## 🧪 API Testing

The REST APIs can be tested using tools such as:

* Postman
* Swagger/OpenAPI *(if configured)*
* Browser for GET requests
* Frontend application

Example:

```http
GET /api/customers
```

```http
POST /api/customers
```

```http
PUT /api/customers/{id}
```

```http
DELETE /api/customers/{id}
```

---

## 🛡️ Error Handling

The application uses centralized exception handling through:

```text
GlobalExceptionHandler
```

Custom exceptions include:

```text
DuplicateDataException
IdNotFoundException
InvalidDataException
InvalidOrderException
```

This helps provide meaningful and consistent responses when API operations fail.

---

## 🐳 Docker Support

The project includes:

```text
Dockerfile
docker-compose.yml
```

Docker can be used to package and run the application in a consistent environment.

```text
Source Code
     │
     ▼
 Docker Image
     │
     ▼
 Docker Container
     │
     ▼
 Running Application
```

---

## 🔐 Key Concepts Demonstrated

This project demonstrates practical implementation of:

* RESTful API development
* Spring Boot
* Spring MVC
* Spring Data JPA
* Entity relationships
* CRUD operations
* Service-layer business logic
* Repository pattern
* Exception handling
* Validation
* PostgreSQL integration
* Frontend-backend integration
* Docker containerization
* Maven build management
* Git version control

---

## 📌 Future Enhancements

Potential improvements include:

* 🔐 Spring Security & JWT authentication
* 👤 Role-based access control
* 📍 Delivery tracking
* 🔔 Order notifications
* 💰 Online payment gateway integration
* 📊 Admin dashboard
* 📈 Application monitoring
* ☁️ Cloud deployment
* 🔄 CI/CD pipeline
* 🧪 Automated unit and integration testing

---

## 👨‍💻 Author

**Gokuldharsan S**

B.Tech Information Technology | Software Developer

GitHub: [@Gokuldharsan12](https://github.com/Gokuldharsan12)

---

## ⭐ Support

If you find this project useful or interesting, consider giving the repository a ⭐ on GitHub!

---

### 📄 License

This project is licensed under the terms specified in the repository's `LICENSE` file.
