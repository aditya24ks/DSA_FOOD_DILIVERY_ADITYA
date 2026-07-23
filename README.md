# Food Delivery System (Zomato Clone)

A complete, production-quality, portfolio-grade Zomato Clone (Food Delivery App) built using **Java 25**, **JavaFX**, **MVC Architecture**, **SOLID Principles**, and **MySQL**.

---

## 🚀 Key Features

### 👤 Customer Flow
- **Registration & Login**: Secure role-based login, profile updates, and password reset simulation.
- **Search Engine**: Real-time search by restaurant name, dish name, or cuisine type.
- **Filter & Sort**: Filter by cuisine, price limits, minimum rating, and veg-only. Sort by ratings, price, or alphabetically.
- **Cart Management**: Add items to cart (restricted to a single restaurant), adjust quantities with visual `-`/`+` click controls, and apply discount coupons.
- **Checkout & Payments**: Strategy-based checkout support (Card, UPI, digital Wallet debit, Cash on Delivery).
- **Wallet System**: Refill wallet funds, view balance, and track debit/credit ledger transactions.
- **Favorites**: Mark restaurants and dishes as favorites.
- **Order History & Quick Re-order**: Instant copy of previous orders back to cart.
- **Live Order Tracking**: Dynamic progression checklist matching live background preparation and GPS driver coordinate simulations.

### 🏢 Restaurant Owner Panel
- View real-time assigned orders.
- Accept or reject placed orders.
- Perform manual order preparation status progression overrides.
- Dashboard analytics showing total sales counts and accumulated revenues.

### 🚴 Delivery Partner Panel
- Toggle online availability status (Online / Offline).
- Accept order deliveries and update GPS transit coordinate movements.
- Review history of completed delivery tasks.
- Track performance ratings.

### 🛡️ Admin Dashboard
- Platform-wide statistics (Total Revenue, Total Users, Total Restaurants).
- User Management: Ban/suspend user accounts (with self-banning safeguards).
- Restaurant Management: Delete restaurant registrations.

---

## 🛠️ Architecture & Design Patterns

The application conforms strictly to **SOLID Principles** and **MVC Architecture**:
- **Presentation Layer**: FXML layouts styled with glassmorphic CSS controls.
- **Controller Layer**: Event handlers managing user inputs and bindings.
- **Service Layer**: Handles central business logic rules.
- **Repository Layer (DAO)**: Abstracted CRUD integrations supporting two modes.
- **Model Layer**: Encapsulated Java classes representing system entities.

### Design Patterns Used
1. **Singleton**: Implemented in `DatabaseConnection` to manage connection pools.
2. **Factory**: Used in `RepositoryFactory` to return JDBC or Mock repositories based on environment settings.
3. **Builder**: Integrated in models for convenient object constructions.
4. **Observer**: Applied in `NotificationService` to register UI controls to asynchronous order update streams.
5. **Strategy**: 
   - `PaymentStrategy` for Card, UPI, Wallet, and COD checkouts.
   - `DiscountStrategy` for Flat and Percentage coupon cuts.
6. **State**: Monitored in `OrderStatus` and `DeliveryStatus` to coordinate shipment milestones.
7. **Repository Pattern**: Decoupled database storage queries from domain business services.

---

## 📦 Project Structure

```text
src/
  app/          - Stage launchers and app entry points
  controller/   - MVC controllers managing UI listeners
  database/     - Connection utilities and SQL schema scripts
  enums/        - System constants
  exceptions/   - Custom system exception declarations
  interfaces/   - Common pattern interfaces
  model/        - Encapsulated entity data models
  repository/   - Data access objects (Mock and JDBC MySQL)
  resources/    - Static resources
    css/        - style.css glassmorphic stylesheets
    fxml/       - FXML screen layouts
  service/      - Core business logic and Simulation threads
  utils/        - View navigation routers
```

---

## 💾 Database Schema

The database is fully normalized to **3NF** with explicit foreign keys and query indexes. Refer to [schema.sql](src/database/schema.sql) for structure setups.

### Primary Entities
- `users`, `customers`, `restaurant_owners`, `delivery_partners` (Inheritance mappings)
- `restaurants`, `menu_items`, `addresses`
- `orders`, `order_items` (checkout audit snapshots)
- `payments`, `transactions` (wallet ledgers)
- `deliveries` (coordinates log), `reviews`, `favorites`, `coupons`

---

## ⚙️ Configuration & Environment

The application supports a **dual execution mode**:
1. **Demo Mode (In-Memory)**: Runs immediately using mock datasets without database installations.
2. **Database Mode (MySQL)**: Connects to a local/remote MySQL server to load and save data.

To toggle modes, adjust the settings in `src/resources/config.properties`:
```properties
# App execution mode: DEMO or DATABASE
app.mode=DEMO

# MySQL database settings
db.url=jdbc:mysql://localhost:3306/zomato_clone?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=
```

---

## 🔨 How to Build & Run (Without Maven/Gradle)

Self-contained compile and execution scripts are located under the `scripts/` folder:

### 1. Compile the Project
Open a PowerShell terminal in the project root and execute:
```powershell
.\scripts\build.ps1
```
*This compiles all source files to `out/` and copies FXML, CSS, and properties assets.*

### 2. Launch the Application
Execute:
```powershell
.\scripts\run.ps1
```

---

## 🧑‍💻 Credentials (For Demo Mode Testing)
- **Customer**: `kumar.adi7987@gmail.com` / Password: `cust123`
- **Restaurant Owner**: `mario@pasta.com` / Password: `owner123`
- **Delivery Partner**: `amit@rider.com` / Password: `rider123`
- **Admin**: `admin@zomato.com` / Password: `admin123`
