// Builds docs/features-data.js for system-map.html.
// Each step finds its code by TEXT (not line numbers), so after editing the source just re-run:
//   node docs/build-features.mjs
// It stops with an error if a snippet can't be found (= the code changed; update the anchor below).
//
// Range options for a step:
//   from:  text on the first line (first match, searching from `after` if given)
//   block: true -> end where the { ... } that starts at `from` closes (Java only)
//   to:    text on the last line (first match at/after `from`), plus: extra lines (+/-)
//   neither -> just the `from` line
import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, basename } from 'node:path';
import { fileURLToPath } from 'node:url';

const ROOT = join(dirname(fileURLToPath(import.meta.url)), '..');
const J = 'src/main/java/', W = 'src/main/webapp/WEB-INF/', SQL = 'sql/shopdb_setup.sql';
// nodes: extra map boxes to light up (tables, Delivery) besides the ones found from step files.
const S = (title, file, range, text) => ({ title, file, ...range, text });

// ---------- reusable steps (used by more than one feature) ----------
const userDaoStep = S('UserDAO checks name + password', J + 'dao/UserDAO.java',
  { from: 'public User findByNameAndPassword', block: true },
  'Both values go into <code>?</code> placeholders, and <code>setString</code> sends them separately from the SQL. If they were pasted into the SQL text, a password like <code>\' OR \'1\'=\'1</code> could log in without knowing the password (SQL injection). It returns the <code>User</code> with its <code>role</code>, or <code>null</code>. It does <b>not</b> check the role: the servlet decides what each role may do.');
const findByIdStep = S('ProductDAO.findById', J + 'dao/ProductDAO.java',
  { from: 'public Product findById(int id)', block: true },
  'The shared SELECT plus <code>WHERE p.id = ?</code>. <code>ps.setInt(1, id)</code> fills the first <code>?</code>. At most one row can match, so it uses <code>if (rs.next())</code> instead of a loop and returns <code>null</code> when nothing is found.');
const categoryStep = S('CategoryDAO.findAll: the dropdown data', J + 'dao/CategoryDAO.java',
  { from: 'public List<Category> findAll()', block: true },
  'The simplest DAO method: all categories in id order, each row turned into a <code>Category</code> object. The servlet stores the list as <code>categoryList</code> for the <code>&lt;select&gt;</code>.');
const makeDeliveryStep = S('The list of delivery methods', J + 'servlet/OrderServlet.java',
  { from: 'private List<Delivery> makeDeliveryList()', block: true },
  'The list\'s type is <code>List&lt;Delivery&gt;</code>, the <b>parent</b> type, so it can hold a <code>StandardDelivery</code> and an <code>ExpressDelivery</code> together. To add a new method (for example "Pickup") you write one new class and add it here. Nothing else changes.');
const findDeliveryStep = S('findDelivery: name → object', J + 'servlet/OrderServlet.java',
  { from: 'private Delivery findDelivery', block: true },
  'The form only sends a name such as <code>"Express"</code>. This loops over the known objects and returns the one whose <code>getName()</code> matches, or <code>null</code> if someone edited the HTML and sent something unknown.');
const calcFeeStep = S('⑥ Calculate the fee (polymorphism)', J + 'servlet/OrderServlet.java',
  { from: '// ⑥ Calculate the fee', to: 'int deliveryFee = delivery.calcFee(amount);' },
  '<code>parseInt</code> is safe now because the Validator already checked the quantity. The key line is <code>delivery.calcFee(amount)</code>: the variable\'s type is <code>Delivery</code>, but Java runs the <code>calcFee</code> of the <b>real</b> object (Standard or Express). There is no <code>if Standard … else Express</code>. That is polymorphism.');
const isNumberStep = S('Validator.isNumberAtLeast', J + 'util/Validator.java',
  { from: 'public static boolean isNumberAtLeast', block: true },
  '<code>Integer.parseInt</code> throws <code>NumberFormatException</code> for text like <code>"abc"</code> or <code>""</code>. Catching it and returning <code>false</code> turns a crash into "invalid". Both validators reuse this helper.');
const orderGettersStep = S('Calculated getters on Order', J + 'model/Order.java',
  { from: '// Amount = price x quantity', to: 'return getAmount() + deliveryFee;', plus: 1 },
  'There is no <code>amount</code> or <code>total</code> field, and they are not stored in the database. They are <b>calculated</b> each time. A JSP can still write <code>${o.total}</code> because EL calls <code>getTotal()</code>.');
const toProductStep = S('Rows become Product objects', J + 'dao/ProductDAO.java',
  { from: 'private List<Product> toList', to: 'return p;', plus: 1 },
  '<code>rs.next()</code> moves to the next row and returns <code>false</code> when none are left. <code>toProduct</code> copies the columns of the current row into a new <code>Product</code>. The category name comes from the JOIN, so it is set separately: it is not a real column of <code>product</code>.');
const adminLink = (href, title) => S(`Admin menu link → /${href}`, W + 'adminMenu.jsp',
  { from: `<li><a href="${href}">` },
  `A plain link, so clicking it sends <b>GET /${href}</b>. Tomcat finds the servlet whose <code>@WebServlet("/${href}")</code> matches.`);

