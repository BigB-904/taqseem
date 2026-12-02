# Taqseem (تقسیم)

An offline-first Android app for running aid distribution drives. Volunteers register families and record handouts on their phones even where there is no signal. Everything is saved on the phone first and syncs to a PHP and MySQL server when the network comes back. Built for my Software for Mobile Devices (SMD) course.

## What it does

- **Drives:** a coordinator creates a drive with its items, the quantity each family gets and the stock, then shares the drive code. Volunteers join with the code.
- **Family registration:** name, CNIC, phone, area, household size, needs, urgency and an optional photo. Each family gets a token number.
- **Tokens that never collide:** each volunteer is given a block of token numbers by the server, so two phones working offline at the same time never issue the same token. A new block is fetched when one runs out.
- **Handouts:** pick the items for a family and take a photo as proof. The app warns when a family has already received an item.
- **Duplicate detection:** the server flags a CNIC registered twice. The coordinator reviews the pair and either merges them or marks them as different families.
- **Announcements and notifications** through Firebase Cloud Messaging, for everyone in a drive or only volunteers with pending families.
- **Offline-first sync:** records and photos go into a local SQLite database, and a background loop uploads them every 10 seconds once the phone is online.
- **English and Urdu**, switchable in the app.
- **Accounts:** sign up as a coordinator or volunteer, with a password reset link sent by email.

## How it is built

```
Android app (Kotlin)                          PHP backend                  Services
  Activities + XML layouts                    one script per endpoint      Firebase Cloud Messaging
  SQLite (MyDBHelper) as the local store  ->  mysqli, MySQL database   ->  (HTTP v1, service-account JWT)
  Sync loop every 10 s (Sync.kt)              photos saved to images/      Gmail SMTP for reset links
  Volley for HTTP, Picasso for images
```

The backend escapes every string input and casts every number before it reaches SQL, hashes passwords with `password_hash`, and blocks direct downloads of `.json` and `.sql` files.

## Setup

### 1. Backend (XAMPP or any PHP and MySQL server)

1. Copy `backend/` to `htdocs/taqseem/`.
2. Create a database named `taqseem` and import `backend/taqseem.sql`. `conn.php` connects as `root` with no password, XAMPP's default; change it for a real server.
3. **Password reset emails:** copy `backend/mail.example.php` to `backend/mail.php` and fill in a Gmail address and an app password.
4. **Push notifications:** download a service account key from your Firebase project (Project settings > Service accounts) and save it as `backend/service_account.json`.

`mail.php` and `service_account.json` are in `.gitignore`.

### 2. Firebase

Create a Firebase project, add an Android app with the package name `com.fast.taqseem`, and download its `google-services.json` into `app/`. The build needs this file. It is not in the repository because it holds the project's API key.

### 3. Server address

Set `server_ip` in `app/src/main/res/values/strings.xml`:

- `10.0.2.2` (the default) reaches the PC from the Android emulator.
- For a real phone, use your PC's address on the same Wi-Fi network, for example `192.168.1.20`.

### 4. Build and run

Open the project in Android Studio and run it, or from the command line:

```bash
./gradlew assembleDebug        # Windows: gradlew.bat assembleDebug
```

It needs the Android SDK with API level 37 and JDK 17 or newer (Android Studio includes one).

## Project structure

```
app/src/main/java/com/fast/taqseem/
  *Activity.kt        one screen each: login, drives, families, handouts, duplicates, sync, settings ...
  *Adapter.kt         RecyclerView adapters
  MyDBHelper.kt       local SQLite store (offline data)
  Sync.kt             background upload and download loop
  Net.kt              server address and Volley request queue
  TaqseemMessagingService.kt   Firebase push notifications
app/src/main/res/
  values/strings.xml, values-ur/strings.xml   English and Urdu text
backend/
  *.php               API endpoints (login, signup, create_drive, upload_family, ...)
  taqseem.sql         database schema
  fcm.php             sends push notifications through FCM HTTP v1
  send_mail.php       minimal Gmail SMTP client for reset links
```

## Changes since submission

- `google-services.json` is no longer in the repository; each developer adds their own (see Setup).
- The server address defaulted to one PC's private IP. It is now `10.0.2.2` for the emulator, with instructions for real phones.
- Added `backend/mail.example.php` as a template for the email settings, and the `backend/images/` folder that photo uploads need.
- Added the Gradle wrapper scripts (`gradlew`, `gradlew.bat`) so the project builds from the command line.

## Author

Muhammad Bilal ([@BigB-904](https://github.com/BigB-904), 23i-0595)
