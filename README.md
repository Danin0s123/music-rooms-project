# מערכת להזמנת חדרי אימון – האקדמיה למוזיקה

סטודנטים ומורים רואים אילו חדרי אימון פנויים, מזמינים חדר לפי תאריך, שעה וציוד, ומבטלים הזמנות. מנהל המערכת מוסיף חדרים ומעדכן את מצב הציוד.

**חברי הקבוצה:** גאל פינטו, אור דנינו, טל לוי

## הפעלה

השרת עולה על `http://localhost:8080`, יוצר את הטבלאות ומכניס נתוני דוגמה.

כדי להריץ את האתר:

cd client

npm run dev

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
