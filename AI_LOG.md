# AI LOG

Інструмент: Gemini CLI 0.72.0, модель gemini-3.5-flash-lite, автентифікація через Gemini API Key
(змінна середовища `GEMINI_API_KEY` лише для поточної сесії терміналу; вхід Sign in with Google
відхилено сервером: «This client is no longer supported for Gemini Code Assist for individuals»).
Запуск з кореня проєкту `lab3` (Trust folder). Правила агента — у `GEMINI.md`. Кожна роль
виконувалась в окремій сесії (після команди `/clear`), щоб агент не бачив результатів попередньої ролі.
Стартова точка — коміт `BEFORE_AI` (реалізація + 6 ручних тестів, `mvn clean test` зелений).

## 1. Code Review Agent

Prompt:
```
Проаналізуй @src/main/java як code reviewer.

Не змінюй жодних файлів.

Перевір:
1. чи справді FunList immutable;
2. чи Empty реалізований як один Singleton;
3. чи append не модифікує вхідні списки;
4. чи insertInOrder коректний для початку, середини і кінця;
5. чи sort зберігає всі елементи;
6. чи є ризики NullPointerException;
7. чи public API імена та відповідальності зрозумілі.

Поверни таблицю:
- проблема;
- файл/метод;
- чому це проблема;
- мінімальне виправлення;
- критичність: high/medium/low.

Не пропонуй косметичні зміни, якщо вони не впливають на читабельність або коректність.
```

Key findings:

Агент прочитав `FunList.java`, `Cons.java`, `Empty.java` і `FunListTest.java` та підтвердив усі
сім пунктів перевірки: `FunList` — sealed-клас із final-підкласами, поля `Cons` private final,
отже список immutable; `Empty` — коректний Singleton (`private static final INSTANCE`, private
конструктор, `instance()`); `append` не модифікує вхідні списки; `insertInOrder` коректний для
початку, середини і кінця; `sort` зберігає всі елементи разом із дублікатами; аргументи
перевіряються через `Objects.requireNonNull()`, тож непередбачуваних NPE немає; імена public API
зрозумілі. Зауваження:

| # | Проблема | Файл/метод | Чому це проблема | Мінімальне виправлення | Критичність |
|---|----------|------------|------------------|------------------------|-------------|
| 1 | Потенційний `StackOverflowError` на великих списках | `Cons.java` (`sort`, `append`, `insertInOrder`, `appendTo`) | Усі операції рекурсивні без хвостової оптимізації; на великих списках стек викликів переповнюється | Замінити рекурсію на ітеративні обходи (актуально лише для великих обсягів даних) | low |
| 2 | Потенційне порушення Singleton при десеріалізації | `Empty.java` | Якщо в майбутньому клас реалізує `Serializable`, десеріалізація створить дублікат екземпляра | Додати `private Object readResolve() { return INSTANCE; }` | low |

My decision:
- Accepted: №1 — частково. Погоджуюсь, що проблема реальна: перевірив вручну, на списку з
  50 000 елементів `toString()`, `append()` і `sort()` завершуються `StackOverflowError`.
  Логіку не змінюю, а обмеження документую в Javadoc класу `FunList` і в README (роль 3).
- Rejected: №2.

Reason:
- №1: рекурсивне визначення списку і сортування вставками через `insertInOrder()` прямо
  вимагає умова (частина A, пп. 4–6). Ітеративна реалізація змінила б саму модель, яку
  вивчає робота, а для навчальних розмірів списків обмеження неактуальне, тому достатньо
  чесно описати його в документації.
- №2: `Empty` (і `FunList` загалом) не реалізує `Serializable`, тому десеріалізація для нього
  неможлива, а `readResolve()` ніколи не буде викликаний — це мертвий код «на майбутнє».
  `GEMINI.md` вимагає невеликих змін, кожну з яких можна обґрунтувати; гіпотетичний сценарій
  такою підставою не є. Якщо колись список стане `Serializable`, `readResolve()` треба буде
  додати разом із цією зміною.

## 2. Test Agent

Prompt:
```
Працюй як Test Agent.

Проаналізуй @src/main/java та наявні тести в @src/test/java.

Заборонено змінювати production code.
Не видаляй і не послаблюй наявні тести.

Додай 4 нові JUnit-тести, які перевіряють випадки, що ще не покриті.
Обов'язково включи:
- append з Empty;
- insertInOrder на початок;
- insertInOrder у середину або кінець;
- sort для списку з повторюваними значеннями.

Після змін запусти `mvn test`.
Якщо тест падає, не підганяй тест під код. Спочатку поясни, чи це дефект реалізації або дефект тесту.
```

