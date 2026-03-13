# MongoDB Atlas Data Not Persisting - Complete Troubleshooting Guide

## Changes Made

### 1. ✅ Updated MongoDB Connection URI
**File:** `application.yml`
- Changed from: `mongodb://localhost:27017/fitnessactivity`
- Changed to: `mongodb+srv://apoorv:apoorv%40123@fitnessactivities.9zex1mo.mongodb.net/fitnessactivity?retryWrites=true&w=majority`

This was the **PRIMARY ISSUE** - you were trying to connect to localhost, but your database is on MongoDB Atlas!

### 2. ✅ Added MongoDB Configuration Class
**File:** `config/MongoConfig.java`
- Explicitly enables MongoDB repositories with proper base package scanning
- Ensures repositories are discovered correctly by Spring

### 3. ✅ Enhanced ActivityService with Comprehensive Logging
**File:** `service/ActivityService.java`
- Added SLF4J logging for better debugging
- Added try-catch with detailed error logging
- Added repository availability checks
- Logs full object states before and after save

### 4. ✅ Added Debug Logging Configuration
**File:** `application.yml`
- Added DEBUG level logging for MongoDB driver
- Added DEBUG level logging for Spring Data MongoDB
- Added DEBUG level logging for the activityservice package

## Step-by-Step Verification

### Step 1: Verify MongoDB Atlas Connection
1. Go to MongoDB Atlas dashboard
2. Navigate to Network Access → IP Whitelist
3. Ensure your machine's IP is whitelisted (or use 0.0.0.0/0 for testing)
4. Check Database Access credentials:
   - Username: `apoorv`
   - Password: Make sure it matches `apoorv%40123` (@ is URL encoded)

### Step 2: Test the API
```bash
curl -X POST http://localhost:8082/api/activities/create \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user123",
    "type": "RUNNING",
    "duration": 30,
    "caloriesBurned": 300,
    "startTime": "2026-02-27T10:00:00"
  }'
```

### Step 3: Check Console Logs
Look for these key log messages:
```
=== ACTIVITY TRACKING STARTED ===
Activity object created: ...
Repository available: true
Activity saved successfully!
Saved Activity ID: ...
Saved Activity CreatedAt: ...
=== ACTIVITY TRACKING COMPLETED ===
```

### Step 4: Verify in MongoDB Atlas
1. Go to MongoDB Atlas dashboard
2. Navigate to Browse Collections
3. Select database: `fitnessactivity`
4. Check collection: `activities`
5. You should see your saved document

## Common Issues & Solutions

### Issue 1: Connection Timeout Error
**Error:** `MongoTimeoutException` or connection refused
**Solution:** 
- Check IP whitelist in MongoDB Atlas
- Verify internet connectivity
- Check credentials in URI

### Issue 2: Authentication Failed
**Error:** `MongoAuthenticationException`
**Solution:**
- Verify username and password are correct
- Check if `@` is URL encoded as `%40`
- Ensure database user has access to the `fitnessactivity` database

### Issue 3: Database/Collection Not Found
**Error:** Document appears in response but not in MongoDB
**Solution:**
- Check if `fitnessactivity` database exists in Atlas
- Verify collection name is `activities` (lowercase)
- Check write concern settings

### Issue 4: Timestamps (createdAt, updatedAt) Are Null
**Error:** Response returns null for timestamp fields
**Solution:**
- Ensure `@EnableMongoAuditing` is present in main application class ✅ (Already done)
- Verify `@CreatedDate` and `@LastModifiedDate` annotations exist on model ✅ (Already done)

## If Data Still Doesn't Persist

### Perform These Checks:

1. **Check logs for connection errors:**
   ```bash
   # Look for these in console output:
   # - "connected to"
   # - "disconnected from"
   # - Any MongoException
   ```

2. **Verify all configuration files are loaded:**
   - Ensure `application.yml` is in `src/main/resources/`
   - Check Spring Boot starts with `port: 8082`

3. **Test MongoDB connection directly:**
   ```bash
   mongosh "mongodb+srv://apoorv:apoorv%40123@fitnessactivities.9zex1mo.mongodb.net/fitnessactivity" --eval "db.activities.find()"
   ```

4. **Verify repository is being used:**
   - Check that `ActivityRepository` extends `MongoRepository<Activity, String>`
   - Verify `@Document(collection = "activities")` annotation on model

## Important Notes

- The MongoDB URI now includes retry and write concern: `?retryWrites=true&w=majority`
- Database name must be: `fitnessactivity`
- Collection name must be: `activities` (from `@Document`)
- Ensure your Spring Boot application restarts with the new configuration

## Files Modified

1. `application.yml` - Updated MongoDB URI
2. `ActivityService.java` - Enhanced logging
3. `MongoConfig.java` - Created new configuration class
4. `ActivityserviceApplication.java` - Already has `@EnableMongoAuditing`

## Next Steps

1. **Restart your Spring Boot application**
2. **Run the test API call** (see Step 2 above)
3. **Check the detailed logs** (see Step 3 above)
4. **Verify in MongoDB Atlas** (see Step 4 above)

If you still face issues, please share:
- Console logs showing the error
- The response from the API call
- Screenshot from MongoDB Atlas showing the collections

