# \# 🛡️ EchoProof

# 

# \### Your Phone. Your Silent Digital Witness.

# 

# > \*\*A privacy-first, AI-powered, tamper-evident event verification system built for Android.\*\*

# 

# EchoProof transforms a smartphone into a \*\*digital witness\*\* capable of detecting important real-world events, generating privacy-preserving evidence fingerprints, and helping verify whether recorded evidence has been tampered with.

# 

# Built as a prototype for the \*\*iQOO Hackathon 2026\*\*.

# 

# \---

# 

# \# 📱 The Problem

# 

# Important real-world events can happen suddenly:

# 

# \- 🚗 Road accidents

# \- 💥 Physical impacts

# \- 🚨 Emergency situations

# \- 📍 Unexpected incidents

# \- ⚠️ Suspicious environmental events

# 

# Traditional evidence collection often depends on:

# 

# \- Continuous video recording

# \- Continuous audio recording

# \- Cloud uploads

# \- Large storage requirements

# 

# This creates serious problems related to:

# 

# ❌ Privacy  

# ❌ Storage  

# ❌ Surveillance  

# ❌ Data exposure  

# ❌ Trust and tampering  

# 

# \---

# 

# \# 💡 Our Solution — EchoProof

# 

# EchoProof introduces a different approach:

# 

# \## \*\*Don't continuously record everything. Detect the event.\*\*

# 

# When the phone detects a significant event, EchoProof can process relevant device and environmental signals to generate a \*\*privacy-preserving evidence capsule\*\*.

# 

# Instead of acting like a surveillance recorder, EchoProof aims to become a:

# 

# > 🛡️ \*\*Privacy-preserving digital witness.\*\*

# 

# \---

# 

# \# 🔥 Key Concept

# 

# The EchoProof pipeline is:

# 

# ```text

# 📱 Smartphone Sensors

# &#x20;       ↓

# 📊 Feature Extraction

# &#x20;       ↓

# 🤖 On-Device Event Detection

# &#x20;       ↓

# 🔐 Privacy Processing

# &#x20;       ↓

# \#️⃣ Cryptographic Evidence Hash

# &#x20;       ↓

# 🗂️ Evidence Capsule

# &#x20;       ↓

# ✅ Verification

# ````

# 

# The system focuses on creating a \*\*tamper-evident digital fingerprint\*\* rather than permanently storing continuous raw recordings.

# 

# \---

# 

# \# ✨ Core Features

# 

# \## 👁️ Witness Mode

# 

# EchoProof includes a \*\*Witness Mode\*\* designed to monitor device signals and detect significant events.

# 

# Possible signals include:

# 

# \* 📱 Accelerometer

# \* 🔄 Gyroscope

# \* 🎤 Audio features

# \* 📍 Location

# \* 📷 Camera-assisted evidence

# \* ⏱️ Timestamp information

# 

# \---

# 

# \## 💥 Impact Detection

# 

# The application includes an impact detection system that analyzes smartphone sensor data.

# 

# ```text

# Sensor Activity

# &#x20;     ↓

# Impact Detection

# &#x20;     ↓

# Event Confidence

# &#x20;     ↓

# Evidence Generation

# ```

# 

# This can help identify unusual physical events such as sudden impacts.

# 

# \---

# 

# \## 🎤 Privacy-Aware Audio Detection

# 

# EchoProof includes an `AudioPrivacyDetector` designed around the idea of privacy-aware environmental event detection.

# 

# The goal is to focus on \*\*event characteristics\*\* rather than treating the application as a continuous conversation recorder.

# 

# \---

# 

# \## 📷 Camera Evidence Management

# 

# The application includes camera evidence management functionality for handling visual evidence when required by the event workflow.

# 

# \---

# 

# \## 📍 Location Tracking

# 

# EchoProof can associate relevant location information with an evidence event.

# 

# Possible evidence metadata includes:

# 

# ```text

# 📍 Location

# 🕒 Timestamp

# 📱 Device Context

# ⚡ Event Type

# 📊 Confidence Information

