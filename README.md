# Bellis Trips (Android)

Fast campus food delivery, errands, and parcel trips for Egerton University & Njoro, built with Kotlin, Jetpack Compose, Material 3, Room, and Navigation Compose.

## Production Features
- **Home Hub & Animated Welcome**: World-class animated welcome splash with Bellis Trips mascot and personalized greetings, one-time interactive onboarding tour for new users, campus hotspot delivery selector, and shimmer skeleton loading animations.
- **Feed Me & Offline Menu Cache**: Search Njoro & Egerton partner kitchens and exact dish prices with instant Room offline caching so students can browse menus even with weak or zero campus internet.
- **Order History & +5 Delivery Rewards**: Signed-in students track live deliveries, view past trips (hotel, items, dates, statuses), reorder in one tap, and earn **+5 Bellis Points** upon confirmed delivery (redeem 40 points for free delivery).
- **Student Referral System**: Each student gets a unique referral code; invited friends receive **+5 welcome points** and the inviter earns **+15 bonus points** when the friend's first delivery completes.
- **Scout a Shop & Move Something**: Request items from any campus shop or calculate transparent errand fees across Campus Hotspots and Njoro & Beyond with WhatsApp checkout handoff.
- **Security & Admin Operations Console**: Student accounts use salted PBKDF2 passwords + 2 security questions for self-service recovery, with an Admin Identity-Verified Reset fallback. The Admin Console is restricted exclusively to `simonkaranjac@gmail.com` with 7-day password rotation, quick one-time access passwords, hotel/meal moderation, price editing, and order dispatch.

## Deploy to GitHub & Share the APK with Clients

1. **Push to GitHub** (from AI Studio's GitHub export menu or `git push origin main`).
2. **Download the APK from GitHub Actions**:
   - Open your repository's **Actions** tab -> select **Build & Publish Bellis Trips APK** -> download **`BellisTrips-APKs`** (`BellisTrips-release.apk`).
3. **Create a Direct Client Download Link (GitHub Releases)**:
   - Tag a release and push it:
     ```bash
     git tag v1.0.0
     git push origin v1.0.0
     ```
   - GitHub automatically attaches `BellisTrips-release.apk` under **Releases**, giving you a direct download URL to share on WhatsApp or campus groups.
   - *(Students install `BellisTrips-release.apk` directly on Android after allowing "Install from this source" when prompted.)*

### Local CLI Build
```bash
gradle :app:assembleRelease
```
Output APK: `app/build/outputs/apk/release/app-release.apk`
