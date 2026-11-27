# טבלת הרשאות

| נקודת קצה | אורח | סטודנט | מורה | מנהל |
|---|:-:|:-:|:-:|:-:|
| POST /api/auth/register | ✓ | ✓ | ✓ | ✓ |
| POST /api/auth/login | ✗ | ✓ | ✓ | ✓ |
| GET /api/rooms, /api/rooms/{id}, /api/rooms/available | ✓ | ✓ | ✓ | ✓ |
| POST /api/rooms | ✗ | ✗ | ✗ | ✓ |
| PUT /api/rooms/{id} | ✗ | ✗ | ✗ | ✓ |
| DELETE /api/rooms/{id} | ✗ | ✗ | ✗ | ✓ |
| PUT /api/rooms/{roomId}/equipment/{equipmentId} | ✗ | ✗ | ✗ | ✓ |
| GET /api/equipment, /api/equipment/{id} | ✓ | ✓ | ✓ | ✓ |
| POST, PUT, DELETE /api/equipment | ✗ | ✗ | ✗ | ✓ |
| POST /api/reservations | ✗ | ✓ | ✓ | ✗ |
| GET /api/reservations/me | ✗ | ✓ | ✓ | ✓ |
| PATCH /api/reservations/{id}/cancel | ✗ | ✓ (שלו) | ✓ (שלו) | ✓ |
| GET, DELETE /api/users | ✗ | ✗ | ✗ | ✓ |

## 401 מול 403
- **401 Unauthorized:** השרת לא יודע מי שלח את הבקשה (אין פרטי התחברות או שהם שגויים).
- **403 Forbidden:** המשתמש מזוהה, אבל לתפקיד שלו אין הרשאה לפעולה.
