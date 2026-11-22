# תרשים ישויות-קשרים

![ERD](erd.png)

## הטבלאות

| טבלה | עמודות | מפתחות | נובעת מדרישה |
|---|---|---|---|
| `users` | user_id INT, full_name VARCHAR(100), email VARCHAR(150) ייחודי, password_hash VARCHAR(255), role ENUM(STUDENT, TEACHER, ADMIN) | PK: user_id | הזדהות והרשאות (אילוץ אבטחה), בעלי העניין |
| `rooms` | room_id INT, room_name VARCHAR(100) ייחודי, capacity INT, acoustics VARCHAR(100), is_active TINYINT(1) | PK: room_id | דרישות 1, 2, 5 |
| `equipment` | equipment_id INT, equipment_name VARCHAR(100) ייחודי, quantity INT | PK: equipment_id | דרישה 5 |
| `room_equipment` | room_id INT, equipment_id INT, quantity INT, condition_status ENUM(WORKING, MISSING, IN_REPAIR) | PK: (room_id, equipment_id), FK: room_id → rooms, FK: equipment_id → equipment | דרישה 5 (מערכת 5.1, 5.2) |
| `reservations` | reservation_id INT, user_id INT, room_id INT, start_time DATETIME, end_time DATETIME, status ENUM(ACTIVE, CANCELLED) | PK: reservation_id, FK: user_id → users, FK: room_id → rooms | דרישות 1, 2, 3, 4 |

## הקשרים

| קשר | סוג | מימוש |
|---|---|---|
| users – reservations | אחד-לרבים: משתמש יכול להחזיק הרבה הזמנות, וכל הזמנה שייכת למשתמש אחד | `@ManyToOne` ב-`Reservation.user` |
| rooms – reservations | אחד-לרבים: לחדר יש הרבה הזמנות, וכל הזמנה היא לחדר אחד | `@ManyToOne` ב-`Reservation.room` |
| rooms – equipment | רבים-לרבים: בחדר יש כמה סוגי ציוד, וכל ציוד נמצא בכמה חדרים | טבלת קישור מפורשת `room_equipment` עם שני מפתחות זרים |

טבלת הקישור `room_equipment` ממומשת כישות (`RoomEquipment` עם `@EmbeddedId` ו-`@MapsId`) ולא כ-`@ManyToMany` פשוט, כי יש לה עמודות משלה: כמות הציוד בחדר ומצב הציוד (תקין, חסר או בתיקון). מצב הציוד נדרש כדי לענות על דרישת המערכת "עדכון שינויים בציוד (ציוד חסר או בתיקון)".

## שאלות

**איפה נשמר כל נתון שמוזכר בדרישות המשתמש?**

- חדרים פנויים לפי תאריך ושעה (דרישה 1): החדרים ב-`rooms`, והזמנים התפוסים ב-`reservations` (start_time, end_time, status). חדר פנוי הוא חדר פעיל שאין לו הזמנה פעילה שחופפת לטווח.
- הזמנה ונעילה (דרישה 2): שורה חדשה ב-`reservations` עם status=ACTIVE.
- ביטול (דרישה 3): אותה שורה עוברת ל-status=CANCELLED.
- ההזמנות שלי (דרישה 4): `reservations` לפי user_id, עם שם החדר מ-`rooms`.
- בחירה לפי ציוד (דרישה 5): סוגי הציוד ב-`equipment`, והציוד בכל חדר ומצבו ב-`room_equipment`. האקוסטיקה ב-`rooms.acoustics`.

**האם יש נתונים שנשמרים פעמיים?**

עמודת `quantity` מופיעה פעמיים, אבל במשמעות שונה: ב-`equipment` זו הכמות הכוללת במלאי האקדמיה, וב-`room_equipment` זו הכמות שנמצאת בחדר מסוים. מעבר לזה אין כפילות: שם החדר, שם המשתמש ושם הציוד נשמרים פעם אחת, ושאר הטבלאות מצביעות עליהם במפתח זר.

**מה קורה לרשומות קשורות כשמוחקים רשומה?**

| מוחקים | מה קורה |
|---|---|
| חדר | השורות שלו ב-`room_equipment` נמחקות איתו (cascade + orphanRemoval). אם יש לחדר הזמנות, המחיקה נחסמת (409) כדי לשמור היסטוריה, ובמקום זה משביתים את החדר (`is_active = 0`). |
| ציוד | אם הציוד משויך לחדר כלשהו, המחיקה נחסמת (409). קודם מסירים אותו מהחדרים. |
| משתמש | אם יש לו הזמנות, המחיקה נחסמת (409). |
| הזמנה | הזמנה לא נמחקת אלא מבוטלת (status=CANCELLED), כדי שיישאר תיעוד. |

## הערה על שמות הטבלאות

המטלה מבקשת שם בלשון יחיד לכל ישות. מחלקות הישויות בקוד הן ביחיד (`User`, `Room`, `Equipment`, `RoomEquipment`, `Reservation`), ושמות הטבלאות בבסיס הנתונים (`@Table`) תואמים לתרשים שהצגנו.
