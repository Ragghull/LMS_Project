# Changes for Review – LMS

> **Tip for the review:** every Java concept in the code has a comment starting with `// [Concept]` right above it
> (interface, polymorphism, record, enum, try-with-resources, PreparedStatement, transaction, JOIN, streams, threads, JUnit annotations...).
> In IntelliJ press **Ctrl+Shift+F** (Mac: **Cmd+Shift+F**) and search `[Concept]` to jump through all of them.
> Only comments were added: the compiled code is byte-for-byte the same as before.

All new features follow the same layers as the trainer's code:
**Controller → DAO (interface) → DAO Impl → Repository (JDBC + SQL) → DBConnection**

---

## A. Learner side

### A1. Learner menu knows who logged in
- `AuthController.login()` now calls `learnerController.process(username)`.
- `LearnerController.process(String username)` keeps the username and uses it in options 1, 2 and 5.
- Exit text changed to **"0 to logout"**.
- After `sc.nextInt()` for the menu, we call `sc.nextLine()` once, to remove the leftover Enter key.

**Trainer questions**
- *Why pass username instead of asking again?* The user already logged in. Passing it as a parameter means every option knows who is using the app.
- *Why `sc.nextLine()` after `nextInt()`?* `nextInt()` reads only the number and leaves `\n` behind. Without this call, the next `nextLine()` would return an empty string.

### A2. See my enrolled courses – Learner option 1
- **Flow:** `LearnerController` → `LearnerDao.getMyCourses(username)` → `LearnerDaoImpl` → `LearnerRepository.getMyCourses` → SQL.
- **Concept:** `SELECT` with `JOIN` (learner_course → learner → user → course), `WHERE u.username = ?`, and `COALESCE` for NULL coupon and discount.
- New record `EnrolledCourseDto`. The date is converted with `rst.getDate(...).toLocalDate()`.
- If the list is empty, the app prints "You have not enrolled in any course yet".

**Trainer questions**
- *Why so many JOINs?* `learner_course` only stores `learner_id`, but we know the `username`. So we go learner_course → learner → user to filter by username, and join course to get the course name.
- *What does COALESCE do?* It returns the first value that is not NULL. `COALESCE(lc.coupon,'None')` shows "None" when no coupon was used.
- *Why `executeQuery`?* It is used for SELECT and returns a `ResultSet`. We loop over it with `rst.next()`.

### A3. Enroll in a course – Learner option 2
- **Flow:** `LearnerController` → `LearnerDao.enroll` → `LearnerDaoImpl` → `LearnerRepository.enroll` → stored procedure `enroll`.
- **Concept:** `CallableStatement` with `"{CALL enroll(?,?,?,?)}"`, 3 IN parameters and 1 OUT parameter: `registerOutParameter(4, Types.DOUBLE)`, then `cs.getDouble(4)`.
- Coupon: NEW10 = 10%, LMS20 = 20%, NONE → `null`.
- The procedure raises errors with `SIGNAL SQLSTATE '45000'` ("Course not found", "Already enrolled in this course"). JDBC turns these into `SQLException`. We throw our custom `EnrollmentException` (extends `RuntimeException`), and the controller prints "Enrollment failed: …".

**Trainer questions**
- *Why a stored procedure?* All the checks, the discount and the INSERT run inside the DB in one call. Java only sends the inputs and reads the result.
- *What is an OUT parameter?* It is a value the procedure sends back. We register its type before `execute()` and read it after.
- *Why a custom unchecked exception?* It gives the error a clear name. Because it is a `RuntimeException`, we don't need `throws` on every layer. We catch it only in the controller, where we show the message.

### A4. Update my profile – Learner option 5 (moved from 4, because the trainer's stat option is 4)
- **Flow:** `LearnerController` → `LearnerDao.updateProfile` → `LearnerDaoImpl` (validation) → `LearnerRepository.updateProfile` → SQL.
- **Concept:** `UPDATE` with `JOIN`: one statement updates `learner.name` and `contact.primary_contact` / `contact.main_email`. `executeUpdate()` returns the number of rows affected; `> 0` means it worked.
- Validation in the DAO Impl: name and phone must not be blank, and the email must contain "@".