Files changed:
- `src/test/java/ua/edu/sumdu/reengineering/lab3/FunListTest.java` — додано 4 тести:
  - `appendWithEmpty` — `Empty.append(list)` повертає той самий об'єкт `list` (`assertSame`),
    `list.append(Empty)` дає `(1 2)`, `Empty.append(Empty)` — сам `Empty.instance()`;
  - `insertInOrderAtBeginning` — `(3 5 7)` + 1 → `(1 3 5 7)`, + 3 → `(3 3 5 7)`
    (рівне значення стає перед головою), вставка в порожній список → `(42)`;
  - `insertInOrderInMiddleOrEnd` — `(1 4 7)` + 5 → `(1 4 5 7)`, + 10 → `(1 4 7 10)`;
  - `sortWithDuplicates` — `(4 1 4 2 1)` → `(1 1 2 4 4)`, вихідний список не змінився.
- Production code не змінено: `git diff --stat` показав лише
  `FunListTest.java | 42 ++++++` (1 file changed, 42 insertions).
- Наявні 6 тестів не змінено.

Перед підтвердженням diff переглянуто вручну: очікувані значення в усіх `assertEquals`
перераховано самостійно, вони відповідають умові. Зміну застосовано через «Allow once»,
запуск `mvn test` агент виконав окремо після підтвердження.

Test result:
```
Tests run: 10, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

What I changed after manual review:
- Прибрав коментар `// ensure immutability` у `sortWithDuplicates`: назва тесту і друга
  перевірка `assertEquals("(4 1 4 2 1)", ...)` уже показують, що перевіряється незмінність.
- `appendWithEmpty` використовує `assertSame`, тобто перевіряє, що `Empty.append(other)`
  повертає саме `other`, а не копію. Залишив: це задокументований контракт
  (`@return сам список other` у Javadoc `Empty.append`).
- Назви тестів змістовні й не дублюють ручні тести (ручні перевіряли `append` двох
  непорожніх списків і `null`, агент — випадки з `Empty`, `insertInOrder` і `sort`).

## 3. Documentation Agent

Prompt:
```
Працюй як Documentation Agent.

Перевір Javadoc у @src/main/java та README.md.

Можна змінювати лише:
- Javadoc-коментарі;
- README.md.

Не змінюй логіку Java-коду і сигнатури методів.

Для кожного public API перевір:
- призначення;
- параметри;
- return;
- винятки;
- immutability / side effects, якщо це важливо.

Не документуй очевидне на кшталт "getter returns value".
Після змін запусти `mvn javadoc:javadoc`.
Якщо генерація має warnings або errors — виправ документацію.
```

Дії агента: спершу запустив `mvn javadoc:javadoc` (BUILD SUCCESS, без warnings), прочитав
`FunList.java`, `Cons.java`, `Empty.java`, `README.md` і, згідно з правилом `GEMINI.md`, перед
редагуванням описав план. Кожну зміну застосовано окремо через «Allow once» після перегляду diff.

Зміни агента, які я прийняв:
- `Empty.head()` і `Empty.tail()` — прибрано `@return не повертає значення` (метод завжди кидає
  виняток і нічого не повертає), `@throws` уточнено: «завжди, оскільки список порожній».
  Перед підтвердженням перевірив, що без `@return` javadoc не видає попередження.
- `README.md` — переписано: опис архітектури на sealed-класах, сигнатури public-методів з
  винятками, розділ про незмінюваність і повний приклад програми з `main`.
- Javadoc `FunList` і `Cons` агент залишив без змін: контракт (параметри, return, винятки,
  відсутність побічних ефектів) уже був описаний.

Після змін агент виконав `mvn javadoc:javadoc test`: Javadoc без warnings, 10 з 10 тестів пройшли.

What I changed after manual review:
- У README агент залишив шлях `target/site/apidocs/index.html`, хоча сам щойно запускав
  javadoc: maven-javadoc-plugin 3.12.0 генерує документацію в `target/reports/apidocs`.
  Шлях виправлено. Агент записав твердження, не звіривши його з фактичним результатом команди.
- У README не було обов'язкового розділу «AI-assisted workflow» і попередження, що AI-код
  перевіряється тестами та студентом (вимога п. 14 умови) — дописав.
