# Where to Eat

Margo Segui (msegui@wpi.edu) - working individually

## Project Idea:
Deciding where to eat is a struggle for people who find themselves always on the go
(e.g., students, travelers, work commuters), and with such a busy schedule, these 
people might also forget to eat. With this in mind, my project idea is to develop 
an application to help people find places/restaurants to eat the food that they are 
currently craving but is also nearest to their closest location. The application 
will also help to pick a restaurant if the user cannot decide which to choose just 
by the user shaking their device and will also send notifications that remind them 
it is time to eat (i.e., breakfast time, lunchtime, and dinner time notifications). 
This application would fit the ideas of Ubicomp as it utilizes the user's location 
context and input to find a restaurant that fits their cravings that is also near 
their current location. Additionally, it also utilizes the time context of the user 
to send appropriate meal time reminders. This application would be helpful because 
it eliminates some of the stress when trying to find somewhere to eat, and it also 
helps the user to remember to nourish their bodies with food.

## Plan for Requirements:
**Hardware sensors:**
- Accelerometer: shake detection used to signal "pick a restaurant at random"
- GPS: device's current location to find nearby restaurants

**Virtual sensor:**
- System clock: determine what time it is for meal time windows

**Background tasks:**
- WorkManager job that sends a notification reminding user to eat at the start of their meal time windows, only if enabled in the Settings

**History:**
- (Room) saves favorited restaurants with details of cuisine, location, and meal time

**Settings:**
- (DataStore) shake sensitivity, notifications on/off, and (optional) user's typical meal time windows

## Risks and Hidden Costs:
**Risks:**
- the shake detection maybe inconsistent and could result in false positives from dropping or bumping the phone, and also false negatives if shakes are not registered. To try and counter this, the user will have the ability to adjust the threshold in the Settings page
- another cost is the battery consumed from the scheduled meal-time notifications that are constantly running in the background

**Permissions:**
- Accelerometer: N/A
- GPS: fine/coarse location
- Notifications: `POST_NOTIFICATIONS`

**Costs:**
- API: Google Places API - requires a billing-enabled account, but is free for a month

## Progress:
**FP_1**
- Created bottom navigation
- MVVM structure implemented
- GPS hardware sensor implemented
- skeleton of 4 navigation pages created
**FP_2**
- accelerometer (shake) hardware sensor implemented
- system clock virtual sensor implemented
- background task: workmanager checking every 15 minutes to send quiet meal time reminders
- Room implementation: saves every shaken-picked restaurant with timestamp and meal time window (in context tab)
- DataStore implementation: saves light/dark mode settings, meal time window settings, and notification permissions (in settings tab)
- all privacy concerns outlined in privacy tab
- layout adapts to portrait and landscape

## How to Run and Test:
**One-time setup:** add Google Places key to `local.properties` in the project root, then rebuild:
```
PLACES_API_KEY=AIzaSyB_6WvbLmF03C8mP1b3OQ6cPjZtCm_iu3A
```
The service is **Google Places API (New)*** (Text Search), and the key's name is `PLACES_API_KEY`
1. Open  project in Android Studio
2. Open the Dashboard tab
3. Select desired location sharing level
4. (Optional) Enter food craving
5. Shake phone firmly to receive a restaurant recommendation based on meal time (and possibly craving) and device's location
6. Open the Context tab
7. View Active Rules
8. View Pick history
9. Select the heart icon to favorite a restaurant pick
10. Select the "Favorites only" button to view only favorited restaurants
11. Select "Clear all" to clear Pick history
12. Select "Clear" to confirm clear Pick history, or "Cancel" to cancel action
13. Open Privacy tab
14. View application permissions and data usage and storage
15. Open Settings tab
16. Select "System default"/"Light"/"Dark" to change the theme of the application
17. Drag the ends of Breakfast/Lunch/Dinner times to edit the meal time windows
18. Select "Reset to default times" to reset the meal times to the default times
19. Turn on meal time notifications by tapping the button right of "Remind me at meal times"
20. Test notifcations by selecting "Run background task now"

## References
- Android Sensors Overview: https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview
- Motion sensors (accelerometer): https://developer.android.com/develop/sensors-and-location/sensors/sensors_motion
- Fused Location Provider: https://developer.android.com/develop/sensors-and-location/location/retrieve-current
- Jetpack Compose Navigation: https://developer.android.com/jetpack/compose/navigation
- ViewModel and UI state: https://developer.android.com/topic/architecture/ui-layer
- Room: https://developer.android.com/training/data-storage/room
- DataStore: https://developer.android.com/topic/libraries/architecture/datastore
- WorkManager: https://developer.android.com/develop/background-work/background-tasks/persistent
- Notification runtime permission: https://developer.android.com/develop/ui/views/notifications/notification-permission
- Places API (New), Text Search: https://developers.google.com/maps/documentation/places/web-service/text-search