# ```

# 

# \---

# 

# \## 🔐 Cryptographic Evidence Protection

# 

# EchoProof uses cryptographic techniques to support tamper-evident evidence.

# 

# Conceptually:

# 

# ```text

# Event Metadata

# &#x20;     +

# Sensor Features

# &#x20;     +

# Timestamp

# &#x20;     +

# Context Information

# &#x20;       ↓

# &#x20;    SHA-256

# &#x20;       ↓

# &#x20;Evidence Fingerprint

# ```

# 

# If evidence information is modified, verification can detect that the fingerprint no longer matches.

# 

# \---

# 

# \## 🗃️ Evidence Vault

# 

# Generated events can be organized inside an \*\*Evidence Vault\*\*.

# 

# The vault is designed to help users:

# 

# \* View detected events

# \* Access evidence information

# \* Review event details

# \* Track event history

# \* Verify evidence integrity

# 

# \---

# 

# \## 🔎 Evidence Verification

# 

# EchoProof includes a verification workflow.

# 

# ```text

# Original Evidence

# &#x20;      ↓

# Generate Hash

# &#x20;      ↓

# Store Evidence Fingerprint

# &#x20;      ↓

# Later Verification

# &#x20;      ↓

# Recalculate Hash

# &#x20;      ↓

# Compare Results

# ```

# 

# \### Result:

# 

# ```text

# ✅ MATCH → Evidence appears unchanged

# 

# ❌ MISMATCH → Evidence may have been modified

# ```

# 

# \---

# 

# \# 🚨 Emergency Features

# 

# EchoProof also includes emergency-oriented functionality.

# 

# The application architecture contains support for:

# 

# \* 🚨 Emergency workflows

# \* 👥 Emergency contacts

# \* 📍 Location information

# \* 🛡️ Event detection

# \* 📱 Device trust

# 

# \---

# 

# \# 🔒 Privacy-First Philosophy

# 

# Privacy is one of the most important principles behind EchoProof.

# 

# Instead of:

# 

# ```text

# ❌ Record Everything

# ❌ Store Everything

# ❌ Upload Everything

# ```

# 

# EchoProof aims for:

# 

# ```text

# ✅ Detect Events

# ✅ Process Relevant Signals

# ✅ Generate Evidence Metadata

# ✅ Create Tamper-Evident Fingerprints

# ```

# 

# \### Core Principle

# 

# > \*\*The phone should become a witness without becoming a surveillance device.\*\*

# 

# \---

# 

# \# 🏗️ Project Architecture

# 

# ```text

# ┌─────────────────────────────┐

# │        ECHOPROOF APP        │

# └──────────────┬──────────────┘

# &#x20;              │

# &#x20;              ▼

# ┌─────────────────────────────┐

# │        WITNESS ENGINE       │

# │                             │

# │  • Sensors                  │

# │  • Audio                    │

# │  • Camera                   │

# │  • Location                 │

# └──────────────┬──────────────┘

# &#x20;              │

# &#x20;              ▼

# ┌─────────────────────────────┐

# │      EVENT DETECTION        │

# │                             │

# │  • Impact Detection         │

# │  • Signal Processing        │

# │  • Event Confidence         │

# └──────────────┬──────────────┘

# &#x20;              │

# &#x20;              ▼

# ┌─────────────────────────────┐

# │       PRIVACY ENGINE        │

# │                             │

# │  • Privacy-Aware Processing │

# │  • Metadata Generation      │

# └──────────────┬──────────────┘

# &#x20;              │

# &#x20;              ▼

# ┌─────────────────────────────┐

# │       CRYPTO ENGINE         │

# │                             │

# │  • SHA-256                  │

# │  • Evidence Fingerprint     │

# │  • Integrity Verification   │

# └──────────────┬──────────────┘

# &#x20;              │

# &#x20;              ▼

# ┌─────────────────────────────┐

# │       EVIDENCE VAULT        │

# │                             │

# │  • Local Database           │

# │  • Evidence Capsules        │

# │  • Event Timeline           │

