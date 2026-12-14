# GreenSpace

GreenSpace is an Android app for looking after indoor plants. It helps people remember when to water each plant and whether it is sitting in the right amount of light. It is free and works offline.

I made it for my Programming for Mobile Devices course. It is built with Kotlin, Jetpack Compose and Material 3.

## The problem

A lot of people buy an indoor plant and lose it within a few weeks because they forget to water it or leave it in the wrong spot. Most plant apps cost money or need an account, which puts beginners off.

## What the app does

- **Home:** my plants as a grid of cards. Plants that need water today or are overdue are shown first under "Needs water today". Each card says in words how many days are left, and the plant block changes colour and tilts as the day gets closer.
- **Add plant:** type a nickname and pick the plant type from a list of 50 plants with pictures, so you do not need to know the name.
- **Plant details:** how often to water, how much light it likes and when it was last watered. "Watered today" saves today's date, with a small water splash and a short vibration. You can take a photo of your own plant with the camera, and delete a plant with Undo.
- **Light check:** pick one of my plants, put the phone where it stands and the light sensor shows the light in lux and says if it is a good spot for that plant, too dark or too bright (direct sun). "Save reading" keeps the result on that plant, so each plant has its own saved reading with a date.
- **Settings:** turn the daily watering reminder on or off, pick the time and send a test reminder.
- **Daily reminder:** a notification once a day that names the plants that need water.
- Works offline, no account. Follows the phone's dark mode. Screen reader labels and big touch targets.

## Database

The app uses a Room database with two tables.

**PlantType** (the list of known indoor plants, filled in when the app first opens)

| Column | Meaning |
| - | - |
| id | unique number |
| name | plant name |
| waterEveryDays | how many days between watering |
| lightNeed | Low, Medium or High |
| imageName | name of the picture for this plant (in assets/plant_pictures) |


**MyPlant** (the plants the user owns)

| Column | Meaning |
| - | - |
| id | unique number |
| nickname | name the user gives the plant |
| photoUri | the user's own photo |
| lastWateredDate | date it was last watered |
| lastLightLux | last saved light reading in lux (empty until checked) |
| lastLightDate | date of the last saved light reading |
| plantTypeId | links to PlantType (foreign key) |


One plant type can have many of the user's plants.

## Where the plant care values come from

The watering and light values for the 50 plants in `app/src/main/assets/plants.json` were checked against the NC State Extension Gardener Plant Toolbox (https://plants.ces.ncsu.edu/) in December 2026. I changed 18 values that did not match it.

- Light: "full sun" or "a sunny window" became High, "bright indirect" or "filtered" light became Medium, and "prefers shade" or "low light" became Low.
- Watering: the source does not give a number of days. It says things like "keep the soil moist" or "let the soil dry out between waterings". I turned that into a rough number of days (about 4 to 7 days for moist, 7 to 10 days for "let the top dry", 14 to 21 days for "let it dry completely"). So the days are a guide, not an exact rule.
- Light Check: a plant counts as happy from 500 lux (Low), 2500 lux (Medium) or 10000 lux (High). This follows the usual extension guidance of about 50, 250 and 1000 foot-candles for low, medium and high light indoors. Above 10000 lux (Low) or 20000 lux (Medium) the app says "Too bright here", because the source warns that direct sun can scorch these plants (for example the peace lily and fiddle leaf fig pages). High light plants have no top limit. These limits are a rough guide too.

## Plant pictures

The small plant pictures in the Add Plant list are free photos from Wikimedia Commons. The photographer and licence of each one are listed in [docs/image-credits.md](docs/image-credits.md).

## Tech

- Kotlin

- Jetpack Compose with Material 3

- Room database

- ViewModel

- Navigation Compose

- WorkManager (daily reminder) and notifications

- SharedPreferences (reminder settings)

- Coil (shows photos)

- Light sensor and camera

- Minimum Android version: 35

## Status

Finished for Assignment 2. All screens from the proposal work: Home, Add Plant, Plant Details (Watered today, camera photo, delete with Undo), Light Check (live reading for each plant, too dark or too bright, saved reading per plant) and Settings, plus the daily watering reminder, dark mode and 50 plants with pictures. Plant care values were checked against NC State Extension. The database is on version 2 (light reading columns added to MyPlant).
