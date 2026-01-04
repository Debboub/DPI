# Design Patterns Injection Library

[![Maven Central](https://img.shields.io/maven-central/v/com.example.patterns/design-patterns-injection)](https://repo1.maven.org/maven2/com/example/patterns/design-patterns-injection/)  
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](https://opensource.org/licenses/MIT)  
[![Java](https://img.shields.io/badge/java-8%2B-orange)](https://www.oracle.com/java/)

## Description
**Design Patterns Injection** is a Java library that facilitates the injection and dynamic use of **design patterns** using **annotations**.  
It allows easy integration of:
- Adapter Pattern
- Strategy Pattern
- Singleton Pattern

## Installation

### With Maven
Add this dependency to your `pom.xml`:
```xml
<dependency>
    <groupId>com.example.patterns</groupId>
    <artifactId>design-patterns-injection</artifactId>
    <version>1.0.0</version>
</dependency>
```

---

## How to use it?

### Adapter Pattern
Transforms an existing class into a target interface **without modifying its code**.

#### Defining a target interface and a source class
```java
public interface PaymentProcessor {
    void processPayment(double amount);
}

public class PayPal {
    public void sendMoney(double amount) {
        System.out.println("PayPal payment of " + amount + "€");
    }
}
```

#### Creating an adapter with the `@Adapter` annotation
```java
@Adapter(target = PaymentProcessor.class, sources = {PayPal.class}, mappings = {"processPayment:sendMoney"})
public class PaymentAdapter {}
```

#### Injecting and using the adapter
```java
AdapterInjector.init("com.example");  // Scan the package and create adapters
PaymentProcessor processor = AdapterInjector.getAdapter(PaymentProcessor.class);
processor.processPayment(100.0);  // Executes sendMoney() from PayPal
```

---

### Strategy Pattern
Allows **dynamic switching** of execution strategies at runtime.

#### Defining an interface and its strategies
```java
public interface Compression {
    void compress(String file);
}

@Strategy(value = "zip", target = Compression.class)
public class ZipCompression implements Compression {
    public void compress(String file) {
        System.out.println("ZIP compression: " + file);
    }
}
```

#### Injecting and using a strategy
```java
Compression strategy = StrategyInjector.getStrategy("zip", Compression.class);
strategy.compress("document.txt");
```

---

### Singleton Pattern
Ensures that a class has **only one instance** globally accessible.

#### Declaring a singleton with `@Singleton`
```java
@Singleton
public class DatabaseConnection {
    private DatabaseConnection() {
        System.out.println("Connecting to the database...");
    }
}
```

#### Retrieving the unique instance
```java
DatabaseConnection db1 = SingletonInjector.getInstance(DatabaseConnection.class);
DatabaseConnection db2 = SingletonInjector.getInstance(DatabaseConnection.class);
System.out.println(db1 == db2);  // true
```

---

## Development
### Prerequisites
- Java 8+
- Maven
- IntelliJ IDEA or any other Java IDE

### Clone the project
```sh
git clone https://github.com/yourusername/design-patterns-injection.git
cd design-patterns-injection
mvn install
```

### Compile and generate the JAR
```sh
mvn clean package
```
The JAR file is generated in `target/design-patterns-injection-1.0.0.jar`.

---

## License
This project is under **MIT License**. [View the license](https://opensource.org/licenses/MIT).

---

## Contact
Dr. Debboub Soumeya  
[debboub.soumeya@example.com](mailto:youremail@example.com)  
[GitHub](https://github.com/Debboub/design-patterns-injection)