// ---------- features ----------
const FEATURES = [
  {
    id: 'shop', title: 'Browse, search & sort products', side: 'shop', url: '/shop', nodes: ['product', 'category'],
    summary: 'The customer\'s first screen. One form sends a keyword, a category and a sort order. The servlet turns them into one SQL query, and the JSP draws the results.',
    steps: [
      S('The search form', W + 'shop.jsp', { from: '<form action="shop" method="get">', to: '</form>' },
        'Everything starts here. It is <b>one</b> form with <code>method="get"</code>, so pressing <i>Search</i> or <i>Sort</i> sends <b>all three</b> conditions together, and they appear in the URL: <code>/shop?keyword=mouse&amp;categoryId=1&amp;sort=priceAsc</code>. <code>action="shop"</code> means "send it to the servlet mapped to /shop". The <code>&lt;c:if …&gt;selected</code> parts re-select whatever the user chose last time.'),
      S('ShopServlet reads the conditions', J + 'servlet/ShopServlet.java', { from: 'protected void doGet', block: true },
        'Tomcat calls <code>doGet</code> because the form used GET. <code>getParameter</code> always returns a <code>String</code>, or <code>null</code> on the very first visit (no form sent yet), so null is replaced by defaults: no keyword, category <code>"0"</code> = all, sort <code>idAsc</code>.<br><br>Then it asks two DAOs for data, puts everything into the request with <code>setAttribute</code> (this is how data is handed to the JSP) and <code>forward</code>s to <code>shop.jsp</code>. The browser\'s URL stays <code>/shop</code>.'),
      S('The shared SELECT with a JOIN', J + 'dao/ProductDAO.java', { from: 'private static final String SELECT_WITH_CATEGORY', to: 'FROM product p JOIN' },
        'Every product query starts with this text. <code>product</code> only stores <code>category_id</code> (a number), so it is <b>JOIN</b>ed with <code>category</code> to also get the category name (<code>AS category_name</code>). <code>p</code> and <code>c</code> are short aliases for the two tables.'),
      S('ProductDAO.search builds the SQL', J + 'dao/ProductDAO.java', { from: 'public List<Product> search(', block: true },
        'The SQL is built piece by piece with a <code>StringBuilder</code>:<br>• <code>stock &gt;= 1</code>: customers only see products they can buy.<br>• <code>name LIKE ?</code> with <code>"%" + keyword + "%"</code> means "name contains". An empty keyword becomes <code>%%</code>, which matches everything.<br>• The category condition is only added when it is not 0, so the 2nd <code>?</code> only exists then.<br>• <code>ORDER BY</code> cannot use <code>?</code>, so the <code>switch</code> maps the user\'s text to one of 4 strings we wrote. The user\'s text never goes into the SQL.<br><code>try (…)</code> closes the connection automatically, even after an error.'),
      toProductStep,
      S('The Product model', J + 'model/Product.java', { from: 'public class Product {', to: 'this.categoryId = categoryId;', plus: 1 },
        'A plain Java object for one row. The fields are <code>private</code> (encapsulation), so other classes read them through getters. In the JSP, <code>${p.name}</code> actually calls <code>getName()</code>.'),
      categoryStep,
      S('shop.jsp draws the results', W + 'shop.jsp', { from: '<p>${count} products found.</p>', to: '</table>', plus: 1 },
        '<code>${count}</code> and <code>${productList}</code> are the attributes set by ShopServlet. <code>empty</code> is true for null or an empty list, so the page shows either the "no products" message or the table. <code>&lt;c:forEach&gt;</code> is the JSP version of <code>for (Product p : productList)</code>. Each row links to <code>shopDetail?id=…</code> (see "View a product").'),
    ],
  },
  {
    id: 'shopDetail', title: 'View a product', side: 'shop', url: '/shopDetail?id=1', nodes: ['product', 'category'],
    summary: 'Clicking "Detail" on the shop opens one product, read again from the database by its id.',
    steps: [
      S('The Detail link carries the id', W + 'shop.jsp', { from: '<td><a href="shopDetail?id=${p.id}">' },
        'Each row builds its own link, for example <code>shopDetail?id=3</code>. The part after <code>?</code> is a <b>query parameter</b>: a name/value pair the servlet can read.'),
      S('ShopDetailServlet', J + 'servlet/ShopDetailServlet.java', { from: 'protected void doGet', block: true },
        '<code>getParameter("id")</code> returns the text <code>"3"</code>, and <code>Integer.parseInt</code> turns it into the number 3. If no product has that id (for example it was deleted), <code>findById</code> returns <code>null</code> and the servlet <b>redirects</b> back to <code>/shop</code>. <code>return</code> stops the method there, so it does not also forward. Otherwise the product goes into the request and <code>shopDetail.jsp</code> draws it.'),
      findByIdStep,
      S('shopDetail.jsp', W + 'shopDetail.jsp', { from: '<h1>${product.name}</h1>', to: '</form>' },
        'Shows the product\'s fields. The <i>Order</i> button is a small GET form whose hidden input sends the id, so it opens <code>/order?id=3</code> (see "Place an order").'),
    ],
  },
  {
    id: 'order', title: 'Place an order', side: 'shop', url: '/order?id=1', nodes: ['product', 'users', 'orders', 'Delivery'],
    summary: 'The biggest feature. GET shows the order form. POST checks the input, finds the customer, works out the delivery fee, saves the order, reduces stock and shows a receipt with the order history.',
    steps: [
      S('Order button → GET /order?id=…', W + 'shopDetail.jsp', { from: '<form action="order" method="get">', to: '</form>' },
        'A form with <code>method="get"</code> and a hidden <code>id</code> input. Submitting it opens <code>/order?id=…</code>, which runs <code>OrderServlet.doGet</code>.'),
      S('doGet prepares the form', J + 'servlet/OrderServlet.java', { from: 'protected void doGet', block: true },
        'Loads the product (unknown id → redirect to <code>/shop</code>) and also passes <code>deliveryList</code>, the delivery methods for the dropdown.'),
      makeDeliveryStep,
      S('The order form', W + 'order.jsp', { from: '<form action="order" method="post">', to: '</form>' },
        'This form uses <b>POST</b> because it changes data (it creates an order). The product id travels in a hidden field. After an error, <code>value="${name}"</code> and <code>selected</code> put back what the user typed, except the password. <code>${empty quantity ? 1 : quantity}</code> shows 1 the first time.'),
      S('① Read the form, load the product again', J + 'servlet/OrderServlet.java', { from: '// ① Read the form', to: 'Product product = productDAO.findById(id);', plus: 4 },
        'The price is <b>not</b> taken from the form. The product is loaded again from the database, because a user could edit the HTML and send any price.'),
      S('②–④ Collect every error', J + 'servlet/OrderServlet.java', { from: '// ② Quantity check', to: 'errors.add("Please choose a delivery method.");', plus: 1 },
        'All the checks add to one <code>errors</code> list, so the user sees every problem at once.<br>• Quantity: <code>Validator</code> (next steps).<br>• Name/password: needs the database, so it is checked here with <code>UserDAO</code>. Only a <code>"customer"</code> may order. <code>add(0, …)</code> puts this message first.<br>• Delivery: <code>findDelivery</code> returns <code>null</code> for an unknown name.'),
      isNumberStep,
      S('Validator.validateOrder', J + 'util/Validator.java', { from: 'public static List<String> validateOrder', block: true },
        'Uses the helper with min = 1 and returns a list of messages. An empty list means "OK".'),
      userDaoStep,
      findDeliveryStep,
      S('⑤ Errors → show the form again', J + 'servlet/OrderServlet.java', { from: '// ⑤ Any mistake', to: 'return;', plus: 1 },
        'If anything was wrong, the servlet forwards back to <code>order.jsp</code> with the messages and the typed values (not the password), then <code>return</code>s, so nothing is saved.'),
      calcFeeStep,
      S('⑦ Build and save the Order', J + 'servlet/OrderServlet.java', { from: '// ⑦ Build the Order', to: 'orderDAO.insert(order);' },
        'The product\'s name, price and category and the delivery name and fee are <b>copied</b> into the order. If the product is later deleted or its price changes, the history still shows what was actually paid. <code>id = 0</code> and <code>orderedAt = null</code> because MySQL fills those in.'),
      S('The Order constructor', J + 'model/Order.java', { from: 'public Order(int id', block: true },
        'Takes every column of the <code>orders</code> table. The servlet passes 0/null for the two values MySQL decides.'),
      orderGettersStep,
      S('OrderDAO.insert', J + 'dao/OrderDAO.java', { from: 'public int insert(Order order)', block: true },
        'An <code>INSERT</code> with 8 placeholders, filled in order by <code>setInt</code>/<code>setString</code>. <code>executeUpdate</code> (not <code>executeQuery</code>) is used for INSERT/UPDATE/DELETE. It returns the number of rows changed.'),
      S('The orders table', SQL, { from: 'CREATE TABLE orders', to: ');' },
        '<code>ordered_at</code> has <code>DEFAULT CURRENT_TIMESTAMP</code>, so the database writes the time itself. <code>product_id</code> has <b>no</b> foreign key on purpose, so a product can still be deleted after someone ordered it.'),
      S('⑧–⑩ Reduce stock, load history, show the receipt', J + 'servlet/OrderServlet.java', { from: '// ⑧ Reduce the stock', to: 'request.getRequestDispatcher("/WEB-INF/orderDone.jsp")' },
        'Stock goes down by the quantity, the customer\'s full history is loaded, and the page is shown with <b>forward</b>. A redirect would start a new request and lose the attributes. Known side effect: pressing F5 on the receipt sends the POST again and orders twice.'),
      S('ProductDAO.reduceStock', J + 'dao/ProductDAO.java', { from: 'public int reduceStock', block: true },
        '<code>stock = stock - ?</code> lets the database do the subtraction. There is no "is there enough stock?" check, so stock can go negative (a known limitation).'),
      S('OrderDAO.findByUserId', J + 'dao/OrderDAO.java', { from: 'public List<Order> findByUserId', block: true },
        'Only this user\'s orders (<code>WHERE user_id = ?</code>), newest first (<code>ORDER BY id DESC</code>). Each row becomes an <code>Order</code> through the shared <code>toOrder</code> helper (see "Order list").'),
      S('orderDone.jsp: receipt + history', W + 'orderDone.jsp', { from: '<p class="success">', to: '<p><a href="shop">Back to Shop</a></p>', plus: -1 },
        'The top table reads <code>${order}</code> (this order), and the bottom one loops over <code>${orderList}</code> (the history). <code>${order.amount}</code> and <code>${order.total}</code> call the calculated getters.'),
    ],
  },
  {
    id: 'delivery', title: 'Delivery fees (polymorphism)', side: 'shop', url: null, nodes: [],
    summary: 'The main OOP example. One abstract parent class and two children, each with its own fee rule. The servlet never needs to know which one it holds.',
    steps: [
      S('Delivery: the abstract parent', J + 'model/Delivery.java', { from: 'public abstract class Delivery', block: true },
        '<code>abstract</code> means you cannot write <code>new Delivery(…)</code>. The class defines what every delivery method <b>has</b> (a name, with <code>getName()</code>) and what it <b>must be able to do</b> (<code>calcFee</code>). The "how" is left to the children. An abstract method has no body, and every child must write one.'),
      S('StandardDelivery', J + 'model/StandardDelivery.java', { from: 'public class StandardDelivery', block: true },
        '<code>extends Delivery</code> is inheritance: it gets <code>getName()</code> for free. <code>super("Standard")</code> calls the parent constructor to set the name. <code>@Override</code> marks its own fee rule: 5000, or free from 50000.'),
      S('ExpressDelivery', J + 'model/ExpressDelivery.java', { from: 'public class ExpressDelivery', block: true },
        'Same shape, different rule: always 10000. It must keep the same method signature, even though it ignores <code>amount</code>.'),
      makeDeliveryStep,
      S('The dropdown', W + 'order.jsp', { from: '<select name="deliveryName">', to: '</select>' },
        'The dropdown loops over that list. <code>${d.name}</code> calls <code>getName()</code>, which each child inherited from the parent.'),
      findDeliveryStep,
      calcFeeStep,
      S('Testing it without a server', J + 'main/Main.java', { from: 'List<Delivery> deliveries', to: 'd.calcFee(90000));', plus: 1 },
        '<code>Main</code> runs the same idea in the console: one loop and one call, with different results per class. Run <code>Main.main()</code> to see it.'),
    ],
  },
  {
    id: 'login', title: 'Admin login', side: 'admin', url: '/login', nodes: ['users'],
    summary: 'The admin enters a name and password. Only a user whose role is "admin" is sent to the admin menu. No session is used, so the server does not remember the login: it is only a "door", and typing /adminMenu directly also works.',
    steps: [
      S('The Admin Login link', W + 'shop.jsp', { from: '<p><a href="login">Admin Login</a></p>' },
        'A plain link at the bottom of the shop, so the browser sends <b>GET /login</b>.'),
      S('LoginServlet.doGet', J + 'servlet/LoginServlet.java', { from: 'protected void doGet', block: true },
        'GET only shows the form. JSPs live in <code>WEB-INF</code>, which the browser cannot open directly, so even a simple page goes through a servlet.'),
      S('login.jsp', W + 'login.jsp', { from: '<c:forEach var="error"', to: '</form>' },
        'Error messages appear only after a failed attempt (otherwise the list is empty). The form POSTs to <code>/login</code>. <code>type="password"</code> hides the characters, and the password is never put back.'),
      S('LoginServlet.doPost', J + 'servlet/LoginServlet.java', { from: 'protected void doPost', block: true },
        'Reads the name and password and asks <code>UserDAO</code>. If the user is found <b>and</b> the role is admin, <code>sendRedirect("adminMenu")</code> tells the browser to open a new URL. <code>"admin".equals(…)</code> is written this way round so it cannot crash if the role is null.<br><br>A wrong password and a customer trying the admin page get the <b>same</b> message, so a guesser learns less.'),
      userDaoStep,
      S('The users table', SQL, { from: 'CREATE TABLE users', to: ');' },
        '<code>name</code> is <code>UNIQUE</code>, so two users cannot share a name. Passwords are stored as plain text, a known limitation of the lesson (real apps store a hash).'),
      S('The User model', J + 'model/User.java', { from: 'public class User {', to: 'this.role = role;', plus: 1 },
        'One row of <code>users</code>. The <code>role</code> text decides what the person may do: "admin" for the admin pages, "customer" for ordering.'),
    ],
  },
  {
    id: 'adminMenu', title: 'Admin menu', side: 'admin', url: '/adminMenu', nodes: [],
    summary: 'A hub page with links to the four admin features.',
    steps: [
      S('AdminMenuServlet', J + 'servlet/AdminMenuServlet.java', { from: '@WebServlet("/adminMenu")', block: true },
        'The smallest servlet: no data, it only forwards. The <code>@WebServlet("/adminMenu")</code> annotation is what connects the URL to this class.'),
      S('adminMenu.jsp', W + 'adminMenu.jsp', { from: '<ul>', to: '<p><a href="shop">Logout</a></p>' },
        'Four links, one per admin feature. "Logout" just goes back to the shop: no session was created, so there is nothing to forget.'),
    ],
  },
  {
    id: 'productList', title: 'Product list', side: 'admin', url: '/products', nodes: ['product', 'category'],
    summary: 'The admin sees every product, including sold-out ones.',
    steps: [
      adminLink('products'),
      S('ProductListServlet: the basic MVC flow', J + 'servlet/ProductListServlet.java', { from: 'protected void doGet', block: true },
        'This is the textbook flow every servlet here follows: ask the DAO (Model) for data, hand it over with <code>setAttribute</code>, then forward to the JSP (View). If the database fails, the error is printed to the console and the page shows "no products".'),
      S('ProductDAO.findAll', J + 'dao/ProductDAO.java', { from: 'public List<Product> findAll()', block: true },
        'The shared SELECT plus <code>ORDER BY p.id ASC</code>. Unlike the shop there is no <code>stock &gt;= 1</code> condition, so the admin sees sold-out products too.'),
      toProductStep,
      S('productList.jsp', W + 'productList.jsp', { from: '<c:if test="${empty productList}">', to: '</table>', plus: 1 },
        'Two <code>&lt;c:if&gt;</code>s: a message for an empty list, or the table. Each row links to <code>productDetail?id=…</code>.'),
    ],
  },
  {
    id: 'productDelete', title: 'Product detail & delete', side: 'admin', url: '/productDetail?id=1', nodes: ['product', 'category'],
    summary: 'From the list, the admin opens one product and can delete it.',
    steps: [
      S('The Detail link', W + 'productList.jsp', { from: '<td><a href="productDetail?id=${p.id}">' },
        'Same idea as the shop: the id travels as a query parameter.'),
      S('ProductDetailServlet: forward vs redirect', J + 'servlet/ProductDetailServlet.java', { from: 'protected void doGet', block: true },
        'Two ways to finish a request:<br>• <b>forward</b>: the server hands the same request to a JSP. The URL does not change, and attributes survive.<br>• <b>redirect</b>: the server tells the browser to open another URL, which is a 2nd request.<br>An unknown id redirects to the list; a found product is forwarded to the JSP.'),
      findByIdStep,
      S('productDetail.jsp and the Delete form', W + 'productDetail.jsp', { from: '<table>', to: '</form>' },
        'Delete is a <b>POST</b> form, not a link, because it changes data. Links are GET, and browsers or crawlers may open them on their own. The id goes in a hidden field. There is no "are you sure?" step.'),
      S('ProductDeleteServlet', J + 'servlet/ProductDeleteServlet.java', { from: 'protected void doPost', block: true },
        'Deletes the product, then <b>redirects</b> to <code>/products</code>. This is Post/Redirect/Get: the browser ends up on a GET page, so pressing F5 reloads the list instead of sending the delete again. This servlet has no JSP of its own.'),
      S('ProductDAO.delete', J + 'dao/ProductDAO.java', { from: 'public int delete(int id)', block: true },
        'Returns how many rows were deleted (1 or 0). Old orders are not affected: they hold their own copy of the name and price, and <code>orders.product_id</code> has no foreign key.'),
    ],
  },
  {
    id: 'productAdd', title: 'Add a product', side: 'admin', url: '/productAdd', nodes: ['product', 'category'],
    summary: 'A form with validation. Mistakes show the form again with every message and the typed values. Valid input is saved, and the browser is redirected to the list.',
    steps: [
      adminLink('productAdd'),
      S('doGet shows the form', J + 'servlet/ProductAddServlet.java', { from: 'protected void doGet', block: true },
        'GET just shows the empty form, using the shared helper below.'),
      S('showForm: a private helper', J + 'servlet/ProductAddServlet.java', { from: 'private void showForm', block: true },
        'Used by <code>doGet</code> and by <code>doPost</code> when there are errors, because both need the category dropdown filled. <code>private</code> means only this class can use it, and it avoids writing the same code twice.'),
      categoryStep,
      S('productAdd.jsp', W + 'productAdd.jsp', { from: '<c:forEach var="error"', to: '</form>' },
        'All errors are shown in red above the form. <code>value="${name}"</code> etc. put back what the user typed after a mistake (they are empty on the first visit). <code>selected</code> keeps the chosen category.'),
      S('doPost: check, save, redirect', J + 'servlet/ProductAddServlet.java', { from: 'protected void doPost', block: true },
        'Every form value arrives as a <code>String</code>, even price and stock. The Validator returns a list of messages. If the list is not empty, the form is shown again with the values. If it is empty, <code>parseInt</code> is safe, a <code>Product</code> with id 0 is built and inserted, and the browser is <b>redirected</b> to the list (Post/Redirect/Get).'),
      S('Validator.validateProduct', J + 'util/Validator.java', { from: 'public static List<String> validateProduct', block: true },
        'Checks each field and collects the messages. Thanks to <code>else if</code>, an empty price only gets "required", not also "must be a number". It uses <code>isNumberAtLeast</code> with min 0.'),
      isNumberStep,
      S('The Product constructor', J + 'model/Product.java', { from: 'public Product(int id', block: true },
        'id 0 means "not decided yet": MySQL\'s <code>AUTO_INCREMENT</code> picks the real id.'),
      S('ProductDAO.insert', J + 'dao/ProductDAO.java', { from: 'public int insert(Product product)', block: true },
        'An <code>INSERT</code> without the id column. The four <code>?</code> are filled from the Product\'s getters.'),
      S('The product table', SQL, { from: 'CREATE TABLE product', to: ');' },
        '<code>FOREIGN KEY (category_id) REFERENCES category(id)</code>: MySQL refuses a product whose category does not exist.'),
    ],
  },
  {
    id: 'orderList', title: 'Order list', side: 'admin', url: '/orders', nodes: ['orders', 'users'],
    summary: 'Every customer\'s orders, newest first, with the customer\'s name.',
    steps: [
      adminLink('orders'),
      S('OrderListServlet', J + 'servlet/OrderListServlet.java', { from: 'protected void doGet', block: true },
        'One DAO call, one attribute, one forward.'),
      S('OrderDAO.findAll: JOIN users', J + 'dao/OrderDAO.java', { from: 'public List<Order> findAll()', block: true },
        '<code>orders</code> only stores <code>user_id</code>, so it is JOINed with <code>users</code> to get the name. <code>o.*</code> = every column of orders, and <code>u.name AS user_name</code> is the extra one. <code>userName</code> is not an orders column, so it is set separately after <code>toOrder</code>.'),
      S('toOrder: row → Order', J + 'dao/OrderDAO.java', { from: 'private Order toOrder', block: true },
        'A shared helper used by both <code>findAll</code> and <code>findByUserId</code>. <code>ordered_at</code> is read as a String (for example "2026-10-01 10:15:00").'),
      orderGettersStep,
      S('orderList.jsp', W + 'orderList.jsp', { from: '<c:if test="${empty orderList}">', to: '</table>', plus: 1 },
        '<code>${o.amount}</code> and <code>${o.total}</code> call the calculated getters, and <code>${o.userName}</code> comes from the JOIN.'),
    ],
  },
  {
    id: 'sales', title: 'Sales report', side: 'admin', url: '/sales', nodes: ['orders', 'category'],
    summary: 'Three SQL aggregate queries: total sales, sales by product and sales by category. Delivery fees are not counted.',
    steps: [
      adminLink('sales'),
      S('SalesServlet', J + 'servlet/SalesServlet.java', { from: 'protected void doGet', block: true },
        'One DAO, three queries, three attributes for the JSP.'),
      S('OrderDAO.sumAll', J + 'dao/OrderDAO.java', { from: 'public int sumAll()', block: true },
        '<code>SUM(price * quantity)</code> adds up every order. With no orders, SUM returns NULL, and <code>COALESCE(…, 0)</code> turns that into 0. An aggregate query always returns exactly one row, so one <code>rs.next()</code> is enough.'),
      S('OrderDAO.sumByProduct: GROUP BY', J + 'dao/OrderDAO.java', { from: 'public List<Sales> sumByProduct()', block: true },
        '<code>GROUP BY product_name</code> makes one row per product, and <code>SUM</code> adds up the rows in each group. It uses the <b>copied</b> name in orders, so deleted products still appear.'),
      S('OrderDAO.sumByCategory: GROUP BY + JOIN', J + 'dao/OrderDAO.java', { from: 'public List<Sales> sumByCategory()', block: true },
        'The same idea per category. <code>category</code> is JOINed to turn <code>category_id</code> into a name.'),
      S('toSalesList: one helper for both', J + 'dao/OrderDAO.java', { from: 'private List<Sales> toSalesList', block: true },
        'Both GROUP BY queries rename their columns to <code>name</code>, <code>quantity</code> and <code>amount</code> with <code>AS</code>, so this one helper can read either result.'),
      S('The Sales model', J + 'model/Sales.java', { from: 'public class Sales {', to: 'this.amount = amount;', plus: 1 },
        'Not a database table: it holds one row of a GROUP BY result. <code>name</code> is a product name or a category name, depending on the query.'),
      S('sales.jsp', W + 'sales.jsp', { from: '<p>Total sales:', to: '</body>', plus: -1 },
        'Shows the total, then two tables made with <code>&lt;c:forEach&gt;</code>.'),
    ],
  },
  {
    id: 'infra', title: 'Startup & database connection', side: null, url: null, nodes: ['category', 'product', 'users', 'orders'],
    summary: 'What runs before any feature: Tomcat starts, finds the servlets by their annotations, and every DAO connects to MySQL through one class.',
    steps: [
      S('WebLauncher starts Tomcat', J + 'server/WebLauncher.java', { from: 'public static void main', block: true },
        'Starts an embedded Tomcat on port 8080 under <code>/shopapp</code>, points it at <code>src/main/webapp</code> (the JSPs and CSS) and <code>target/classes</code> (the compiled servlets), then waits. From then on, Tomcat calls the servlets\' <code>doGet</code>/<code>doPost</code>. Servlets have no <code>main</code>.'),
      S('@WebServlet maps a URL to a class', J + 'servlet/ProductListServlet.java', { from: '// @WebServlet("/products")', to: 'public class ProductListServlet' },
        'When Tomcat starts, it scans the classes for <code>@WebServlet</code>. A request for <code>/shopapp/products</code> then goes to this class. <code>extends HttpServlet</code> provides <code>doGet</code>/<code>doPost</code> to override.'),
      S('DBManager: where the database is', J + 'util/DBManager.java', { from: 'private static final String URL', to: 'private static final String USER' },
        'The JDBC URL reads as: MySQL on this machine, port 3306, database <code>shopdb</code>. These are the only places that know how to connect. (The password constant is deliberately not copied into this page.)'),
      S('DBManager.getConnection', J + 'util/DBManager.java', { from: 'public static Connection getConnection()', block: true },
        '<code>static</code> means every DAO calls <code>DBManager.getConnection()</code> without <code>new</code>. It loads the MySQL driver class (Tomcat may not register it by itself), wraps "jar missing" into an <code>SQLException</code> so callers handle only one error type, and opens a connection.'),
      S('The pattern in every DAO method', J + 'dao/ProductDAO.java', { from: '// Pattern used in every method:', to: '//   throws SQLException' },
        'Three rules used everywhere: <b>try-with-resources</b> closes the connection even after an error, <b><code>?</code> placeholders</b> prevent SQL injection, and DAOs <b>throw</b> <code>SQLException</code> so the servlet decides what to do.'),
      S('Main: testing DAOs in the console', J + 'main/Main.java', { from: 'ProductDAO productDAO = new ProductDAO();', to: 'System.out.println(p1 == null' },
        'The lesson rule: after writing a DAO method, call it from <code>Main</code> to check it before building any page. No Tomcat is needed.'),
    ],
  },
];

