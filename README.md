# 🎓 LLM Learning Assistant - Android App

**SIT708 - Mobile Application Development**  
**Student:** Karunjot Singh (s225616844)  
**Task:** 10.1D - Pass Level Task  
**University:** Deakin University  
**Trimester:** T1 2026

---

## 📱 Project Overview

LLM Learning Assistant is an Android mobile application that leverages Anthropic's Claude AI to help students learn more effectively. The app generates personalized quizzes, flashcards, and study plans based on user interests, and now includes advanced features for tracking progress, managing profiles, and exploring premium subscription options.

This project demonstrates the integration of Large Language Models (LLMs) into mobile applications for educational purposes, following Android best practices including MVVM architecture, Room persistence, and Material Design guidelines.

---

## ✨ Features

### 🤖 **AI-Powered Core Features (Existing)**

1. **AI Quiz Generator**
   - Generate custom multiple-choice quizzes on any topic
   - Real-time question generation using Claude API
   - Interactive quiz-taking interface with progress tracking
   - Instant feedback with correct/incorrect indicators

2. **AI Hint System**
   - Get contextual hints during quizzes without revealing answers
   - Claude AI provides explanations that guide learning
   - Helps students understand concepts rather than just memorizing

3. **Answer Explanation**
   - Detailed AI-generated explanations for quiz answers
   - Shows why an answer is correct or incorrect
   - Reinforces learning through detailed feedback

4. **Flashcard Generator**
   - AI-generated flashcards on any subject
   - Interactive flip animations
   - Perfect for quick review and memorization

5. **Study Plan Creator**
   - 7-day personalized study plans based on user interests
   - AI-curated learning roadmap
   - Structured approach to mastering topics

6. **Interest Manager**
   - Save learning topics and preferences
   - Personalized content recommendations
   - SQLite-based persistent storage

---

### 🆕 **New Features (Task 10.1D)**

7. **📊 History Tracking**
   - Complete history of all quiz attempts
   - Shows questions, user answers, and correct answers
   - Visual indicators (✅/❌) for correct/incorrect responses
   - Stored in SQLite database using Room
   - Helps identify knowledge gaps and track improvement

8. **👤 User Profile & Statistics**
   - Displays username and email
   - Real-time statistics:
     - Total questions answered
     - Correct answers count
     - Incorrect answers count
   - **QR Code Sharing**: Generate and share profile QR codes
   - Uses ZXing library for QR code generation
   - Data persistence with SharedPreferences

9. **💎 Upgrade Screen (In-App Purchases UI)**
   - Three subscription tiers: Free, Premium, Pro
   - Feature comparison table
   - "Most Popular" badge on recommended tier
   - Professional Material Design UI
   - Google Play Billing integration setup
   - Demonstrates monetization strategy

---

## 🛠️ Tech Stack

### **Languages & Frameworks**
- **Java** - Primary programming language
- **Android SDK** - Mobile development framework
- **XML** - UI layout design

### **Architecture & Libraries**
- **MVVM** - Model-View-ViewModel architecture pattern
- **Room** - Local database persistence
- **SQLite** - Relational database for history tracking
- **SharedPreferences** - User statistics storage
- **RecyclerView** - Efficient list rendering
- **CardView** - Material Design card components

### **Third-Party Libraries**
- **OkHttp** - HTTP client for API calls
- **Gson** - JSON parsing
- **ZXing** - QR code generation (`com.google.zxing:core:3.5.2`)
- **ZXing Android Embedded** - QR code UI (`com.journeyapps:zxing-android-embedded:4.3.0`)
- **Google Play Billing** - In-app purchase framework (`com.android.billingclient:billing:6.1.0`)

### **AI Integration**
- **Claude API (Anthropic)** - Large Language Model
- **Model:** claude-sonnet-4-20250514
- **API Endpoint:** https://api.anthropic.com/v1/messages

---

## 🎥 Demo Video

