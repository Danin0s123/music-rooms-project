# מערכת להזמנת חדרי אימון – האקדמיה למוזיקה

מערכת שבה סטודנטים ומורים רואים בזמן אמת אילו חדרי אימון פנויים, מזמינים חדר מראש לפי תאריך, שעה וציוד (פסנתר, תופים, ציוד הקלטה), ומבטלים הזמנה כדי לשחרר את החדר לאחרים. מנהל המערכת מעדכן חדרים, ציוד ומצב הציוד.

**חברי הקבוצה:** גאל פינטו, אור דנינו, טל לוי

## מבנה המאגר

```
music-rooms-project
├── server   צד שרת: Spring Boot 4.2, Java 21, Spring Data JPA, MySQL, Spring Security
├── client   צד לקוח: React + Vite
├── docs     תרשים ERD, אוסף Postman, טבלת הרשאות, טבלת עקיבות
├── .gitignore
└── README.md
```

## דרישות מוקדמות

| כלי | גרסה |
|---|---|
| JDK | 21 ומעלה |
| MySQL Server | 8 ומעלה, רץ על `localhost:3306` |
| Node.js | 20 ומעלה (כולל npm) |

אין צורך להתקין Maven: הפרויקט כולל Maven Wrapper (`mvnw`).

## הוראות הפעלה

### 1. בסיס הנתונים

השרת יוצר לבד את בסיס הנתונים `project_db` ואת הטבלאות (`createDatabaseIfNotExist=true` ו-`ddl-auto=update`). צריך רק ש-MySQL ירוץ.

אם רוצים ליצור אותו ידנית:

```sql
CREATE DATABASE project_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 2. צד השרת

פרטי ההתחברות ל-MySQL נקראים ממשתני סביבה (ברירת מחדל: משתמש `root` בלי סיסמה). אם יש סיסמה, אפשר לבחור אחת משתי דרכים:

- להעתיק את `server/src/main/resources/application-local.properties.example` ל-`application-local.properties` באותה תיקייה ולמלא את הסיסמה. הקובץ לא עולה ל-Git.
- או להגדיר משתני סביבה `DB_USERNAME` ו-`DB_PASSWORD`.

הפעלה:

```bash
cd server
./mvnw spring-boot:run          # ב-Windows: mvnw.cmd spring-boot:run
```

השרת עולה על `http://localhost:8080`. בהפעלה הראשונה נוצרים נתוני דוגמה (משתמשים, חדרים וציוד).

### 3. צד הלקוח

```bash
cd client
npm install
npm run dev
```

האפליקציה עולה על `http://localhost:5173`. בזמן פיתוח Vite מעביר את הבקשות ל-`/api` לשרת על `localhost:8080`. כדי לפנות לשרת ישירות (דרך CORS) אפשר להגדיר `VITE_API_URL`, ראו `client/.env.example`.

## משתמשי דוגמה

| תפקיד | אימייל | סיסמה |
|---|---|---|
| מנהל מערכת | admin@academy.ac.il | Admin123! |
| סטודנט | student@academy.ac.il | Student123! |
| מורה | teacher@academy.ac.il | Teacher123! |

אפשר גם להירשם דרך מסך ההרשמה כסטודנט או כמורה. הרשמה כמנהל מערכת לא אפשרית.

## מסמכים

- [תרשים ישויות-קשרים והסבר](docs/erd.md)
- [טבלת הרשאות](docs/permissions.md)
- [טבלת עקיבות](docs/traceability.md)
- [אוסף בקשות Postman](docs/MusicRooms.postman_collection.json)
- [חלוקת העבודה](docs/work-division.md)

## נקודות קצה עיקריות

| פעולה | נקודת קצה | קודי מצב |
|---|---|---|
| הרשמה | `POST /api/auth/register` | 201 / 400 / 409 |
| התחברות | `POST /api/auth/login` (HTTP Basic) | 200 / 401 |
| חדרים | `GET /api/rooms`, `GET /api/rooms/{id}` | 200 / 404 |
| חדרים פנויים | `GET /api/rooms/available?start=&end=&equipmentId=&acoustics=` | 200 / 400 |
| ניהול חדרים | `POST /api/rooms`, `PUT /api/rooms/{id}`, `DELETE /api/rooms/{id}` | 201 / 200 / 204 / 404 / 409 |
| ציוד בחדר | `PUT` / `DELETE /api/rooms/{roomId}/equipment/{equipmentId}` | 200 / 204 / 404 |
| ציוד | `GET`, `POST`, `PUT`, `DELETE /api/equipment` | 200 / 201 / 204 / 404 / 409 |
| הזמנת חדר | `POST /api/reservations` | 201 / 400 / 404 / 409 |
| ההזמנות שלי | `GET /api/reservations/me` | 200 |
| ביטול הזמנה | `PATCH /api/reservations/{id}/cancel` | 200 / 400 / 403 / 404 / 409 |
| כל ההזמנות | `GET /api/reservations` | 200 |
| משתמשים | `GET /api/users`, `PUT /api/users/{id}/role`, `DELETE /api/users/{id}` | 200 / 204 / 404 / 409 |