# └─────────────────────────────┘

# ```

# 

# \---

# 

# \# 🧠 Technology Stack

# 

# \## 📱 Android Development

# 

# \* \*\*Kotlin\*\*

# \* \*\*Android SDK\*\*

# \* \*\*Jetpack Compose\*\*

# \* \*\*Android Architecture Components\*\*

# 

# \---

# 

# \## 📊 Smartphone Capabilities

# 

# EchoProof is designed around smartphone capabilities such as:

# 

# \* Accelerometer

# \* Gyroscope

# \* Microphone

# \* Camera

# \* GPS / Location Services

# 

# \---

# 

# \## 🗃️ Data Layer

# 

# The project includes:

# 

# \* Room Database

# \* Local data storage

# \* DAO architecture

# \* Repository pattern

# \* Evidence entities

# 

# \---

# 

# \## 🏛️ Application Architecture

# 

# The application follows a structured architecture using components such as:

# 

# ```text

# UI

# │

# ├── Screens

# ├── Components

# ├── Navigation

# │

# ViewModels

# │

# Repositories

# │

# Local Database

# │

# Sensors / Camera / Audio / Location

# │

# Cryptographic Evidence Engine

# ```

# 

# \---

# 

# \# 📂 Project Structure

# 

# ```text

# EchoProof

# │

# ├── 📁 app

# │   │

# │   ├── 📁 audio

# │   │   └── AudioPrivacyDetector.kt

# │   │

# │   ├── 📁 camera

# │   │   └── CameraEvidenceManager.kt

# │   │

# │   ├── 📁 crypto

# │   │   └── CryptoEngine.kt

# │   │

# │   ├── 📁 data

# │   │   ├── local

# │   │   ├── model

# │   │   └── repository

# │   │

# │   ├── 📁 location

# │   │   └── LocationTracker.kt

# │   │

# │   ├── 📁 sensor

# │   │   ├── ImpactDetector.kt

# │   │   └── SensorMonitorEngine.kt

# │   │

# │   ├── 📁 service

# │   │   └── WitnessForegroundService.kt

# │   │

# │   └── 📁 ui

# │       ├── components

# │       ├── navigation

# │       ├── screens

# │       ├── theme

# │       └── viewmodel

# │

# ├── 📁 gradle

# │

# ├── 📁 apk

# │   └── EchoProof.apk

# │

# ├── 📄 build.gradle.kts

# ├── 📄 settings.gradle.kts

# ├── 📄 gradle.properties

# └── 📄 README.md

# ```

# 

# \---

# 

# \# 📱 Application Screens

# 

# EchoProof includes multiple application experiences, including:

# 

# \### 🚀 Onboarding

# 

# \* Splash Screen

# \* Welcome Screen

# \* Sign Up

# \* Sign In

# \* Privacy Agreement

# \* Terms

# \* Permission Setup

# \* Device Setup

# \* Emergency Contact Setup

# 

# \---

# 

# \### 🛡️ Core Experience

# 

# \* Home Dashboard

# \* Witness Mode

# \* Event Detection

# \* Evidence Vault

# \* Event Details

# \* Reality Timeline

# \* Evidence Verification

# 

# \---

# 

# \### 🚨 Safety Features

# 

# \* Emergency Screen

# \* Live Location

# \* Emergency Contact Management

# 

# \---

# 

# \### ⚙️ Settings \& Privacy

# 

# \* Privacy Center

# \* Account Settings

# \* Device Trust

# \* Sync Status

# 

# \---

# 

# \# 🔄 Evidence Lifecycle

# 

# ```text

# 1️⃣ Witness Mode Active

# &#x20;         ↓

# 2️⃣ Sensors Monitor Environment

# &#x20;         ↓

# 3️⃣ Significant Event Detected

# &#x20;         ↓

# 4️⃣ Event Features Processed

# &#x20;         ↓

# 5️⃣ Evidence Metadata Created

# &#x20;         ↓

# 6️⃣ Cryptographic Fingerprint Generated