**Trainer questions**
- *Why validate in the DaoImpl and not the repository?* DaoImpl is our business-logic layer. The repository should only talk to the DB.
- *What does `executeUpdate()` return?* The number of rows affected by INSERT, UPDATE or DELETE.
- *Why read input with `nextLine()`?* A name can have spaces ("Harry Potter"). `next()` would read only "Harry".

### Learner option 4: Courses & Instructor Stat (trainer's code, copied exactly)
- **Flow:** `LearnerController` case 4 → `LearnerDao.viewCoursesByInstructorV2()` → `LearnerDaoImpl` → `AdminRepository.getCourseInstructorStat()` → SQL.
- **SQL:**
  ```sql
  select i.name, count(c.id) as num_of_courses
  from course c
  JOIN instructor i ON c.instructor_id = i.id
  group by i.name
  ```
  `GROUP BY i.name` makes one group per instructor. `COUNT(c.id)` counts the courses in each group. The result is one row per instructor, for example `Albus Dumbledore → 2`.
- **DTO:** the record `CourseInstructorStatDto(String name, int numberOfCourses)`.
- Option 3 (V1) does the same grouping in Java with streams. Option 4 (V2) does it in SQL.

**Trainer questions**
- *What is the difference between GROUP BY and streams `groupingBy`?* `Collectors.groupingBy` (V1) fetches ALL course rows into Java, then groups them in memory into a `Map<String, List<CourseDto>>`. SQL `GROUP BY` (V2) groups inside the database and sends back only one small row per instructor. SQL is better for counting large data; streams are good when we need the full list of courses per instructor.
- *Why `count(c.id)` and not `count(*)`?* `COUNT(column)` counts only the rows where that column is NOT NULL. With `count(c.id)` we count real courses. With a LEFT JOIN, an instructor with no course would correctly show 0, while `count(*)` would show 1.

---

## B. Admin side

### B1. View instructor info – Admin option 4
- **Flow:** `AuthController` case 4 → `AdminController.getInstructorInfo()` → `AdminDao` → `AdminDaoImpl` → `AdminRepository.getInstructorInfo()`.
- **Concept:** `SELECT` with `LEFT JOIN` user and contact, and `COALESCE(u.username,'No login')`, `COALESCE(c.main_email,'Not Provided')`.
- New record `InstructorDto`.

**Trainer questions**
- *Why LEFT JOIN and not JOIN?* The existing instructors have NULL `user_id` and `contact_id`. An inner JOIN would hide them. LEFT JOIN keeps every instructor.
- *What is a record?* An immutable data class. Java generates the constructor, the getters and `toString()`.

### B2. Onboard instructor – Admin option 1
- **Flow:** `AuthController` case 1 → `AdminController.instructorSignUp()` (reads input, builds `User`, `Contact` and `Instructor` objects) → `AdminDao.onboardInstructor` → `AdminDaoImpl` → `AdminRepository.onboardInstructor`.
- **Concept:** `INSERT` with `RETURN_GENERATED_KEYS` inside a **transaction**: insert user → read the new id → insert contact → read the new id → insert instructor(name, salary, user_id, contact_id) → `commit()`. On error → `rollback()`.

**Trainer questions**
- *Why `RETURN_GENERATED_KEYS`?* The user and contact ids are AUTO_INCREMENT. We need those new ids as foreign keys in the instructor row.
- *Why a transaction?* If the instructor insert fails, we must not keep an orphan user or contact. `rollback()` undoes all three inserts.
- *What does `setAutoCommit(false)` do?* It stops MySQL from saving each statement on its own. Nothing is saved until `commit()`.

