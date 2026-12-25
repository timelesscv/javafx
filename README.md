# SmartStock — Inventory & Sales Management

A beginner-friendly Java Swing desktop application. It uses plain Java source files and CSV files.

## Requirements
- JDK 17 or newer (built using Jdk 25)
- VS Code or another Java IDE

## Run in VS Code
1. Open the `SmartStock` folder in VS Code.
2. Make sure the Java Extension Pack is installed.
3. Open `src/Main.java`.
4. Click **Run** above the `main` method.

You can also compile from the SmartStock folder:

```powershell
javac -d out src\model\*.java src\service\*.java src\gui\*.java src\Main.java
java -cp out Main
```

## Features
- Dashboard: product count, completed sales, revenue, and product table.
- Products: add a product with category, price, and starting quantity.
- Inventory: increase or decrease stock by product ID.
- Sales: add products to a cart, check stock, calculate 15% tax, complete sale, and deduct stock.
- CSV persistence: product changes are saved to `data/products.csv`; sales are appended to `data/sales.csv`.

## Default data
On first run, the app creates 25 sample products: five in each of five categories.


## OOP concepts demonstrated
- Encapsulation: private fields and public getters/setters.
- Inheritance: five category classes extend `Product`.
- Polymorphism: category-specific objects are stored and handled as `Product`.
- Composition: a `Sale` contains multiple `SaleItem` objects.
- ArrayList: stores products, sales, and cart items.
- File handling: reads and writes CSV files.

## Important notes for the team
- Run the app from the project root folder so the relative `data/` paths work.
- CSV is plain text. Close the app before manually editing the files.
- This is a learning/reference implementation. Review and understand every class before using it as your own submission.
- The sales CSV keeps a permanent record. The dashboard revenue reads saved totals when the app starts.
