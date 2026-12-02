# Lesson 10 – EC Site (shopapp): what it is and how it works

A summary of the lesson 10 materials in `Downloads\lesson 10`, worked backwards from the
design documents into a working project.

## 1. What was in the lesson folder

| File | What it is |
|---|---|
| `ECサイト_要件定義書.pdf` (Requirements) | **What** to build: the users, the list of features (F-01…F-30), business rules, limitations |
| `ECサイト_画面設計書.pdf` (Screen design) | The 11 screens (S-01…S-11), what each shows, and the exact messages (M-01…M-12) |
| `ECサイト_DB定義書.pdf` (DB definition) | The tables (same content as `shopdb_setup.sql`) |
| `ECサイト_機能設計書.pdf` (Function design) | **How** to build it: URL → Servlet table, step-by-step flow of each Servlet, every class/field/method |
| `ECサイト_クラス図・シーケンス図.pdf` | Class and sequence diagrams of the same design |
| `shopapp.zip` | The **starter** Eclipse project: `DBManager.java`, `style.css`, the two SQL files and the 3 jars. **No screens or logic.** |

So lesson 10 hands you the **design documents and a starter project**, and the course
(lessons 10→16) has you build the whole shop from those documents. The SQL comments show
the order:

| Lesson | Part built | Table |
|---|---|---|
| 10 | Products: list, detail, delete, add (admin) | `product` |
| 11 | Categories (dropdowns, category name in lists) | `category` |
| 13 | Users and admin login | `users` |
| 15 | Customer shop, ordering, delivery methods, order history | `orders` |
| 16 | Order list and sales report | (`orders`, using GROUP BY) |

This project contains the **finished** version of all of it.

## 2. What the app does

A small online shop with two kinds of users:

- **Customer** (orange screens, no login needed): browse in-stock products, search by name,
  filter by category, sort by ID/price, see details, and **order**. The order form asks for
  name + password (checked against `users`, role must be `customer`), a quantity and a
  delivery method. Afterwards it shows the receipt and the customer's order history.
- **Admin** (navy screens): log in (role must be `admin`), then see all products (including
  sold-out ones), add or delete products, see every order, and view the sales report
  (total, by product, by category).

Screen flow:

```
Customer                                   Admin
/shop ──Detail──> /shopDetail ──Order──> /order ──OK──> Thank you + history
  │                                          └─error─> /order (with messages)
  └──Admin Login──> /login ──OK──> /adminMenu ──┬─> /products ──Detail──> /productDetail ──Delete──> /products
                       └─error─> /login         ├─> /productAdd ──OK──> /products   (error → /productAdd)
                                                ├─> /orders
                                                ├─> /sales
                                                └─Logout─> /shop
```

## 3. How the code is organised (MVC)

```
Browser ──request──> Servlet (Controller) ──calls──> DAO ──SQL──> MySQL shopdb
                        │  puts results in request (setAttribute)
                        └──forward──> JSP (View) ──HTML──> Browser
```

| Folder | Role | Files |
|---|---|---|
| `src/main/java/model` | **Model**: plain data objects, one per table row | `Product`, `Category`, `User`, `Order`, `Sales`, `Delivery`, `StandardDelivery`, `ExpressDelivery` |
| `src/main/java/dao` | **Model**: all SQL lives here | `ProductDAO`, `CategoryDAO`, `UserDAO`, `OrderDAO` |
| `src/main/java/servlet` | **Controller**: one class per URL | 11 Servlets (table below) |
| `src/main/webapp/WEB-INF` | **View**: JSPs. Inside WEB-INF, so the browser can't open them directly | 11 JSPs |
| `src/main/java/util` | Shared helpers | `DBManager` (connection), `Validator` (input checks) |
| `src/main/java/main` | Console test | `Main`: runs every DAO method and prints the results |
| `src/main/java/server` | Not in the lesson: starts Tomcat from IntelliJ | `WebLauncher` |

| URL | Servlet | JSP | Screen |
|---|---|---|---|
| GET `/products` | ProductListServlet | productList.jsp | S-01 Product List |
| GET `/productDetail?id=` | ProductDetailServlet | productDetail.jsp | S-02 Product Detail |
| POST `/productDelete` | ProductDeleteServlet | → redirect `/products` | (Delete button) |
| GET/POST `/productAdd` | ProductAddServlet | productAdd.jsp | S-03 Add Product |
| GET/POST `/login` | LoginServlet | login.jsp | S-04 Admin Login |
| GET `/adminMenu` | AdminMenuServlet | adminMenu.jsp | S-05 Admin Menu |
| GET `/shop` | ShopServlet | shop.jsp | S-06 Shop |
| GET `/shopDetail?id=` | ShopDetailServlet | shopDetail.jsp | S-07 Product Detail |
| GET/POST `/order` | OrderServlet | order.jsp / orderDone.jsp | S-08 Order / S-09 Complete |
| GET `/orders` | OrderListServlet | orderList.jsp | S-10 Order List |
| GET `/sales` | SalesServlet | sales.jsp | S-11 Sales Report |

## 4. The OOP ideas used (this is the "OOP in Java" part)

