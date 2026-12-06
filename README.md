# ***Основи на Unit тестването и въведение в Maven***

## Въведение

В това repository може да откриете материали от курса **„Автоматизирано тестване на уеб приложения с Java“**. 
Документът представлява практическо ръководство, чиято цел е да въведе основните концепции на Unit тестването
и тяхното приложение в реални Java проекти. Материалите комбинират теория, примери с код и добри практики
за създаване на надеждни и лесни за поддръжка автоматизирани тестове.

В съдържанието са разгледани ключови понятия като System Under Test (SUT), структурата на Unit тестовете
и разликите между Unit и Integration тестове, както и кога е подходящо използването на всеки от тези подходи.
Представено е въведение в Maven, включващо структура на проекта, управление на зависимости и основни елементи
на **`pom.xml`**.

### Съдържание:

- [System Under Test (SUT)](#-какво-е-system-under-test-sut-)
- [Структура на Unit тест](#-структура-на-unit-тест)
- [Unit vs Integration тестове](#-unit-vs-integration)
- [Структура на Maven проект](#-структурата-на-eдин-maven-проект)
- [Maven конфигурация и структура на `pom.xml`](#-maven-конфигурация)
- [JUnit 5](#-junit-5)
  - **[Анотации](#junit-5-annotations)**
  	- **[1. `@Test`](#junit-5-test)**
  	- **[2. `@DisplayName`](#junit-5-display-name)**
  	- **[3. `@TestInstance`](#junit-5-test-instance)**
  	- **[4. `@BeforeAll`](#junit-5-before-all)**
  	- **[5. `@BeforeEach`](#junit-5-before-each)**
  	- **[6. `@AfterEach`](#junit-5-after-each)**
  	- **[7. `@AfterAll`](#junit-5-after-all)**
  	- **[8. `@ParameterizedTest`](#junit-5-param-test)**
     - **[9. `@Nested`](#junit-5-nested)**
- [Изпълнение на JUnit тест](#-изпълнение-на-junit-тест)

---

## 1. Какво е System Under Test (SUT) ? 

**System Under Test** е обектът, класът или компонентът, който е директен фокус на даден тест, 
с други думи – това е отговорът на въпроса „какво точно тестваме“. Всеки тест трябва да има ясно дефиниран SUT, 
тъй като това улеснява разбирането на целта на теста и позволява по-лесно категоризиране на тестовете
според тяхното ниво – тестове на метод, клас, компонент или цяла система.

 - Накратко трябва да си отговорим на въпроса **„Какво точно тестваме“**?

>Например, ако имаме тестов клас `UserTest.java`, неговият System Under Test ще
>бъде класът `User.java`, тъй като именно неговото поведение се проверява в тестовете. 


## 2. Структура на Unit тест 
Най-често използваната и препоръчителна структура за писане на Unit тестове е т.нар. 
**3A (Arrange–Act–Assert)**. Тя разделя теста на ясно разграничени стъпки, което 
прави кода по-четим, по-разбираем и по-лесен за поддръжка.

### **The 3A структура**

#### 1. **`Arrange`**: 
Подготвяне на всички необходими тестови данни, обекти и зависимости, които ще бъдат използвани в теста.
#### 2. **`Act`**: 
Извършване на действието/процеса, който ще се тества.
#### 3. **`Assert`**:
Проверка дали полученият резултат отговаря на очакванията и дали поведението на System Under Test е коректно.

```java
@Test
void shouldAddTwoNumbers() {
  // Arrange
  Calculator calculator = new Calculator();
  int a = 5;
  int b = 3;

  // Act
  int result = calculator.add(a, b);

  // Assert
  assertEquals(8, result);
}
```

## 3. Unit vs Integration

| Unit     | Integration       |
|--------------------|----------------|
| Тест за един клас в изолация | Тестване на взаимодействието между много класове |
| Проверка на алгоритми, помощни функции или методи на класове | Уверяване, че комуникацията между услуги, API-та или слоеве е правилна  |
| Използва mock обекти, stub-ове или фалшиви данни | Може да използва реални или частично симулирани данни и процеси |
| Бързи          | Бавни          |

## 4. Maven проект

Maven е инструмент за управление на проекти и изграждане на софтуер, който се използва най-често за Java проекти.
Използва декларативен стил на описание на проектите в файл наречен pom.xml (от Project Object Model)

### 4.1. Основни функции на Maven:

### Артефакти
Артефакт е изходен файл, създаден в процеса на изграждане (build) на софтуерен проект. Това обикновено е:
- .jar (Java Archive) файл
- .war (Web Application Archive) файл

В Maven, всеки проект се описва чрез уникална комбинация от 3 ключови параметъра,
които заедно дефинират "артефакта" – т.е. какво ще бъде създадено и как ще бъде разпознавано от други проекти и инструменти::
#### 1. `groupId` – Идентификатор на организацията или проекта

- Уникално име, което често следва домейн-обратно-назоваване (например: `org.springframework.boot`, `com.google.guava`, `bg.uni.fmi`)
- Представлява организацията, екипа или автора на проекта
- Помага за разграничаване на вашия проект от други

🔹 **Аналогия**: Името на фирмата или организацията

#### 2. `artifactId` – Име на артефакта (модула, библиотеката или проекта)

- Името на самия артефакт (например: `spring-boot-starter-web`, `guava`, `hangman`)
- Това е името на `.jar`, `.war` или друг файл, който Maven ще генерира
- Уникално в рамките на даден `groupId`

🔹 **Аналогия**: Името на конкретния продукт или проект

#### 3. `version` – Версия на артефакта

- Определя коя версия на артефакта използваме или създаваме (например: `1.0.0`, `3.2.5`, `1.0.0-SNAPSHOT`)
- Версиите помагат за проследяване на промените и поддръжка на различни зависимости

🔸 `-SNAPSHOT` означава, че това е текуща версия в разработка
🔹 **Аналогия**: Версия на продукта – "v1.0", "beta", "final"

---- 

### 4.2. Управление на зависимостите

Повечето проекти използват външни библиотеки, било то за нуждите на компилацията, тестването или по време на изпълнението (run-time).
Тези библиотеки се наричат в Maven зависимости (dependencies). Те се описват в pom.xml-a и изглеждат така.
Maven автоматично изтегля и управлява външни библиотеки и зависимости
(като Spring, JUnit, H2, Hibernate и т.н.), които са необходими за проекта,
от централното Maven хранилище или от други източници.

### 4.3. Как работи Maven:

#### `* Project File (pom.xml)`
Това е основният конфигурационен файл на Maven, който съдържа всички настройки на проекта, включително зависимости, плъгини.

#### `* Хранилища`
Maven изтегля зависимостите от хранилища (repositories), които могат да бъдат локални, централизирани или външни. The Maven Central Repository съдържа хиляди библиотеки и артефакти, които можете да използвате в проектите си.

#### `* Цели и фази`
Maven има набор от "цели" (goals), които определят какви задачи да изпълни по време на build. Тези цели са свързани в "фази" (phases), които изпълняват поредица от стъпки (като компилиране, тестове, packaging и т.н.).

---

### 4.4. Защо да използваме Maven?
- **Управление на зависимости**: Спестява време, като автоматично управлява библиотеките, от които се нуждае проектът.
- **Build Automation**: Улеснява изграждането, тестването и разгръщането на софтуера.
- **Мащабируемост**: Лесно е да се добавят нови зависимости и конфигурации за по-големи проекти.

Maven е изключително популярен в Java екосистемата и е основен инструмент в разработката на Java приложения,
особено за големи проекти или такива, които изискват сложна конфигурация и управление на зависимости.

### 4.5 Структурата на един Maven проект

#### 1. **`pom.xml`**
   - Основният конфигурационен файл за Maven. Съдържа метаинформация за проекта (име, версия и т.н.), зависимости, плъгини и настройки за изграждане.

#### 2. **`src/main/java`**
   - Директорията, която съдържа Java сорс кода на приложението.

#### 3. **`src/main/resources`**
   - Съдържа ресурси като конфигурационни файлове и други
   - Тези ресурси се копират в изходната директория (`target/classes`) по време на изграждането.
  
#### 4. **`src/test/java`**
   - Директория за класове, които съдържат тестовете за приложението (JUnit тестове).
   - Например `UserTest.java` може да съдържа тестове за класa `User.java`.

#### 5. **`src/test/resources`**
   - Съдържа ресурси, необходими при тестването, като тестови данни или конфигурационни файлове за тестове.

#### 6. **`target/`**
   - Създава се автоматично от Maven по време на т.нар build процес.
   - Съдържа компилирани `.class` файлове.
   - Например, `target/classes/` съдържа компилирани класове от `src/main/java`.

## * Maven Конфигурация

Конфигурационният файл `pom.xml` с коментари, обясняващи структурата му:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- Root елемент, който определя този файл като Maven POM -->
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">

    <!-- Версия на модела на POM -->
    <modelVersion>4.0.0</modelVersion>

    <!-- Group ID: Уникален идентификатор за проекта -->
    <groupId>pu.fmi</groupId>

    <!-- Artifact ID: Името на артефакта/проекта (например името на JAR файла) -->
    <artifactId>model-rent</artifactId>

    <!-- Version: Версия на артефакта/проекта. SNAPSHOT означава, че версията е в процес на разработка -->
    <version>1.0-SNAPSHOT</version>

    <!-- Name: Име на проекта (По избор) -->
    <name>ModelRent FMI</name>

    <properties>
        <!-- Версия на Java, с която се компилира и на която ще работи кодът (заменя source и target) -->
        <maven.compiler.release>17</maven.compiler.release>
        <!-- Кодиране на файловете, за да се четат правилно български букви -->
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <!-- Собствено свойство: версията на JUnit на едно място. Ползва се по-долу като ${junit.version} -->
        <junit.version>5.14.3</junit.version>
    </properties>

    <!-- Dependency Management: определя версиите на зависимостите, без да ги добавя към проекта -->
    <dependencyManagement>
        <dependencies>
            <!-- JUnit BOM (Bill of Materials): списък с подбрани съвместими версии на всички JUnit модули.
                 Така не пишем версия на всяка JUnit зависимост поотделно. -->
            <dependency>
                <groupId>org.junit</groupId>
                <artifactId>junit-bom</artifactId>
                <version>${junit.version}</version>
                <!-- type pom + scope import: внасяме списъка с версии от BOM-а -->
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <!-- Списък на зависимостите/библиотеките, които проектът изисква -->
    <dependencies>

        <!-- JUnit 5: пълният пакет за писане на unit тестове.
             junit-jupiter = API (@Test, @BeforeEach...) + engine (пуска тестовете)
             + params (@ParameterizedTest). Версията идва от BOM-а по-горе. -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <!-- scope test: библиотеката е нужна само за тестовете и не влиза в готовото приложение -->
            <scope>test</scope>
        </dependency>

    </dependencies>

    <!-- Build: настройки за изграждането на проекта -->
    <build>
        <plugins>
            <!-- Compiler plugin: компилира кода на проекта (src/main/java и src/test/java) -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.13.0</version>
            </plugin>

            <!-- Surefire plugin: намира и пуска тестовете при mvn test.
                 Отчетите се записват в target/surefire-reports. -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.5.4</version>
            </plugin>
        </plugins>
    </build>
</project>
```

## 5. JUnit

JUnit 6 е най-новата версия на библиотека за писане и изпълнение на тестове за Java проекти.
Тя позволява писане на unit тестове с анотации като `@Test`, `@BeforeEach`, `@AfterEach` и
`@ParameterizedTest`. JUnit 5 се състои от няколко модула, като основният за писане на
тестове е `junit-jupiter-api`. Тази библиотека е основна за тестване и се използва само
в тестовата фаза (`scope=test`).

<a id="junit-5-annotations"></a>
### Основни Анотации

<a id="junit-5-test"></a>
#### 1. `@Test`
Анотацията `@Test` се използва за означаване на методите, които са тестови случаи. Тестовите методи трябва да бъдат публични, да връщат `void` и да не приемат аргументи.

```java
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import account.User;

public class UserTest {

	@Test
	void testCreateUser() {
		User user = new User("Ivan", "Petrov", "ivan.petrov@email.com");
		assertEquals("Ivan", user.getFirstName());
		assertEquals("Petrov", user.getLastName());
	}
}
```
<a id="junit-5-display-name"></a>
#### 2. `@DisplayName` 
Анотацията @DisplayName позволява да зададете по-разбираемо име на тестовия метод, което да бъде показано в резултатите от тестовете.

<a id="junit-5-test-instance"></a>
#### 3. `@TestInstance` и жизнения цикъл на тест класа

##### Сравнение между стойностите, които може да приема анотацията @TestInstance

| **Характеристика**                   | **`Lifecycle.PER_METHOD` (по подразбиране)**                             | **`Lifecycle.PER_CLASS`**                                        |
|--------------------------------------|---------------------------------------------------------------|-------------------------------------------------------|
| **Създаване на инстанции**           | Създаване на нова инстанция на тестовия клас за всеки тест метод        | Създаване на една инстанция за всички тест методи              |
| **Изолация между тестовете**         | Пълна изолация – всяка инстанция е независима                 | Полетата и състоянието се споделят между тестовете   |
| **`@BeforeAll` и `@AfterAll`**       | Трябва да бъдат `static`         | Могат да бъдат нестатични |
| **Подходящо за**                     | Тестове, които трябва да бъдат изолирани и независими един от друг.      | Тестове, в които искате да има споделяне на състояние между различните тестове |
| **Използване на `@TestInstance`**    | Не е необходимо (по подразбиране)                     |Изрично добавяне на  `@TestInstance(Lifecycle.PER_CLASS)`. |

<a id="junit-5-before-all"></a>
#### 4. `@BeforeAll`:
* изпълнява се преди всички тестове в класа 
* инициализация на глобални ресурси, които са споделени между тестовете

<a id="junit-5-before-each"></a>
#### 5. `@BeforeEach`:
* изпълнява се преди всеки тест

<a id="junit-5-after-each"></a>
#### 6. `@AfterEach`: 
* изпълнява се след всеки тест
* използва се за освобождаване на ресурси

<a id="junit-5-after-all"></a>
#### 7. `@AfterAll`:
* изпълнява след всички тестове в класа

<a id="junit-5-param-test"></a>
#### 8. `@ParameterizedTest`:
Тази анотацията се използва за изпълнение на тест методи с различни входни данни. 
Това позволява един и същ тест да бъде изпълнен многократно с различни стойности, като по този начин може да се провери
поведението на SUT-a при различни сценаии

Начини за предаване на параметри на теста:

##### 8.1 `@ValueSource`:
- тестът ще бъде изпълнен (3 пъти) за всяка стойност
- подаване на масив от различен тип (string, int, double)

```java
@ParameterizedTest
@ValueSource(strings = { "0.95", "1.22", "5.51" })
void testAddExchangeRateFromParams(String exchangeRate) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(exchangeRate)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```

##### 8.2 `@MethodSource`:
- подаване на данните от static метод, като връща Stream, колекция или масив
- тест метода трябва да приеме същите параметри като типовете, каквито метод-източника връща

```java
@ParameterizedTest
@MethodSource("getParam")
void testAddExchangeRateFromMethod(String param) {
	storage.addExchangeRate(
			"TEST_FROM", 
			"TEST_TO", 
			new BigDecimal(param)
	);
		
	BigDecimal actualExchangeRate = storage.getExchangeRate("TEST_FROM", "TEST_TO");
	
	assertEquals(new BigDecimal(param), actualExchangeRate);
}

static Stream<String> getParam(){
	return Stream.of("0.95", "1.22", "5.51");
}
```

##### 8.3 `@CsvSource`:
Анотацията позволява да подавате тестови данни директно в анотацията в CSV (Comma-Separated Values) формат. 
Използва се за тестове с множество аргументи или различни сценарии.

```java
@ParameterizedTest
@CsvSource({
    "TEST_FROM,        	TEST_TO,	   1.1",
    "CURRENCY_CODE_1,   CURRENCY_CODE_2,   0.2",
    "TEST_TO,         	TEST_FROM, 	   0.9",
    "CURRENCY_CODE_2,   CURRENCY_CODE_1,   2.2",
})
void testAddExchangeRateFromParams(String currencyCodeFrom, String currencyCodeTo, String exchangeRate) {
	storage.addExchangeRate(
			currencyCodeFrom, 
			currencyCodeTo, 
			new BigDecimal(exchangeRate)
	);
	
	BigDecimal actualExchangeRate = storage.getExchangeRate(currencyCodeFrom, currencyCodeTo);
	
	assertEquals(new BigDecimal(exchangeRate), actualExchangeRate);
}
```
<a id="junit-5-nested"></a>
#### 9. `@Nested`
Създаване на вложени тестови класове, организирайки тестовете в йерархия

```java
public class CurrencyFactoryTest {
	
	@Nested
	class CurrencyEUROTest {
	
		@Test 
		void testCreateValidEuro() {
			Currency usd = CurrencyFactory.createEUR();
			assertEquals(usd.getSymbol(), "€");
			assertEquals(usd.getCode(), "EUR");
		}
		
	}
}
```

## * Изпълнение на JUnit тест
### Eclipse IDE: 

![3  How to run test - 1](https://github.com/user-attachments/assets/3f1dcce7-4d8f-41e7-8d4b-074e3695015c)

![4  How to run test 2](https://github.com/user-attachments/assets/92ccbe7d-04d1-4226-8cea-7c57521b0e39)

### IntelliJ IDEA: 

![4  How to run test Intelij](https://github.com/user-attachments/assets/2d19bcb5-9a9a-4495-aa35-a2e210770409)

