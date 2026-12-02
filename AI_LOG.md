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
