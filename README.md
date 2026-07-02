# ☕ Moonbrew Café Mobile Application

An Android café ordering application developed using Kotlin, XML and Firebase. The application allows customers to register, log in, browse café products, add items to a cart, place orders, make payments, and submit feedback.

---

## 📖 Overview

Moonbrew Café is a mobile application designed to support a café ordering workflow through a user-friendly Android interface. The app includes customer authentication, product browsing, cart management, order creation, payment storage, order status handling and feedback submission.

The project uses Firebase Authentication for account access and Firebase Firestore as the cloud database for storing users, products, orders, order details, payments and feedback.

This project demonstrates Android development, Firebase integration, database-backed functionality, GUI design, user input handling and mobile application development using Kotlin.

---

## ✨ Features

- Customer welcome screen
- Customer registration
- Customer login
- Firebase Authentication integration
- Product browsing
- Product categories
- Shopping cart functionality
- Quantity management in cart
- Order creation
- Order details storage
- Payment type selection
- Order status handling
- Feedback submission
- Firebase Firestore database integration

---

## 🛠 Tech Stack

- Kotlin
- Android Studio
- XML layouts
- Firebase Authentication
- Firebase Firestore
- Gradle
- Glide
- Material Components

---

## 📸 Screenshots

### Welcome Page

![Welcome Page](screenshots/welcome-page.png)

### Login Page

![Login Page](screenshots/login-page.png)

### Register Page

![Register Page](screenshots/register-page.png)

### Cart Page

![Cart Page](screenshots/cart-page.png)

---

## 🗄 Firebase Firestore Database

The app uses Firebase Firestore to store and manage application data.

### Main Collections

- `Admin`
- `Customers`
- `Products`
- `Orders`
- `OrderDetails`
- `Payment`
- `Feedback`

A Firebase Firestore database document is included in the repository:

```text
docs/firebase-firestore-database.docx
```

This document shows the Firestore collections, example documents and Firebase security rules used during development.

---

## 🔐 Firebase Rules

The Firestore rules were designed to restrict access based on authenticated users. Customers can access their own customer records, products can be read by authenticated users, orders and related payment/order detail records are linked to customer ownership, and feedback can be created by authenticated customers.

The Firebase rules are documented in:

```text
docs/firebase-firestore-database.docx
```

---

## 📂 Project Structure

```text
Moonbrew-Cafe-App/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/cafeapp/
│   │   │   │   ├── data/model/
│   │   │   │   ├── ui/auth/
│   │   │   │   ├── ui/cart/
│   │   │   │   ├── ui/feedback/
│   │   │   │   ├── ui/home/
│   │   │   │   ├── ui/order/
│   │   │   │   └── MainActivity.kt
│   │   │   └── res/
│   │   │       ├── drawable/
│   │   │       ├── layout/
│   │   │       ├── menu/
│   │   │       └── values/
│   │   └── test/
│   ├── build.gradle.kts
│   └── google-services.json
│
├── docs/
│   └── firebase-firestore-database.docx
│
├── screenshots/
│   ├── welcome-page.png
│   ├── login-page.png
│   ├── register-page.png
│   └── cart-page.png
│
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradlew
├── gradlew.bat
└── README.md
```

---

## ▶️ How to Run

1. Open the project in Android Studio.
2. Allow Gradle to sync.
3. Connect the project to Firebase or use the included Firebase configuration.
4. Ensure Firebase Authentication and Firestore are enabled in Firebase Console.
5. Run the app on an Android emulator or physical Android device.

---

## 🔧 Firebase Setup Notes

To run this project with your own Firebase project:

1. Create a Firebase project.
2. Enable Firebase Authentication.
3. Enable Cloud Firestore.
4. Add an Android app inside Firebase.
5. Download your own `google-services.json`.
6. Replace the existing file inside:

```text
app/google-services.json
```

7. Create the required Firestore collections listed above.

---

## 📚 Programming Concepts Demonstrated

- Android Activity lifecycle
- Kotlin programming
- XML UI design
- Firebase Authentication
- Firestore CRUD operations
- Data modelling
- Cart management
- Order processing
- Input validation
- Event-driven programming
- Mobile application navigation
- Gradle-based Android project structure

---

## 🎓 What I Learned

During this project, I developed practical experience in:

- Building Android applications using Kotlin
- Designing mobile user interfaces with XML
- Connecting an Android app to Firebase services
- Using Firebase Authentication for customer login and registration
- Structuring Firestore collections for real application data
- Implementing cart, order, payment and feedback functionality
- Debugging Android and Firebase-related issues
- Managing a larger mobile application project in Android Studio

---

## 📌 Notes

This project was developed for educational purposes as part of a university mobile application development module.

Some Firebase configuration and database records may need to be recreated if the project is run on a different Firebase account.

---

## 🔐 Firebase Configuration Notice

For security reasons, the real `google-services.json` file is **not included** in this public repository.

To run the app locally:

1. Create your own Firebase project.
2. Add an Android app inside Firebase Console.
3. Download your own `google-services.json`.
4. Place it inside the `app/` folder:

```text
app/google-services.json
```

A safe template is included:

```text
app/google-services.example.json
```

Do not commit your real `google-services.json` file to a public repository.
