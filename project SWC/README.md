# Dear Daughter Café — POS & Inventory Management System

A desktop application designed for university **Advanced Application Development**, featuring an integrated **Point-of-Sale (POS)** and **Product-Based Inventory Management System** built with **JavaFX 21**, **FXML**, **CSS**, and **MySQL**.

---

## 🌸 Visual Aesthetic & Theme

The user interface follows an aesthetic, feminine café theme using a curated pastel pink palette:
- **Primary Accent**: `#E8A8B8` (Soft blush rose)
- **Secondary**: `#F6DDE3` (Pastel pink tint)
- **Background**: `#FFF8FA` (Warm light cream)
- **Cards & Surfaces**: `#FFFFFF` (Clean white cards with soft ambient shadows)
- **Deep Accent**: `#D97F9A` (Dusty rose buttons and highlights)
- **Text**: `#4A3A3F` (Deep plum charcoal for optimal contrast and readability)
- **Status Indicators**:
  - `IN STOCK`: `#3F7A4C` / `#DCEFDE` (Gentle sage green badge)
  - `LOW STOCK`: `#8A6420` / `#F8E6C4` (Warm amber badge)
  - `OUT OF STOCK`: `#A14A4A` / `#F6D4D4` (Soft rose red badge)

---

## 🏛️ System Architecture

The application strictly implements Object-Oriented Programming (OOP) and enterprise separation of concerns:

```
src/main/java/com/deardaughtercafe/
├── App.java                               # Application main entry point
├── controller/
│   ├── LoginController.java               # Authentication & remember-me
│   ├── MainController.java                # Persistent sidebar navigation & RBAC
│   ├── DashboardController.java           # Live KPI cards, sales chart, category chart
│   ├── POSController.java                 # Interactive menu cards, cart, and checkout
│   ├── ProductController.java             # Product catalog CRUD & category assignment
│   ├── InventoryController.java           # Finished product stock levels & status badges
│   ├── StockInController.java             # Stock replenishment, supplier delivery log
│   ├── TransactionController.java         # Order history, line-item drill down, receipt reprint
│   ├── SalesReportController.java         # Revenue analytics, trends, best-sellers
│   ├── InventoryReportController.java     # Audit movements log, reorder recommendations
│   ├── UserController.java                # Staff accounts & role assignments (Admin only)
│   └── ReceiptDialogController.java       # Formatted receipt modal with print support
├── model/                                 # POJO domain models (Product, Transaction, User, etc.)
├── dao/                                   # JDBC Data Access Objects with PreparedStatements
├── service/                               # Business logic & atomic DB transactions (POSService, etc.)
└── util/                                  # DatabaseUtil, SessionManager, FormatUtil, AlertUtil, PasswordUtil

src/main/resources/com/deardaughtercafe/
├── config/
│   └── db.properties                      # MySQL URL, user, and password
├── css/
│   └── style.css                          # Central stylesheet (cards, chips, tables, badges)
└── fxml/
    ├── Login.fxml
    ├── MainLayout.fxml
    ├── Dashboard.fxml
    ├── POS.fxml
    ├── ProductManagement.fxml
    ├── Inventory.fxml
    ├── StockIn.fxml
    ├── TransactionHistory.fxml
    ├── SalesReport.fxml
    ├── InventoryReport.fxml
    ├── UserManagement.fxml
    └── ReceiptDialog.fxml
```

---

## 📦 Product-Based Inventory System

> [!NOTE]
> This system tracks **finished/sellable café products** (e.g., Cappuccino, Latte, Croissant, Chocolate Cake), **NOT raw ingredients** (coffee beans, milk, flour).
>
> **Stock Deduction Rule**:
> - If current inventory has: `Cappuccino = 5 units`
> - Customer buys: `Cappuccino × 2`
> - Stock is atomically decremented: `Cappuccino = 3 units`
> - An audit entry is logged in `inventory_movements` with type `SALE`.
> - If requested quantity exceeds available stock, the checkout is rejected with an error alert.

---

## 👥 User Roles & Permissions (RBAC)

| Role | Accessible Modules | Restrictions |
|---|---|---|
| **ADMIN** | Dashboard, POS, Products, Inventory, Stock In, Transactions, Sales Report, Inventory Report, User Management | Full administrative access. |
| **MANAGER** | Dashboard, POS, Products, Inventory, Stock In, Transactions, Sales Report, Inventory Report | Cannot manage staff accounts (`UserManagement` hidden). |
| **CASHIER** | Dashboard, POS, Inventory (Stock View), Transactions | Cannot edit products, perform stock-in, view management reports, or manage users. |

### Demo Credentials

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Manager | `manager` | `manager123` |
| Cashier | `cashier` | `cashier123` |

*Note: Passwords are encrypted using SHA-256 with application pepper.*

---

## 🗄️ Database Setup (MySQL)

### Step 1: Execute SQL Script
Open **MySQL Workbench** or your terminal and execute `database.sql`:

```powershell
mysql -u root -p < database.sql
```

The script will:
1. Create database `dear_daughter_cafe`.
2. Create all tables with foreign key constraints:
   - `users`
   - `categories`
   - `products`
   - `suppliers`
   - `transactions`
   - `transaction_items`
   - `inventory_movements`
   - `stock_in`
3. Seed default staff accounts, café categories, menu items, suppliers, and initial transactions.

### Step 2: Configure Connection
Edit `src/main/resources/com/deardaughtercafe/config/db.properties` if your local MySQL root password is not blank:

```properties
db.url=jdbc:mysql://localhost:3306/dear_daughter_cafe?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kuala_Lumpur
db.user=root
db.password=your_mysql_password
```

---

## 💻 Running the Application in Apache NetBeans

1. Launch **Apache NetBeans**.
2. Click **File** → **Open Project**.
3. Navigate to `project SWC` and click **Open Project**.
4. In the Projects window, right-click **Dear Daughter Café** and select **Run** (or press `F6`).
5. To test or edit any layout, right-click any `.fxml` file in `src/main/resources/com/deardaughtercafe/fxml/` and choose **Open** to launch in **Scene Builder**.

### Running via Command Line (Maven)

```powershell
# Compile the project
mvn clean compile

# Run all automated tests
mvn test

# Launch the desktop app
mvn javafx:run
```

---

## 📋 Comprehensive Feature Checklist

- [x] **Login Screen**: Staff authentication, remember-me checkbox, role routing, exit confirmation.
- [x] **Dashboard**: Live sales metrics, BarChart revenue trends, PieChart category distribution, low-stock table.
- [x] **Point of Sale (POS)**: Category filter chips, responsive product card grid, real-time cart subtotal/discount calculations, payment selection, atomic checkout.
- [x] **Receipt Modal**: Formatted thermal café receipt with line items, tax/discount, total, and printing.
- [x] **Product Management**: Full CRUD for menu items, price validation, stock thresholds, active toggle.
- [x] **Product-Based Inventory**: Real-time stock status monitoring with color badges (`IN STOCK`, `LOW STOCK`, `OUT OF STOCK`).
- [x] **Stock-In / Restock**: Vendor deliveries, cost logging, new stock calculator, movement ledger.
- [x] **Transaction History**: Audit past orders, filter by date/payment, inspect purchased line items, reprint receipts.
- [x] **Sales Reports**: Date range presets (Today, Week, Month, All Time), average ticket, best-seller ranking.
- [x] **Inventory Reports**: Multi-tab view with reorder alerts, movement audit log, and restock records.
- [x] **User Management**: Admin-only staff account administration with password resets.
- [x] **Scene Builder Compatibility**: All 12 FXML files validated against controllers.
