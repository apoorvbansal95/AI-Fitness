# Quick Start - Testing MongoDB Persistence

## 1️⃣ Restart Your Application
Make sure to restart your Spring Boot application so it picks up the new MongoDB Atlas connection.

## 2️⃣ Test API Call
```bash
curl -X POST http://localhost:8082/api/activities/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "testuser001",
    "type": "RUNNING",
    "duration": 45,
    "caloriesBurned": 450,
    "startTime": "2026-02-27T14:30:00"
  }'
```

## 3️⃣ Expected Response (Should Include Generated ID)
```json
{
  "id": "65f1234567890abcdef12345",
  "userId": "testuser001",
  "type": "RUNNING",
  "duration": 45,
  "caloriesBurned": 450,
  "startTime": "2026-02-27T14:30:00",
  "additionalMetrics": null,
  "createdAt": "2026-02-27T14:30:05.123",
  "updatedAt": "2026-02-27T14:30:05.123"
}
```

## 4️⃣ Verify in MongoDB Atlas
1. Go to: https://cloud.mongodb.com
2. Select your project
3. Click "Browse Collections"
4. Select database: `fitnessactivity`
5. Select collection: `activities`
6. You should see your document there!

## 5️⃣ Check Console Logs
You should see:
```
=== ACTIVITY TRACKING STARTED ===
Activity object created: Activity(id=null, userId=testuser001, ...)
Repository available: true
Activity saved successfully!
Saved Activity ID: 65f1234567890abcdef12345
Saved Activity CreatedAt: 2026-02-27T14:30:05.123
=== ACTIVITY TRACKING COMPLETED ===
```

---

## Common Test Cases

### Test Case 1: Simple Activity (Running)
```bash
curl -X POST http://localhost:8082/api/activities/create \
  -H "Content-Type: application/json" \
  -d '{"userId":"u1","type":"RUNNING","duration":30,"caloriesBurned":300,"startTime":"2026-02-27T10:00:00"}'
```

### Test Case 2: Activity with Additional Metrics
```bash
curl -X POST http://localhost:8082/api/activities/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId":"u2",
    "type":"CYCLING",
    "duration":60,
    "caloriesBurned":500,
    "startTime":"2026-02-27T11:00:00",
    "additionalMetrics":{"distance":25,"elevation":500,"avgSpeed":25}
  }'
```

### Test Case 3: Gym Activity
```bash
curl -X POST http://localhost:8082/api/activities/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId":"u3",
    "type":"WEIGHT_TRAINING",
    "duration":90,
    "caloriesBurned":400,
    "startTime":"2026-02-27T17:00:00",
    "additionalMetrics":{"exercises":5,"sets":15}
  }'
```

---

## Troubleshooting Checklist

- [ ] Application restarted after config change?
- [ ] Console shows connection to MongoDB Atlas?
- [ ] IP is whitelisted in MongoDB Atlas Network Access?
- [ ] Credentials are correct (apoorv / apoorv@123)?
- [ ] API returns response with generated ID?
- [ ] Document appears in MongoDB Atlas collections?
- [ ] Timestamps are populated in response?
- [ ] Console logs show "Activity saved successfully!"?

---

## If Still Not Working

1. Check if there's a connection error in the console
2. Verify the MongoDB Atlas connection string is correct
3. Make sure your firewall isn't blocking outbound connections
4. Try testing the connection directly with mongosh:
   ```bash
   mongosh "mongodb+srv://apoorv:apoorv%40123@fitnessactivities.9zex1mo.mongodb.net/fitnessactivity"
   ```

