# מערכת להזמנת חדרי אימון – האקדמיה למוזיקה

סטודנטים ומורים רואים אילו חדרי אימון פנויים, מזמינים חדר לפי תאריך, שעה וציוד, ומבטלים הזמנות. מנהל המערכת מוסיף חדרים ומעדכן את מצב הציוד.

**חברי הקבוצה:** גאל פינטו, אור דנינו, טל לוי

## דרישות מוקדמות
JDK 21, MySQL 8, Node.js 20.

## הפעלה

**1. בסיס הנתונים**
```sql
CREATE DATABASE project_db;
```

**2. צד השרת**

מעתיקים את `server/src/main/resources/application-local.properties.example` לקובץ `application-local.properties` באותה תיקייה, וממלאים את הסיסמה של MySQL. אחר כך:
```bash
cd server
./mvnw spring-boot:run
```
השרת עולה על `http://localhost:8080`, יוצר את הטבלאות ומכניס נתוני דוגמה.

**3. צד הלקוח**
```bash
cd client
npm install
npm run dev
```
האתר נפתח על `http://localhost:5173`.

## משתמשי דוגמה

| תפקיד | אימייל | סיסמה |
|---|---|---|
| מנהל מערכת | admin@academy.ac.il | Admin123! |
| סטודנט | student@academy.ac.il | Student123! |
| מורה | teacher@academy.ac.il | Teacher123! |

## מסמכים
- [תרשים ישויות-קשרים](docs/erd.md)
- [טבלת הרשאות](docs/permissions.md)
- [טבלת עקיבות](docs/traceability.md)
- [אוסף Postman](docs/MusicRooms.postman_collection.json)