// ---------- "In simple words": one plain-language note per step title (no jargon) ----------
// Picture the app as a shop: the JSP is the shop window, the servlet is the shop worker,
// the DAO is the storeroom clerk, and the database is the storeroom.
const SIMPLE = {
  // Browse, search & sort
  'The search form': 'This is the search bar at the top of the shop. You type a word, pick a category and choose an order, and all three are sent together when you press a button.',
  'ShopServlet reads the conditions': 'The shop worker reads what you asked for. If you asked for nothing yet (first visit), it uses "show everything". Then it fetches the products and hands them to the page.',
  'The shared SELECT with a JOIN': 'The product list only has a category number, like "1". This line also looks up the category name, like "PC", so the page can show words instead of numbers.',
  'ProductDAO.search builds the SQL': 'This writes the question for the database, one piece at a time: "only products in stock", "whose name contains this word", "only this category", "sorted this way". The sort choice is picked from a fixed list, so nobody can sneak in their own commands.',
  'Rows become Product objects': 'The database answers with a table of rows. This goes through the rows one by one and turns each one into a "Product" that the rest of the program understands.',
  'The Product model': 'A Product is just a box that holds one product\'s details: id, name, price, stock and category.',
  'CategoryDAO.findAll: the dropdown data': 'Gets the list of all categories (PC, Book, Food, Clothes) to fill the category dropdown.',
  'shop.jsp draws the results': 'The page shows "N products found", then either "no products" or a table with one row per product, each with a Detail link.',
  // View a product
  'The Detail link carries the id': 'Each Detail link remembers which product it belongs to by putting its number in the address, like "?id=3".',
  'ShopDetailServlet': 'The worker reads the product number from the address and looks it up. If the product doesn\'t exist, it sends you back to the shop. If it does, it shows the product page.',
  'ProductDAO.findById': 'Asks the database for the one product with this number. If there is none, it answers "nothing found".',
  'shopDetail.jsp': 'Shows one product\'s name, category, price and stock, plus an Order button.',
  // Place an order
  'Order button → GET /order?id=…': 'Pressing Order opens the order page and tells it which product you want.',
  'doGet prepares the form': 'Before showing the order form, the worker looks up the product and gets the list of delivery choices for the dropdown.',
  'The list of delivery methods': 'Makes the list of delivery options: Standard and Express. They are different kinds of delivery, but both fit in the same list because both are "a delivery".',
  'The order form': 'The form where you type your name, password and quantity and choose a delivery. If you made a mistake, your answers are filled back in for you (except the password).',
  '① Read the form, load the product again': 'The worker reads what you typed. It looks up the product\'s price again itself instead of trusting the page, so nobody can change the price by tricking the browser.',
  '②–④ Collect every error': 'The worker checks everything (quantity, name/password, delivery) and writes every problem on one list, so you see all your mistakes at once instead of one at a time.',
  'Validator.isNumberAtLeast': 'A small checker: "Is this really a number, and is it big enough?" If someone types letters, it says no instead of crashing.',
  'Validator.validateOrder': 'Checks the quantity is a number of 1 or more. If not, it adds a message to the problem list.',
  'UserDAO checks name + password': 'Asks the database: "Is there a person with this name and this password?" The answer is that person (with their role), or nobody.',
  'findDelivery: name → object': 'The form only sends the word "Standard" or "Express". This finds the matching delivery option for that word.',
  '⑤ Errors → show the form again': 'If the problem list isn\'t empty, the worker shows the form again with the messages and stops. Nothing is saved.',
  '⑥ Calculate the fee (polymorphism)': 'Works out the price (price × quantity) and asks the chosen delivery "how much do you cost?". Each delivery type knows its own answer, so the worker doesn\'t need to know the rules itself.',
  '⑦ Build and save the Order': 'Writes the order down, including a copy of the product name and price as they are right now, and saves it. If the price changes later, the old order still shows what you paid.',
  'The Order constructor': 'Creates a new order "box" and fills in every detail of the order.',
  'Calculated getters on Order': 'Amount and total are not saved anywhere. They are worked out every time you ask: amount = price × quantity, total = amount + delivery fee.',
  'OrderDAO.insert': 'Adds the new order as a new row in the orders table in the database.',
  'The orders table': 'This is how the orders table is set up in the database. The database writes the date and time by itself when an order is saved.',
  '⑧–⑩ Reduce stock, load history, show the receipt': 'After saving, the worker lowers the stock, gets your past orders, and shows the "Thank you" page with your receipt and history.',
  'ProductDAO.reduceStock': 'Takes the ordered amount away from the product\'s stock. (It doesn\'t check whether there is enough, so stock can go below zero.)',
  'OrderDAO.findByUserId': 'Gets all orders by this one customer, newest first.',
  'orderDone.jsp: receipt + history': 'The "Thank you" page: a receipt for this order on top and your order history below.',
  // Delivery fees
  'Delivery: the abstract parent': 'A general idea of "a delivery": every delivery has a name and can tell you its fee. It doesn\'t say how much; each real delivery type decides that.',
  'StandardDelivery': 'Standard delivery: costs 5000, but it\'s free if you spend 50000 or more.',
  'ExpressDelivery': 'Express delivery: always costs 10000.',
  'The dropdown': 'The delivery dropdown on the order form, with one choice for each delivery type in the list.',
  'Testing it without a server': 'A quick test you can run on its own: it asks each delivery type for its fee and prints the answers.',
  // Admin login
  'The Admin Login link': 'The "Admin Login" link at the bottom of the shop. It opens the login page.',
  'LoginServlet.doGet': 'Just shows the empty login form.',
  'login.jsp': 'The login form: name, password and a Login button. If the last try was wrong, an error message appears above it.',
  'LoginServlet.doPost': 'Checks the name and password. If they\'re right and the person is an admin, it opens the admin menu. Otherwise it shows "The name or password is wrong" and doesn\'t say which part was wrong.',
  'The users table': 'How the users table is set up: every user has a unique name, a password and a role (admin or customer).',
  'The User model': 'A User is a box that holds one person\'s id, name, password and role.',
  // Admin menu
  'AdminMenuServlet': 'Just shows the admin menu page. It doesn\'t need any data.',
  'adminMenu.jsp': 'The admin menu: four links to the admin pages, and "Logout", which goes back to the shop.',
  // Product list
  'Admin menu link → /products': 'The "Product List" link in the admin menu.',
  'ProductListServlet: the basic MVC flow': 'The usual 3 steps: get the data, hand it to the page, show the page. Almost every worker in this app does the same thing.',
  'ProductDAO.findAll': 'Gets every product, even the ones that are sold out, because the admin needs to see everything.',
  'productList.jsp': 'Shows "no products", or a table of all products with a Detail link on each row.',
  // Product detail & delete
  'The Detail link': 'The Detail link on each product row. It puts the product\'s number in the address.',
  'ProductDetailServlet: forward vs redirect': 'If the product exists, the worker shows its page. If not, it tells the browser to go back to the list. "Forward" = the worker shows a page directly; "redirect" = the worker tells your browser to go to another address.',
  'productDetail.jsp and the Delete form': 'Shows the product\'s details and a Delete button. The button is part of a form (not a plain link) because it changes data.',
  'ProductDeleteServlet': 'Deletes the product, then sends you back to the list. Sending you away afterwards means refreshing the page won\'t try to delete it again.',
  'ProductDAO.delete': 'Removes the product from the database. Old orders are not affected, because they kept their own copy of the name and price.',
  // Add product
  'Admin menu link → /productAdd': 'The "Add Product" link in the admin menu.',
  'doGet shows the form': 'Just shows the empty "Add Product" form.',
  'showForm: a private helper': 'A small helper that fills the category dropdown and shows the form. It\'s used in two places, so it\'s written once.',
  'productAdd.jsp': 'The Add Product form: name, category, price and stock. If something was wrong, the messages appear at the top and your answers stay filled in.',
  'doPost: check, save, redirect': 'Reads the form and checks it. If anything is wrong, it shows the form again. If everything is fine, it saves the new product and goes to the product list.',
  'Validator.validateProduct': 'Checks the new product: the name must not be empty, and price and stock must be numbers of 0 or more. It makes a list of every problem.',
  'The Product constructor': 'Creates a new product box. The id is 0 for now; the database gives it a real number when it\'s saved.',
  'ProductDAO.insert': 'Adds the new product as a new row in the product table.',
  'The product table': 'How the product table is set up. Each product must belong to a category that really exists.',
  // Order list
  'Admin menu link → /orders': 'The "Order List" link in the admin menu.',
  'OrderListServlet': 'Gets all orders and shows them on the page.',
  'OrderDAO.findAll: JOIN users': 'Gets every order, newest first. Orders only store the customer\'s number, so this also looks up the customer\'s name.',
  'toOrder: row → Order': 'Turns one row from the database into an Order box. Used by both order lists, so it\'s written once.',
  'orderList.jsp': 'Shows "no orders", or a table of every order with the customer, product, amounts and delivery.',
  // Sales report
  'Admin menu link → /sales': 'The "Sales Report" link in the admin menu.',
  'SalesServlet': 'Asks for three numbers (total sales, sales per product, sales per category) and shows them on one page.',
  'OrderDAO.sumAll': 'Adds up price × quantity for every order. If there are no orders, the answer is 0. Delivery fees are not counted.',
  'OrderDAO.sumByProduct: GROUP BY': 'Puts orders into piles, one pile per product, and adds up each pile: how many were sold and for how much.',
  'OrderDAO.sumByCategory: GROUP BY + JOIN': 'The same as above, but one pile per category (PC, Book, …).',
  'toSalesList: one helper for both': 'A small helper that reads either sales result into a list, so the same code isn\'t written twice.',
  'The Sales model': 'A box for one line of the report: a name, how many were sold and how much money they made.',
  'sales.jsp': 'The report page: the total at the top, then a table by product and a table by category.',
  // Startup & database
  'WebLauncher starts Tomcat': 'Pressing Run on this starts the web server on your computer, so you can open the shop in your browser.',
  '@WebServlet maps a URL to a class': 'This label tells the server which address belongs to which worker: "/products" goes to ProductListServlet.',
  'DBManager: where the database is': 'The database\'s address: MySQL on this computer, a database named shopdb.',
  'DBManager.getConnection': 'Opens a connection to the database. Every part of the app that needs data comes here first.',
  'The pattern in every DAO method': 'Three habits used every time the app talks to the database: always close the connection, never paste user text straight into a database command, and let the worker deal with errors.',
  'Main: testing DAOs in the console': 'A test you can run without the website: it asks the database for products and prints the answers, to check that everything works.',
};

