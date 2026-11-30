# OOP, SOLID, and design patterns in Java

A practical study collection using **Java 17+**, standard JDK classes, and examples from checkout, payments, notifications, and order processing. No Maven, Spring, or external dependencies required.

| Read | What you will learn |
| --- | --- |
| [1. Object-oriented programming](01-OOP.md) | Classes, objects, encapsulation, abstraction, inheritance, polymorphism, relationships, composition, and immutability |
| [2. SOLID principles](02-SOLID.md) | All five principles, problematic designs, improvements, and tradeoffs |
| [3. Important design patterns](03-DESIGN-PATTERNS.md) | 16 patterns, Java examples, selection criteria, and common mistakes |
| [4. Practice and interview questions](04-PRACTICE.md) | Comparisons, design exercises, and an end-to-end checkout discussion |

## Run the examples

From this directory:

```sh
mkdir -p out
javac --release 17 -Xlint:all -d out examples/*.java
java -ea -cp out OopDemo
java -ea -cp out SolidDemo
java -ea -cp out PatternsDemo
```

Each demo prints its behavior and checks representative outcomes with explicit checks that throw on failure. `PatternsDemo` runs all 16 patterns. Generated classes stay in `out/`, which is ignored locally.

## How the concepts fit together

- **OOP** provides language mechanisms for modeling state and behavior.
- **SOLID** helps decide how responsibilities and dependencies should be organized.
- **Patterns** are named approaches to recurring design problems, with costs as well as benefits.

For example, an encapsulated `Order` protects its state; a checkout service depending on a `PaymentGateway` follows dependency inversion; interchangeable gateway implementations use Strategy. Do not add a pattern just to use its name. Start with the simplest design that handles the actual variation.

## Study order

1. Run `OopDemo`; identify which operations protect an invariant.
2. Read the SOLID before/after examples; explain the reason for each boundary.
3. Study Strategy, Factory Method, Builder, Adapter, Decorator, and Observer first.
4. Continue with State, Command, Chain of Responsibility, Template Method, Composite, Facade, Proxy, Abstract Factory, Prototype, and Singleton.
5. Work through the exercises without looking at the suggested designs.

Snippets in the guides show the relevant nested types from the runnable source; imports and surrounding demo classes are omitted. Follow each source link for the complete compilable example.