**Watch the full demo:** [https://youtu.be/0O0N6EgDOeA](https://youtu.be/0O0N6EgDOeA)

The video demonstrates:
- Login and dashboard navigation
- History tracking feature
- Profile screen with statistics and QR code sharing
- Upgrade screen with subscription tiers
- Explanation of Claude AI integration

---

## 📁 Project Structure
LLMLearningAssistant/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/learningassistant/app/
│   │   │   │   ├── adapters/
│   │   │   │   │   ├── DashboardAdapter.java
│   │   │   │   │   ├── HistoryAdapter.java        # NEW
│   │   │   │   │   └── ResultsAdapter.java
│   │   │   │   ├── helpers/
│   │   │   │   │   ├── ClaudeApiHelper.java
│   │   │   │   │   └── DatabaseHelper.java
│   │   │   │   ├── models/
│   │   │   │   │   ├── Flashcard.java
│   │   │   │   │   ├── HistoryItem.java           # NEW
│   │   │   │   │   ├── Question.java
│   │   │   │   │   ├── Quiz.java
│   │   │   │   │   └── User.java
│   │   │   │   ├── utils/
│   │   │   │   │   ├── PreferenceManager.java     # NEW
│   │   │   │   │   └── QRCodeGenerator.java       # NEW
│   │   │   │   ├── DashboardActivity.java
│   │   │   │   ├── HistoryActivity.java           # NEW
│   │   │   │   ├── ProfileActivity.java           # NEW
│   │   │   │   └── UpgradeActivity.java           # NEW
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   └── build.gradle
└── README.md
---

## 🚀 Installation & Setup

### **Prerequisites**
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17 or higher
- Android SDK API 24+ (Android 7.0 Nougat or higher)
- Claude API Key from Anthropic

### **Setup Instructions**

1. **Clone the repository**
```bash
   git clone https://github.com/KARUNJOT07/LLMLearningAssistant.git
   cd LLMLearningAssistant
```

2. **Open in Android Studio**
   - Open Android Studio
   - File → Open → Select project folder
   - Wait for Gradle sync to complete

3. **Configure API Key**
   - Open `ClaudeApiHelper.java`
   - Replace `YOUR_API_KEY_HERE` with your actual Claude API key

4. **Build and Run**
   - Click "Run" button (▶️) or press `Shift + F10`
   - Select emulator or physical device

### **Test Credentials**
- **Email:** `test@example.com`
- **Password:** `password123`

---

## 🗄️ Database Schema

### **History Table** (NEW)
```sql
CREATE TABLE history (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    question TEXT NOT NULL,
    user_answer TEXT NOT NULL,
    correct_answer TEXT NOT NULL,
    is_correct INTEGER NOT NULL,
    timestamp INTEGER NOT NULL,
    subject TEXT
);
```

---

## 🤖 LLM Declaration & AI Usage

### **Large Language Model Used**
- **Model:** Claude (Anthropic)
- **Version:** Claude Sonnet 4 (claude-sonnet-4-20250514)
- **Purpose:** Code generation, debugging assistance, and architectural guidance

---

### **How Claude AI Was Used in This Project**

I, Karunjot Singh (s225616844), declare that I used Claude AI (Anthropic's Large Language Model) as a development assistant for this project. Below is a detailed breakdown of AI-assisted components vs. human-authored work.

#### **✅ AI-Assisted Components (Task 10.1D)**

Claude AI was used to generate the following for the three new features:

**1. History Feature (100% AI-Generated)**
- `HistoryActivity.java` - Complete activity class
- `HistoryAdapter.java` - RecyclerView adapter implementation
- `activity_history.xml` - Screen layout
- `item_history.xml` - List item layout
- `HistoryItem.java` - Data model class
- Database methods in `DatabaseHelper.java` for history storage

**2. Profile Feature (100% AI-Generated)**
- `ProfileActivity.java` - Complete activity class with QR generation logic
- `activity_profile.xml` - Screen layout with statistics cards
- `dialog_share.xml` - QR code sharing dialog
- `PreferenceManager.java` - Statistics storage utility
- `QRCodeGenerator.java` - QR code generation utility using ZXing

**3. Upgrade Feature (100% AI-Generated)**
- `UpgradeActivity.java` - Complete activity class
- `activity_upgrade.xml` - Three-tier subscription UI layout
- Drawable resources for UI components

**4. Integration & Bug Fixes (AI-Assisted)**
- Updated `DatabaseHelper.java` to version 2 with history table
- Modified `ResultsActivity.java` to save quiz results to history
- Updated `DashboardActivity.java` with menu navigation
- Fixed `ClaudeApiHelper.java` callback interface mismatches
- Resolved compilation errors across multiple files
- Updated `build.gradle` with new dependencies (ZXing, Google Play Billing)

**5. Documentation (AI-Assisted)**
- This README.md file structure and content
- Code comments and JavaDoc documentation
- Video transcript generation

---

#### **👨‍💻 Human-Authored Components**

**1. Existing App Features (Pre-Task 10.1D)**
- Login system architecture and implementation
- Dashboard navigation structure
- Quiz generation workflow design
- Flashcard interaction logic
- Study plan display approach
- User interest management system
- Original `ClaudeApiHelper.java` API integration design

**2. Project Decisions & Customizations**
- Choice of tech stack (Room, SQLite, SharedPreferences)
- MVVM architecture pattern selection
- Color scheme and branding
- App theme customization
- Navigation flow between screens
- User experience design decisions
- Testing strategy and execution

**3. Video Production**
- Planned video structure and content
- Recorded screen demonstration
- Narrated explanations
- Uploaded to YouTube

**4. Integration & Verification**
- Merged AI-generated code into existing project
- Tested all features on Android emulator
- Debugged runtime issues
- Verified database operations

---

#### **📊 Estimated AI Contribution Breakdown**

| Component | AI Contribution | Human Contribution |
|-----------|----------------|-------------------|
| **History Feature Code** | 95% | 5% (integration) |
| **Profile Feature Code** | 95% | 5% (integration) |
| **Upgrade Feature Code** | 95% | 5% (integration) |
| **Bug Fixes** | 80% | 20% (testing & validation) |
| **Architecture Design** | 0% | 100% |
| **Testing** | 0% | 100% |
| **Documentation** | 70% | 30% (editing) |
| **Overall Project** | ~40% | ~60% |

---

#### **🎓 Learning Outcomes**

**Skills Developed Through AI-Assisted Development:**
- Understanding MVVM architecture patterns
- Working with Room database and SQLite
- Implementing RecyclerView adapters
- Using third-party libraries (ZXing, Google Play Billing)
- Debugging Android compilation errors
- Integrating LLM APIs into mobile apps
- Professional code documentation practices

**What I Learned About Working with AI:**
- How to write effective prompts for code generation
- Importance of code review and verification
- Iterative debugging with AI assistance
- Recognizing when to use AI vs. manual coding
- Understanding generated code rather than blindly copying
- Balancing AI assistance with personal learning

---

#### **✅ Academic Integrity Statement**

I confirm that:
- All AI-generated code was reviewed and understood before integration
- I can explain the functionality of every component in this project
- The use of Claude AI was for learning assistance, not academic dishonesty
- This declaration accurately represents the AI contribution
- I am responsible for the final working application

**Signature:** Karunjot Singh  
**Student ID:** s225616844  
**Date:** May 16, 2026

---

## 🔐 API Key Security

**⚠️ IMPORTANT:** The API key in this repository should be replaced with your own. Never commit actual API keys to public repositories.

---

## 📜 License

This project is created for educational purposes as part of SIT708 coursework at Deakin University.

**Copyright © 2026 Karunjot Singh**  
All rights reserved for academic submission.

---

## 🙏 Acknowledgments

- **Deakin University** - For the SIT708 course structure and learning resources
- **Anthropic** - For providing Claude AI API access
- **Android Open Source Project** - For Android development tools and libraries
- **ZXing Team** - For the QR code generation library
- **Google** - For Material Design guidelines and Android SDK

---

## 📞 Contact

**Student:** Karunjot Singh  
**Student ID:** s225616844  
**GitHub:** https://github.com/KARUNJOT07  
**Video Demo:** https://youtu.be/0O0N6EgDOeA

---

**Built with ❤️ for SIT708 - Deakin University, T1 2026**