### B3. Delete a learner – Admin option 7
- **Flow:** `AuthController` case 7 → `AdminController.deleteLearner()` (reads the id) → `AdminDao.deleteLearner` → `AdminDaoImpl` → `AdminRepository.deleteLearner`.
- **Concept:** `DELETE` in one **transaction**:
  1. `SELECT user_id, contact_id FROM learner WHERE id=?` (no row → "Learner not found")
  2. `DELETE FROM learner_course WHERE learner_id=?`
  3. `DELETE FROM learner WHERE id=?`
  4. `DELETE FROM contact WHERE id=?`
  5. `DELETE FROM user WHERE id=?`
  6. `commit()`, or `rollback()` on any `SQLException`.

**Trainer questions**
- *Why this order?* Foreign keys. `learner_course` points to `learner`, and `learner` points to `contact` and `user`. MySQL won't delete a parent row while a child row still points to it, so children are deleted first.
- *Why read user_id and contact_id first?* After the learner row is deleted, we can no longer find which user and contact belonged to it.
- *What if step 4 fails?* `rollback()` undoes steps 2 and 3, so the DB is never left with half a learner.

---

## C. Instructor role
- In `AuthController.login()`, the `INSTRUCTOR` case now prints **"Welcome Instructor - dashboard coming soon"**.

**Trainer question**
- *Why not leave it empty?* An instructor who logged in would see nothing and be confused. The message confirms the login worked.

---

## JUnit testing

**Annotations**
- `@Test`: marks a method as a test case. JUnit finds and runs it. Test methods are `void`.
- `@BeforeEach`: runs before **every** test, to create fresh objects (for example `init()`).
- `@AfterEach`: runs after **every** test, to clean up (for example setting objects to `null`).
- `@ExtendWith(MockitoExtension.class)`: switches Mockito on for this test class.
- `@Mock`: creates a FAKE object (for example `AdminRepository`). Its methods don't touch the DB; they return what we tell them with `when(...).thenReturn(...)`. If not told, they return an empty list, 0 or null.
- `@InjectMocks`: creates the real object under test (for example `AdminDaoImpl`) and puts the `@Mock` objects into its fields.

**Assertions**
- `Assertions.assertEquals(expected, actual)`: the test passes if the two are equal.
- `Assertions.assertThrows(ExceptionClass.class, () -> code)`: passes if the code throws that exception. It returns the exception, so we can check `getMessage()`.
- `Assertions.assertFalse(condition)` / `assertTrue(condition)`: passes if the condition is false / true.
- `verify(mock, times(1)).method()`: Mockito checks that the method was called exactly once.

**What is a "use case" (UC)?** One situation we test, for example "UC 1: list is null", "UC 2: both numbers positive". We test the validation cases (bad input) and the functional cases (correct input gives the correct result).

**My tests: `test/com/dao/test/LearnerDaoValidationTest.java`** (pure JUnit, no Mockito, no DB)
- `updateProfileValidation()`: a blank name, a blank phone and an email without `@` all return `false`. These paths return before the repository is called, so the DB is never touched. The valid path is not tested, because it would really update the DB.
- `compareCourseByFee()`: `CourseSortUtility.compare()` returns a negative number when the first fee is lower, a positive number when it is higher, and 0 when equal.

**With mocking vs without mocking**
- WITHOUT mocking, the test calls the real repository and the real DB. The result depends on the data, which can change at any time, so the test is not reliable.
- WITH mocking, the repository is fake and returns fixed data we control. The test checks only OUR logic, gives the same result every time, and needs no DB.

**Why 2 of the trainer's tests fail (expected):**
1. `AdminDaoTestNoMockingTest.getCourseInfo()` expects 6 courses, but my DB has 7 (`expected: <6> but was: <7>`). It uses the real DB, so when the data changed, the test broke. This shows why DB-dependent tests are fragile.
2. `AdminDaoTest.getCourseInfoWithoutMocking()` compares made-up courses with `adminDao.getCourseInfo()` and gets `[]` (an empty list). The whole class has `@ExtendWith(MockitoExtension.class)` and `@Mock AdminRepository`, so even this "without mocking" test is given the fake repository. Nobody told the fake what to return, so it returns an empty list. Even with the real DB, the made-up courses ("SQL programming", fee 3500) don't exist, so it would fail anyway. This is the trainer's demo of why we need mocking.