- У прикладі README прибрав зайвий `import ua.edu.sumdu.reengineering.lab3.Empty;` —
  клас `Empty` у прикладі не використовується.
- Агент не задокументував обмеження рекурсивної реалізації, хоча за рішенням щодо
  зауваження №1 ролі 1 його треба було описати. Дописав абзац «Обмеження» в Javadoc класу
  `FunList` і розділ «Обмеження» в README.
- Відкрив `target/reports/apidocs/index.html` і переглянув сторінки `FunList`, `Cons`, `Empty`:
  опис, параметри, return і винятки відповідають фактичній поведінці коду.

Результат: `mvn javadoc:javadoc` — BUILD SUCCESS, без warnings і errors; `mvn clean test` — 10/10.

## 4. Verification Agent

Prompt:
```
Працюй як Verification Agent.

Не змінюй файли без окремого дозволу.

Виконай:
1. `mvn clean test`
2. `mvn javadoc:javadoc`
3. перевір структуру проєкту;
4. перевір, що в Git не потрапили target/, .env, ключі або секрети.

Поверни короткий verification report:
- build;
- tests;
- javadoc;
- repository hygiene;
- unresolved issues.

Не оголошуй роботу коректною, якщо хоча б одна команда завершилась з помилкою.
```

Хід перевірки: агент спершу запустив усі команди одним рядком
`mvn clean test && mvn javadoc:javadoc && git status`, але Windows PowerShell 5.1, який
використовує Gemini CLI, не підтримує оператор `&&` («The token '&&' is not a valid statement
separator in this version»), і жодна команда не виконалась. Агент не приховав збій і
перезапустив команди по одній: `mvn clean test`, `mvn javadoc:javadoc`, `git status`,
`git diff`, `git ls-files --others --exclude-standard`, а також пошук файлів
`**/*.{env,key,pem,secret,p12,jks}` і `.env` (нічого не знайдено). Усі команди лише читали
стан проєкту; змін файлів агент не пропонував.

Verification Report (відповідь агента):

- **Build:** `mvn clean test` completed successfully (BUILD SUCCESS).
- **Tests:** 10 tests run, 0 failures, 0 errors, 0 skipped (`FunListTest` passed).
- **Javadoc:** `mvn javadoc:javadoc` completed successfully (BUILD SUCCESS) with zero warnings or errors.
- **Repository Hygiene:**
  - Project structure is correct and adheres to Maven conventions.
  - `target/` and `.idea/` are properly excluded in `.gitignore`.
  - No `.env`, API keys, certificates, or secret files are present or tracked in Git.
- **Unresolved Issues:**
  - Recursive implementation limit: very large lists (tens of thousands of elements) may cause
    `StackOverflowError` (documented in Javadoc and README).

Мій висновок: звіт відповідає фактичному стану. Незакомічені на момент перевірки зміни
(`AI_LOG.md`, `README.md`, `Empty.java`, `FunList.java`) — результат ролі 3 і ручного review;
їх зафіксовано комітом `FINAL` після перевірки. Фінальні `mvn clean test` і `mvn javadoc:javadoc`
я виконав ще раз самостійно, без агента.

## Final reflection

1. **Яку корисну помилку або edge case знайшов AI?**
   Переповнення стеку на довгих списках. Мої тести використовували списки з 1–5 елементів
   і цього ніколи б не виявили; після зауваження я перевірив його вручну на 50 000 елементах.

2. **Де AI запропонував сумнівну або зайву зміну?**
   Додати `readResolve()` у `Empty`, щоб захистити Singleton від десеріалізації. Клас не
   реалізує `Serializable`, тож метод ніколи не викликатиметься: агент виправляв проблему,
   якої в коді немає, а є лише в гіпотетичному «майбутньому».

3. **Яку зміну я відхилив і чому?**
   `readResolve()`: це мертвий код, який не змінює поведінку і не перевіряється жодним тестом;
   `GEMINI.md` вимагає невеликих обґрунтованих змін. Також не став переписувати рекурсію на
   ітерацію (зауваження №1): рекурсивну модель вимагає умова, тому обмеження лише задокументовано.

4. **Чому зелені тести не є абсолютним доказом коректності?**
   Тести перевіряють лише вибрані приклади, а не всі можливі входи. Усі 10 тестів зелені,
   але код падає на списку з 50 000 елементів. Тест може помилятися так само, як код
   (особливо якщо його написав той самий AI, що й код), а тест, «підігнаний» під
   реалізацію, підтверджує поточну поведінку, а не вимоги.
