# Islam Shikkha — Firebase Cloud Function (Live FCM Push)

এই Cloud Function-টি আপনার অ্যাডমিন প্যানেল থেকে `notifications/live_notification` সেভ হলেই স্বয়ংক্রিয়ভাবে **`all_users`** টপিকে **FCM পুশ নোটিফিকেশন** পাঠিয়ে দেবে—ফলে ইউজারের অ্যাপ পুরোপুরি বন্ধ বা ফোন লক থাকলেও ঠিক ফেসবুকের মতো শব্দ ও ভাইব্রেশনসহ নোটিফিকেশন যাবে।

## ডেপ্লয় করার নিয়ম (মাত্র একবার)

> **প্রয়োজনীয়:** Firebase প্রজেক্টে (`gen-lang-client-0385093572`) **Blaze (Pay-as-you-go)** প্ল্যান চালু থাকতে হবে (তবে ফ্রি কোটায় মাসে ২০ লাখ ফাংশন কল ফ্রি থাকে)।

1. কম্পিউটারে **Node.js 20+** ইনস্টল করা থাকলে টার্মিনালে Firebase CLI ইনস্টল ও লগইন করুন:
   ```bash
   npm install -g firebase-tools
   firebase login
   ```

2. এই প্রজেক্টের ফোল্ডারে গিয়ে সঠিক প্রজেক্ট সিলেক্ট করুন:
   ```bash
   firebase use gen-lang-client-0385093572
   ```

3. `functions` ফোল্ডারে প্যাকেজ ইনস্টল করুন:
   ```bash
   cd functions
   npm install
   cd ..
   ```

4. Cloud Function ডেপ্লয় করুন:
   ```bash
   firebase deploy --only functions
   ```

## গুরুত্বপূর্ণ নোট
- **Region মিলিয়ে নিন:** Firebase Console → **Firestore Database** → লোকেশন চেক করুন। `functions/index.js`-এ `region: "asia-east1"` দেওয়া আছে; আপনার Firestore অন্য রিজিয়নে (যেমন `asia-south1` বা `us-central1`) থাকলে ডেপ্লয়ের আগে সেটি বদলে নিন।
- **ডাটাবেজ ID:** `ai-studio-android-8412bd32-1bf0-4fc6-ae3c-924308c7b943` আগে থেকেই `functions/index.js`-এ বসানো আছে।
- **অ্যাডমিন প্যানেল চেঞ্জ লাগবে না:** আপনার অ্যাডমিন প্যানেল আগের মতোই `notifications/live_notification` ডকুমেন্টে লিখলেই এই ফাংশন স্বয়ংক্রিয়ভাবে সবার ফোনে পুশ পাঠাবে। (প্রতিবার নতুন নোটিফিকেশন পাঠানোর সময় `notificationId` বা `updatedAt` পরিবর্তন নিশ্চিত করুন।)
- **লগ দেখুন:** সমস্যা হলে চালাতে পারেন:
  ```bash
  firebase functions:log
  ```
