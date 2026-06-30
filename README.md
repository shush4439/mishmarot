# Smart Shift Management System - Prototype

זהו אבטיפוס (Prototype) למערכת חכמה לניהול ושיבוץ משמרות, שנועדה לייעל את תהליך השיבוץ, למנוע קונפליקטים ולשפר את חוויית המשתמש של המעסיק והעובדים. הפרויקט פותח בגישת **Behavior-Driven Development (BDD)** באמצעות **Java** ו-**Cucumber**, על גבי מערכת הבנייה **Gradle**. מטרת הפרויקט היא להדגים עקיבות מלאה (Traceability) בין אפיון הדרישות, תרחישי הבדיקה (Scenarios) והמימוש בקוד.

---

# הנחיות לקומפילציה והרצת הפרויקט

לצורך הרצת הפרויקט יש לוודא שמותקנת במחשב סביבת **Java 11** (או גרסה חדשה יותר).

## הרצת הפרויקט

1. פתחו את הפרויקט באמצעות סביבת הפיתוח (לדוגמה: IntelliJ IDEA).
2. המתינו עד שכל קבצי הפרויקט ייטענו וה־IDE יסיים את תהליך האינדוקס.
3. נווטו לקובץ **`TestRunner.java`**.
4. לחצו באמצעות הכפתור הימני על הקובץ ובחרו באפשרות **Run 'TestRunner'** (או לחצו על כפתור ההרצה הירוק שלצד המחלקה).

במהלך ההרצה יתבצעו באופן אוטומטי הפעולות הבאות:

* קומפילציה של קוד המקור.
* טעינת תרחישי ה־Cucumber המוגדרים בפרויקט.
* הרצת כל תרחישי הבדיקה.
* הצגת תוצאות ההרצה בחלון ה־Run של סביבת הפיתוח.

בסיום ההרצה יופק דוח הבדיקות באופן אוטומטי, וניתן יהיה לצפות בו בנתיב:

```text
build/reports/tests/test/index.html
```


# הנחיות לתפעול היישום

מאחר שמדובר באבטיפוס הממומש בגישת **BDD**, אין ממשק משתמש גרפי או קלט ידני. כל הקלט למערכת מוגדר באמצעות קובצי **Feature** בפורמט **Gherkin**, אשר מפעילים את הלוגיקה העסקית דרך מחלקות ה־Step Definitions.

הנתונים מוזנים באמצעות שלבי `Given`, `When` ו־`Then` ומייצגים את מצב המערכת ואת פעולות המשתמשים.

הקלטים העיקריים במערכת כוללים:

- הגדרת משתמשים (Employer / Employee)
- הגדרת משמרות
- בקשות לשיבוץ
- החלפות משמרות
- אילוץ שיבוץ על ידי מנהל
- פרסום לוח משמרות
- שליחת התראות

---

## דוגמה 1 – בקשת שיבוץ רגילה

קלט:

```gherkin
Given the Employee is logged into the system
And the Employer has set the weekly shifts
When the Employee requests to be assigned to the "Morning" shift
Then the system should record the Employee's assignment request
```

פלט צפוי:

המערכת בודקת באמצעות מנגנון האימות שהמשמרת זמינה, שומרת את בקשת העובד ומעדכנת את מאגר הנתונים הפנימי של האבטיפוס.

---

## דוגמה 2 – ניסיון שיבוץ למשמרת תפוסה

קלט:

```gherkin
Given the Employer has set the weekly shifts
And another Employee "Bob Jones" is already assigned to the "Morning" shift
And the Employee is logged into the system
When the Employee requests to be assigned to the "Morning" shift
Then the system should reject the assignment and keep "Bob Jones" on the shift
```

פלט צפוי:

המנגנון מזהה התנגשות, דוחה את בקשת השיבוץ, אינו משנה את נתוני המשמרת ושומר את העובד המקורי במשמרת.

---

## דוגמה 3 – שיבוץ בכוח על ידי המעסיק

קלט:

```gherkin
Given the shift schedule status is "Published"
And the Employee "Dave Miller" is logged into the system
When the Employer forces the assignment of "Dave Miller" to the "Morning" shift
Then "Dave Miller" should be assigned to the "Morning" shift
And the Notification System should immediately notify "Dave Miller" about the urgent change
```

פלט צפוי:

המערכת מעדכנת את השיבוץ למרות שלוח המשמרות כבר פורסם, שומרת את השינוי ומפעילה את מערכת ההתראות באופן מיידי.

---

# עדכונים עתידיים בתשתיות ובבסיס הנתונים

בגרסת האבטיפוס הנתונים נשמרים בזיכרון באמצעות אוספים (In-Memory Collections). במעבר למערכת ייצור יש לבצע מעבר לבסיס נתונים רלציוני.

השינויים המרכזיים כוללים:

- מעבר ל־PostgreSQL או MySQL.
- שימוש ב־Hibernate או Spring Data JPA.
- הוספת שכבת Repository מלאה.
- ניהול מיגרציות באמצעות Flyway או Liquibase.

מבנה בסיס הנתונים יורחב כך שיכלול בין היתר את הטבלאות הבאות:

### טבלת shifts

| עמודה | תיאור |
|--------|-------|
| id | Primary Key |
| shift_type | סוג המשמרת |
| start_time | זמן התחלה |
| end_time | זמן סיום |
| assigned_employee_id | Foreign Key לעובד |
| status | מצב המשמרת |

### טבלת swap_requests

| עמודה | תיאור |
|--------|-------|
| id | Primary Key |
| requesting_employee_id | העובד המבקש |
| target_employee_id | העובד המחליף |
| shift_id | המשמרת |
| approval_status | סטטוס אישור |

---

# כיצד יש לוודא שהעדכונים בוצעו בהצלחה

לאחר המעבר לבסיס נתונים אמיתי יש לבצע את הבדיקות הבאות:

1. הרצת מיגרציות Flyway או Liquibase ולוודא שכל הסקריפטים הושלמו בהצלחה.

2. בדיקת אילוצי Foreign Keys באמצעות ניסיון לשייך משמרת לעובד שאינו קיים בבסיס הנתונים, ולוודא שמתקבלת שגיאת Foreign Key.

3. הרצת כלל תרחישי ה־Cucumber באמצעות:

```bash
./gradlew clean test
```

או ב־Windows:

```cmd
gradlew.bat clean test
```

בגרסת הייצור מומלץ להריץ את בדיקות האינטגרציה מול בסיס נתונים אמיתי באמצעות Testcontainers. מעבר מוצלח של כל התרחישים מעיד שהשכבה החדשה מתקשרת בצורה תקינה עם בסיס הנתונים ושכל הלוגיקה העסקית נשמרה.

---

# שימוש בבינה מלאכותית יוצרת (Generative AI)

הפרויקט פותח תוך הסתייעות בכלי **Gemini (Large Language Model)** לצורך סיוע בגיבוש מבנה המערכת, כתיבת תרחישי BDD, ארגון הדרישות ותיעוד הפרויקט. השימוש בכלי נעשה על בסיס חומרי הקורס, האפיון, תרשימי ה־Use Cases והמטלות הקודמות.

הפיתוח עצמו בוצע תוך הקפדה על הפרדת הדרישות העסקיות מהמימוש הטכנולוגי (Separation of Concerns), בהתאם לעקרונות שנלמדו במסגרת הקורס. כלל ההחלטות התכנוניות, המימוש בקוד וההתאמות הסופיות נבדקו ונערכו באופן ידני לפני מסירת הפרויקט.