**Test results:** 13 tests found, 11 passed, 2 failed (the 2 expected ones above).

**How to run in IntelliJ:** right-click the `test` folder → **Run 'All Tests'**. You can also right-click one test class or method → Run. `LMS.iml` marks `test` as a test source root and adds the JUnit 5 jars (5.14.0 / 1.14.0) and the Mockito jars (5.24.0) from `lib/` as TEST libraries.

---

## Multithreading demos (`src/com/utility/mutithread/`, trainer's code)
- `WithoutThread`: uploads JAVA and then SQL videos one after the other on the main thread (about 6 seconds).
- `WithThread`: uploads JAVA and SQL videos in 2 threads at the same time (about 3 seconds). `join()` makes main wait for both.
- `ThreadsWithoutExecutor`: creates a new `Thread` for every email. Too many threads, and a slow one (ron, sleep) is not controlled.
- `ThreadsWithExecutor`: an `ExecutorService` with a fixed pool of 2 threads reuses those threads to send all 5 emails. `shutdown()` stops it after the work is done.
- `RaceCondition`: 2 threads do `count++` 100000 times each without protection. The result is often less than 200000, because `count++` is not atomic.
- `SynchronizedDemo`: the same, but `increment()` is `synchronized`, so only one thread at a time can run it. The count is always 200000.
- `AtomicDemo`: uses `AtomicInteger.incrementAndGet()` instead of `synchronized`. It is thread-safe without a lock, and the count is always 200000.
- `HashMapDemo`: 2 threads put 100000 records each into a normal `HashMap`. It is not thread-safe, so the size can come out wrong (less than 200000).
- `ConcurrentHashMapDemo`: the same with `ConcurrentHashMap`, which is thread-safe, so the size is always 200000.

---

## Files
| File | Change |
|---|---|
| `dto/EnrolledCourseDto.java` | **new** record |
| `dto/InstructorDto.java` | **new** record |
| `exception/EnrollmentException.java` | **new** custom exception |
| `repository/LearnerRepository.java` | filled: getMyCourses, enroll, updateProfile |
| `repository/AdminRepository.java` | added getInstructorInfo, onboardInstructor, deleteLearner; trainer's `getCourseInstructorStat()` added |
| `dao/LearnerDao.java`, `dao/impl/LearnerDaoImpl.java` | 3 new methods + validation, LearnerRepository field; trainer's `viewCoursesByInstructorV2()` added |
| `dao/AdminDao.java`, `dao/impl/AdminDaoImpl.java` | 3 new methods |
| `controller/LearnerController.java` | process(username), options 1, 2, trainer's option 4 (stat), update profile moved to option 5, "0 to logout" |
| `controller/AdminController.java` | menu option 7, instructorSignUp(), getInstructorInfo(), deleteLearner() |
| `controller/AuthController.java` | process(username), INSTRUCTOR message, case 4, case 7 |
| `enums/SortDirection.java`, `exception/InvalidInputException.java`, `exception/InvalidListException.java`, `dto/CourseInstructorStatDto.java`, `model/Student.java`, `dao/MySampleDao.java`, `dao/impl/MySampleDaoImpl.java` | **copied exactly** from the trainer's repo |
| `utility/mutithread/` (9 files) | **copied exactly** from the trainer's repo |
| `test/SampleTest.java`, `test/com/dao/LearnerDaoTest.java`, `test/com/dao/test/MySampleDaoTest.java` | **copied exactly** from the trainer's repo |
| `test/com/dao/test/LearnerDaoValidationTest.java` | **new**: my JUnit tests (profile validation, CourseSortUtility) |
| `lib/` | added the trainer's missing jars (JUnit 5.14.0 / platform 1.14.0 set, older api/commons versions, Mockito 5.14.2, byte-buddy 1.15.4) |
| `LMS.iml` | `test` is a test root; added TEST libraries "JUnit5" (5.14.0 / 1.14.0 only) and "Mockito" (5.24.0); mysql-connector-j kept |
