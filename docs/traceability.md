# טבלת עקיבות

## דרישות משתמש

| מספר | דרישת משתמש | טבלאות | נקודת קצה | מסך בצד הלקוח | תפקידים מורשים |
|---|---|---|---|---|---|
| 1 | צפייה בחדרים פנויים לפי תאריך ושעה | rooms, reservations | `GET /api/rooms/available?start=&end=` | `AvailableRoomsPage` | אורח, סטודנט, מורה, מנהל |
| 2 | הזמנת חדר אימון לשעה מסוימת מראש ונעילתו | reservations, rooms, users | `POST /api/reservations` | `AvailableRoomsPage` (כפתור "הזמנת החדר") | סטודנט, מורה |
| 3 | ביטול הזמנה קיימת ושחרור החדר לאחרים | reservations | `PATCH /api/reservations/{id}/cancel` | `MyReservationsPage`, `AdminReservationsPage` | סטודנט ומורה (רק שלהם), מנהל (כל הזמנה) |
| 4 | צפייה בהזמנות אישיות (מספר חדר, תאריך ושעה) | reservations, rooms | `GET /api/reservations/me` | `MyReservationsPage` | סטודנט, מורה, מנהל |
| 5 | בחירת חדר לפי ציוד קיים (פסנתר, תופים, ציוד הקלטה) | equipment, room_equipment, rooms | `GET /api/rooms/available?equipmentId=&acoustics=`, `GET /api/equipment`, `PUT /api/rooms/{roomId}/equipment/{equipmentId}` | `AvailableRoomsPage` (סינון), `AdminRoomsPage`, `AdminEquipmentPage` | חיפוש: כולם. עדכון ציוד: מנהל |

## דרישות מערכת שפירקנו

| דרישת מערכת | מימוש |
|---|---|
| 1.1 בחירת תאריך, שעת התחלה ושעת סיום | טופס החיפוש ב-`AvailableRoomsPage`, פרמטרים `start`, `end` |
| 1.2 בדיקת הזמנות שמורות והצגת חדרים ללא חפיפה | `RoomService.getAvailable` עם `findByStatusAndStartTimeLessThanAndEndTimeGreaterThan` |
| 1.3 עדכון זמינות אצל כל המשתמשים תוך 5 שניות, בלי רענון ידני | `AvailableRoomsPage` שולף מחדש את הרשימה כל 5 שניות |
| 5.1 שמירת מאפייני החדר (גודל, אקוסטיקה, כלי נגינה) | `rooms.capacity`, `rooms.acoustics`, `room_equipment` |
| 5.2 עדכון שינויים בציוד (חסר או בתיקון) | `room_equipment.condition_status`, `PUT /api/rooms/{roomId}/equipment/{equipmentId}` |
| 5.3 סינון לפי כלי נגינה, אקוסטיקה ואולפן הקלטות | פרמטרים `equipmentId` ו-`acoustics` (לדוגמה "אולפן") ב-`/api/rooms/available`. רק ציוד במצב תקין נחשב |

## תיקונים מבדיקת האיכות של מסמך הדרישות

| מה מצאנו | איך מומש |
|---|---|
| "שעה מסוימת" לא הגדיר משך מקסימלי | `app.booking.max-hours=3`: הזמנה ארוכה יותר נדחית (400). נבדק גם בטופס |
| חסר תנאי עד מתי מותר לבטל | `app.booking.cancel-deadline-minutes=60`: ביטול מאוחר יותר נדחה (400). מנהל מערכת יכול לבטל תמיד |
| אין מענה כשאין חדר פנוי עם הציוד המבוקש | המסך מציג הודעה ומציע לנסות שעה אחרת או לחפש בלי סינון ציוד |
| אי-עקביות: באבטחה הופיע "שינוי" הזמנה, ובדרישות המשתמש רק ביטול | אין נקודת קצה לעדכון הזמנה. משנים הזמנה על ידי ביטול והזמנה חדשה |

## אילוצים (דרישות לא-פונקציונליות)

| אילוץ | איך ממומש או נבדק |
|---|---|
| **ביצועים:** הצגת חדרים פנויים תוך 2 שניות ב-95% מהבקשות, עד 100 משתמשים מחוברים | אינדקס על `reservations(room_id, start_time, end_time)`; שאילתה אחת לכל ההזמנות החופפות במקום שאילתה לכל חדר. נבדק ידנית בזמן התגובה של Postman. בדיקת עומס של 100 משתמשים לא בוצעה במסגרת הפרויקט |
| **אבטחה:** הזדהות עם שם משתמש וסיסמה | HTTP Basic, משתמשים נטענים מבסיס הנתונים (`AppUserDetailsService`), סיסמאות מוצפנות ב-BCrypt |
| **אבטחה:** כל משתמש רואה ומבטל רק את ההזמנות שלו | `ReservationService.checkOwnerOrAdmin` מחזיר 403. נבדק באוסף Postman |
| **אבטחה:** בדיקת הרשאות לפני כל פעולה | `SecurityConfig` לפי תפקיד, ראו [טבלת הרשאות](permissions.md) |
| **זמינות:** 99.5% לפחות בכל חודש | לא ניתן לבדוק בסביבה מקומית. דורש פריסה לשרת עם ניטור. ההזמנות נשמרות ב-MySQL ולא בזיכרון, כך שהפעלה מחדש של השרת לא מאבדת נתונים |
| **נעילת חדר:** שתי הזמנות במקביל לא יתפסו את אותו זמן | נעילה פסימית על שורת החדר (`findWithLockById`) בתוך טרנזקציה, ואחריה בדיקת חפיפה. התנגשות מחזירה 409 |