| Idea | Where | What it means here |
|---|---|---|
| **Encapsulation** | every `model` class | Fields are `private`, read through getters. JSP `${product.name}` calls `getName()`. |
| **Abstract class** | `Delivery` | You can't write `new Delivery()`. It says "every delivery has a name and *can* calculate a fee", but leaves `calcFee` empty (`abstract`). |
| **Inheritance** | `StandardDelivery extends Delivery`, `ExpressDelivery extends Delivery` | Each child gets `getName()` for free and writes its own `calcFee` with `@Override`. The child constructor calls `super("Standard")`. |
| **Polymorphism** | `OrderServlet` step ⑥ | The Servlet holds a `Delivery` variable and calls `delivery.calcFee(amount)`. Java runs Standard's or Express's version depending on the real object, with no `if/else`. `List<Delivery>` can hold both kinds. |
| **Calculated property** | `Order.getAmount()`, `getTotal()` | No `amount` field, but `${order.amount}` works because EL calls the getter. |
| **Static utility methods** | `DBManager.getConnection()`, `Validator.validateProduct(...)` | Called on the class name, no `new` needed. |
| **Separation of responsibilities** | model / dao / servlet / JSP | Each class has one job. Changing the SQL never touches a JSP, and the other way round. |

Delivery fee rules (F-07):
- `StandardDelivery.calcFee`: 5000, or **0 if amount ≥ 50000**
- `ExpressDelivery.calcFee`: always 10000

## 5. Important patterns in the code

- **PreparedStatement + `?`**: every value goes through a placeholder to stop SQL injection.
  `ORDER BY` can't use `?`, so `ProductDAO.search` maps the `sort` text to one of 4 fixed
  strings with `switch` and never pastes user text into the SQL.
- **try-with-resources**: `try (Connection con = ...; PreparedStatement ps = ...)` closes
  everything automatically.
- **Forward vs redirect**:
  - *forward* (`getRequestDispatcher(...).forward`) draws a JSP in the **same** request, so
    the attributes are kept. Used for showing pages and the order receipt.
  - *redirect* (`sendRedirect`) tells the browser to load a **new** URL. Used after
    add/delete so that F5 doesn't repeat the action (Post/Redirect/Get).
- **Error handling for forms**: `Validator` returns a `List<String>`. An empty list means OK.
  Otherwise the Servlet puts the errors **and the typed values** back into the request and
  shows the same form again. The password is never put back.
- **Snapshot copying in orders**: `orders` stores `product_name`, `price`, `category_id`,
  `delivery_name` and `delivery_fee` **at the time of the order**, and `product_id` has no
  FOREIGN KEY. Deleting a product or changing its price never changes order history or sales.
- **JOIN**: products are joined with `category` for the category name; orders are joined
  with `users` for the customer name.
- **GROUP BY + SUM**: the sales report (`OrderDAO.sumByProduct`/`sumByCategory`).
  `COALESCE(SUM(...), 0)` turns "no orders" (NULL) into 0.

## 6. Database (shopdb)

| Table | Columns | Notes |
|---|---|---|
| `category` | id, name | PC, Book, Food, Clothes |
| `product` | id, name, price, stock, category_id → category | 8 products; English Dictionary has stock 0 so it's hidden from the shop |
| `users` | id, name (unique), password, role | admin/admin (admin); user/user, Bat/bat, Saraa/saraa (customers) |
| `orders` | id, product_id, product_name, price, category_id, user_id, quantity, delivery_name, delivery_fee, ordered_at | Empty after `shopdb_setup.sql`; `shopdb_sample_orders.sql` adds 4 |

## 7. Deliberate limitations (要件定義書 section 7)

These are left in on purpose to keep the lesson simple. A real shop would need to fix them:

1. **No session.** Login isn't remembered, so typing `/adminMenu` works without logging in.
2. **Plain-text passwords** in the database.
3. **F5 on "Thank you" orders again**, because the receipt is a forward after a POST.
4. **No stock check.** Ordering more than the stock makes stock negative (optional F-21 fixes this).
5. Input is checked **only on the server** (Java), not in the browser.
6. Prices are shown as plain numbers, with no currency.

Also, the JSPs print values with `${...}`, which does **not** HTML-escape them. A product
named `<script>…` would run as code. `<c:out value="${...}"/>` is the safe way. This app
uses `${}` to match the lesson style.

## 8. Optional features (not built)

The requirements list optional extras F-21 to F-30: stock check, low-stock highlight, delete
confirmation, soft delete/restore, edit product, category management, price range filter,
paging, common header/footer, nicer CSS. They are good practice exercises on top of this project.

## 9. Differences from the lesson zip

- **Maven + IntelliJ instead of Eclipse.** The 3 jars come from `pom.xml` instead of
  `WEB-INF/lib`, and `server.WebLauncher` replaces "Run on Server". Same Tomcat 11, same
  jars, same URLs (`http://localhost:8080/shopapp/...`).
- **`DBManager` password** changed from `"root"` to your own MySQL password.
- **`Validator.java` was missing from the zip** even though the design calls it a
  distributed file. It was rebuilt from the spec (機能設計書 5.3 + messages M-03…M-09).
- Packages use the exact names from the design (`model`, `dao`, `servlet`, `util`, `main`).

## 10. How to run

1. `shopdb` already exists, with the starting data and the 4 sample orders. To reset it any
   time, run `sql/shopdb_setup.sql` and then `sql/shopdb_sample_orders.sql` in the MySQL client
   (`source C:/Users/Dell/IdeaProjects/Lesson10/sql/shopdb_setup.sql`).
2. Open `C:\Users\Dell\IdeaProjects\Lesson10` in IntelliJ (File → Open). Let it load Maven.
3. Optional: run `main.Main` to see every DAO method work in the console.
4. Run `server.WebLauncher`, then open:
   - Shop: http://localhost:8080/shopapp/shop (order as **Bat / bat**)
   - Admin: http://localhost:8080/shopapp/login (**admin / admin**)
5. Stop the server with the red square before running it again (port 8080 can only be used once).
   Stop Lesson9's launcher too if it is running, since it uses the same port.