# &#x20;         ↓

# 7️⃣ Evidence Stored in Vault

# &#x20;         ↓

# 8️⃣ Evidence Can Be Verified Later

# ```

# 

# \---

# 

# \# 🧪 Testing

# 

# The project currently includes tests for important components such as:

# 

# \* `CryptoEngineTest`

# \* `ImpactDetectorTest`

# 

# Testing is important because evidence integrity and event detection require reliable behavior.

# 

# \---

# 

# \# 📦 APK Installation

# 

# The latest prototype APK is available in:

# 

# ```text

# apk/EchoProof.apk

# ```

# 

# \### Installation Steps

# 

# 1\. Download `EchoProof.apk`

# 2\. Transfer it to an Android device if necessary

# 3\. Open the APK

# 4\. Allow installation from the appropriate source if Android asks

# 5\. Install EchoProof

# 6\. Launch the application

# 

# \---

# 

# \# 🚀 How to Run the Project

# 

# \## Requirements

# 

# \* Android Studio

# \* Android SDK

# \* Java / JDK compatible with the project

# \* Android device or emulator

# 

# \---

# 

# \## Clone the Repository

# 

# ```bash

# git clone https://github.com/Shubham07jee/EchoProof-iQOO-Hackathon-2026.git

# ```

# 

# Open the project in \*\*Android Studio\*\*.

# 

# \---

# 

# \## Build the Project

# 

# Using the terminal:

# 

# \### Windows

# 

# ```bash

# .\\gradlew.bat assembleDebug

# ```

# 

# \### Linux / macOS

# 

# ```bash

# ./gradlew assembleDebug

# ```

# 

# \---

# 

# \# 🎯 Why EchoProof?

# 

# Modern smartphones contain powerful sensors and computing capabilities.

# 

# EchoProof explores a simple but powerful idea:

# 

# > \*\*What if your smartphone could act as a trustworthy witness without continuously recording your life?\*\*

# 

# Instead of maximizing surveillance, EchoProof focuses on:

# 

# 🛡️ Privacy

# 📱 Smartphone intelligence

# 🤖 Event detection

# 🔐 Cryptographic integrity

# 📍 Contextual evidence

# ⚡ Fast response

# 

# \---

# 

# \# 🏆 Built For

# 

# \## iQOO Hackathon 2026

# 

# EchoProof is designed as a \*\*phone-first innovation concept\*\*, exploring how modern smartphone hardware can be used creatively for:

# 

# \* On-device intelligence

# \* Sensor-based event detection

# \* Privacy-preserving computing

# \* Digital evidence integrity

# \* Emergency assistance

# 

# \---

# 

# \# 🔮 Future Roadmap

# 

# Future versions of EchoProof could include:

# 

# \* 🤖 Advanced on-device AI models

# \* 🧠 Improved event classification

# \* 📊 Better confidence scoring

# \* 🔐 Hardware-backed cryptographic signing

# \* 🌐 Secure evidence synchronization

# \* 👥 Trusted emergency sharing

# \* 📡 Offline-first emergency workflows

# \* 📱 Enhanced device trust verification

# \* 🔗 QR-based evidence verification

# \* 🧾 Exportable evidence reports

# 

# \---

# 

# \# ⚠️ Prototype Disclaimer

# 

# EchoProof is currently a \*\*prototype / hackathon project\*\*.

# 

# It is not intended to replace:

# 

# \* Emergency services

# \* Law enforcement procedures

# \* Certified forensic tools

# \* Professional legal evidence systems

# 

# The application explores privacy-preserving and tamper-evident approaches to smartphone-based event documentation.

# 

# \---

# 

# \# 👨‍💻 Developer

# 

# \*\*Shubham Chaudhari\*\*

# 

# GitHub: \[@Shubham07jee](https://github.com/Shubham07jee)

# 

# \---

# 

# \# ⭐ EchoProof

# 

# \## \*\*Your Phone. Your Silent Digital Witness.\*\*

# 

# > \*\*Detect. Protect. Prove.\*\*

# 

# 

