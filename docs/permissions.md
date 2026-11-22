# טבלת הרשאות

✓ = מותר · ✗ = נדחה. אורח שפונה לנקודת קצה מוגנת מקבל **401**. משתמש מחובר בלי הרשאה מקבל **403**.

| נקודת קצה | אורח | סטודנט | מורה | מנהל מערכת |
|---|:-:|:-:|:-:|:-:|
| `POST /api/auth/register` | ✓ | ✓ | ✓ | ✓ |
| `POST /api/auth/login` | ✗ (401) | ✓ | ✓ | ✓ |
| `GET /api/rooms` | ✓ | ✓ | ✓ | ✓ |
| `GET /api/rooms/{id}` | ✓ | ✓ | ✓ | ✓ |
| `GET /api/rooms/available` | ✓ | ✓ | ✓ | ✓ |
| `POST /api/rooms` | ✗ | ✗ | ✗ | ✓ |
| `PUT /api/rooms/{id}` | ✗ | ✗ | ✗ | ✓ |
| `DELETE /api/rooms/{id}` | ✗ | ✗ | ✗ | ✓ |
| `PUT /api/rooms/{roomId}/equipment/{equipmentId}` | ✗ | ✗ | ✗ | ✓ |
| `DELETE /api/rooms/{roomId}/equipment/{equipmentId}` | ✗ | ✗ | ✗ | ✓ |
| `GET /api/equipment` | ✓ | ✓ | ✓ | ✓ |
| `GET /api/equipment/{id}` | ✓ | ✓ | ✓ | ✓ |
| `POST /api/equipment` | ✗ | ✗ | ✗ | ✓ |
| `PUT /api/equipment/{id}` | ✗ | ✗ | ✗ | ✓ |
| `DELETE /api/equipment/{id}` | ✗ | ✗ | ✗ | ✓ |
| `POST /api/reservations` | ✗ | ✓ | ✓ | ✗ |
| `GET /api/reservations/me` | ✗ | ✓ | ✓ | ✓ |
| `GET /api/reservations/{id}` | ✗ | ✓ (רק שלו) | ✓ (רק שלו) | ✓ |
| `PATCH /api/reservations/{id}/cancel` | ✗ | ✓ (רק שלו) | ✓ (רק שלו) | ✓ (כל הזמנה) |
| `GET /api/reservations` | ✗ | ✗ | ✗ | ✓ |
| `GET /api/users` | ✗ | ✗ | ✗ | ✓ |
| `GET /api/users/{id}` | ✗ | ✗ | ✗ | ✓ |
| `PUT /api/users/{id}/role` | ✗ | ✗ | ✗ | ✓ |
| `DELETE /api/users/{id}` | ✗ | ✗ | ✗ | ✓ |

ההרשאות לפי תפקיד מוגדרות ב-`SecurityConfig`. הבדיקה "רק ההזמנות שלו" נעשית בשירות (`ReservationService`), כי היא תלויה בנתונים ולא רק בתפקיד. זה מממש את אילוץ האבטחה: "כל משתמש רואה ומבטל רק את ההזמנות שלו; בדיקת הרשאות לפני כל פעולה".

## 401 מול 403

- **401 Unauthorized**: השרת לא יודע מי שולח את הבקשה. אין כותרת Authorization, או שהאימייל והסיסמה שגויים. הפתרון הוא להתחבר.
- **403 Forbidden**: השרת יודע מי המשתמש, אבל לתפקיד שלו אין הרשאה לפעולה. לדוגמה, סטודנט שמנסה להוסיף חדר, או סטודנט שמנסה לבטל הזמנה של סטודנט אחר. התחברות מחדש לא תעזור.
