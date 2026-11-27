# טבלת עקיבות

| מספר | דרישת משתמש | טבלאות | נקודת קצה | מסך | תפקידים |
|---|---|---|---|---|---|
| 1 | צפייה בחדרים פנויים לפי תאריך ושעה | rooms, reservations | GET /api/rooms/available | RoomsPage | כולם |
| 2 | הזמנת חדר מראש ונעילתו | reservations | POST /api/reservations | RoomsPage | סטודנט, מורה |
| 3 | ביטול הזמנה ושחרור החדר | reservations | PATCH /api/reservations/{id}/cancel | MyReservationsPage | סטודנט, מורה, מנהל |
| 4 | צפייה בהזמנות אישיות | reservations, rooms | GET /api/reservations/me | MyReservationsPage | סטודנט, מורה, מנהל |
| 5 | בחירת חדר לפי ציוד | equipment, room_equipment | GET /api/rooms/available?equipmentId=, PUT /api/rooms/{roomId}/equipment/{equipmentId} | RoomsPage, AdminPage | חיפוש: כולם. עדכון: מנהל |

## אילוצים

| אילוץ | איך ממומש או נבדק |
|---|---|
| ביצועים: חדרים פנויים תוך 2 שניות | נבדק לפי זמן התגובה ב-Postman. בדיקת עומס של 100 משתמשים לא בוצעה |
| אבטחה: הזדהות עם שם משתמש וסיסמה | HTTP Basic, סיסמאות מוצפנות ב-BCrypt |
| אבטחה: כל משתמש מבטל רק את ההזמנות שלו | נבדק ב-ReservationService (מחזיר 403) |
| זמינות 99.5% | לא ניתן לבדוק בסביבה מקומית |
| עדכון זמינות תוך 5 שניות | RoomsPage טוען מחדש את הרשימה כל 5 שניות |