// ---------- build ----------
const cache = {};
const linesOf = file => cache[file] ??= readFileSync(join(ROOT, file), 'utf8').split(/\r?\n/);
function find(lines, text, start, file) {
  for (let i = start; i < lines.length; i++) if (lines[i].includes(text)) return i;
  throw new Error(`${file}: can't find "${text}" (after line ${start + 1}). Update the anchor in build-features.mjs.`);
}
function blockEnd(lines, s, file) {
  let depth = 0, opened = false;
  for (let i = s; i < lines.length; i++) {
    for (const ch of lines[i]) {
      if (ch === '{') { depth++; opened = true; }
      else if (ch === '}') depth--;
    }
    if (opened && depth === 0) return i;
  }
  throw new Error(`${file}: block starting at line ${s + 1} never closes`);
}
function slice(step) {
  const lines = linesOf(step.file);
  const s = find(lines, step.from, step.after ? find(lines, step.after, 0, step.file) : 0, step.file);
  const e = step.block ? blockEnd(lines, s, step.file)
          : step.to ? find(lines, step.to, s, step.file) + (step.plus || 0) : s;
  const code = lines.slice(s, e + 1).join('\n');
  if (/PASSWORD\s*=/.test(code)) throw new Error(`${step.file}: snippet would include the DB password`);
  const simple = SIMPLE[step.title];
  if (!simple) throw new Error(`No "in simple words" text for step "${step.title}". Add it to SIMPLE.`);
  return { title: step.title, file: step.file, start: s + 1, end: e + 1, code, text: step.text, simple };
}
const nodeFor = file => {
  const name = basename(file);
  if (name.endsWith('.jsp')) return name;
  if (/Delivery\.java$/.test(name)) return 'Delivery';
  return name.replace(/\.java$/, '');
};

const out = FEATURES.map(f => {
  const steps = f.steps.map(slice);
  const files = [...new Set(steps.map(s => s.file))];
  const nodes = [...new Set([...files.filter(x => !x.endsWith('.sql')).map(nodeFor), ...f.nodes])];
  return { id: f.id, title: f.title, side: f.side, url: f.url, summary: f.summary, files, nodes, steps };
});
console.assert(new Set(out.map(f => f.id)).size === out.length, 'duplicate feature id');

writeFileSync(join(ROOT, 'docs/features-data.js'),
  '// GENERATED by docs/build-features.mjs from the source files. Do not edit; re-run: node docs/build-features.mjs\n'
  + 'window.FEATURES = ' + JSON.stringify(out, null, 1) + ';\n');
console.log(`features-data.js: ${out.length} features, ${out.reduce((n, f) => n + f.steps.length, 0)} steps`);
