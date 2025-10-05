# Hospital Appointment System

> A modern Android app that makes booking doctor appointments as easy as ordering food online! Built with Kotlin and Firebase.

## See It In Action

### First Layer - Getting Started
<table>
<tr>
<td width="50%">

![Landing Page](screenshots/landing_page.png)

*Clean login/register page for both patients and doctors*

</td>
<td width="50%">

![Main Page](screenshots/main_page.png)

*Your personal healthcare hub - search doctors and manage appointments*

</td>
</tr>
</table>

### Second Layer - Booking Experience
<table>
<tr>
<td width="50%">

![First Appointment Page](screenshots/appointment_empty_slots.png)

*Pick your preferred time slot from available options*

</td>
<td width="50%">

![Second Appointment Page](screenshots/appointment_busy_slots.png)

*Real-time updates show which slots are already taken*

</td>
</tr>
</table>

## What It Does

Ever been frustrated with calling hospitals to book appointments? This app solves that! 

**For Patients:**
- Browse doctors by specialty (cardiology, neurology, etc.)
- Book appointments in real-time
- Manage your upcoming visits
- See which time slots are available

**For Doctors:**
- View your appointment schedule
- Manage patient bookings
- Update your availability

## Built With

- **Kotlin** - Because Java is versatile
- **Firebase** - For real-time magic and secure authentication
- **MVVM Architecture** - Clean, maintainable code
- **Material Design** - Beautiful, intuitive UI

## Quick Start

1. Clone this repo
2. Open in Android Studio
3. Add your `google-services.json` (Firebase setup)
4. Hit run

```bash
git clone ...
cd hospital-appointment-system
```

##  How It Works

**The Good Stuff:**
- **Real-time sync** - When someone books a slot, it disappears for everyone else instantly
- **Smart UI** - Clean, intuitive design that doesn't make you want to throw your phone
- **Secure** - Firebase handles all the authentication headaches
- **Scalable** - Built to handle thousands of users without breaking a sweat

**Technical Highlights:**
- MVVM pattern keeps code organized
- Firebase Realtime Database for instant updates
- Data binding for reactive UI
- Proper separation of concerns



