const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_1";
const BOB_UID = "bob_uid_2";
const ADMIN_UID = "admin_uid_main";
const ADMIN_EMAIL = "nskskkskssd@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function adminContext(verified = true) {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: verified,
  });
}

test("Unauthenticated context: denied on users, unfiltered lists, and all writes; allowed on public config/notice/ad get", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("admins").get());
  await assertFails(db.collection("cloud_hadiths").get());
  await assertFails(db.collection("cloud_statuses").get());
  await assertFails(db.collection("cloud_sponsors").get());
  await assertFails(db.collection("cloud_notifications").get());
  await assertFails(db.collection("app_config").get());
  await assertFails(db.collection("notices").get());
  await assertFails(db.collection("notices").doc("other_notice").get());
  await assertFails(db.collection("ads").get());
  await assertFails(db.collection("ads").doc("other_ad").get());
  await assertFails(db.collection("custom_admin_collection").doc("doc_1").get());
  await assertFails(db.collection("notices").doc("main_notice").set({ enabled: true }));
  await assertFails(db.collection("ads").doc("splash_ad").set({ enabled: true }));
  await assertFails(db.collection("app_config").doc("update_config").set({ enabled: true }));

  await assertFails(db.collection("ads").doc("banner_ad").set({ enabled: true }));
  await assertFails(db.collection("notifications").get());
  await assertFails(db.collection("notifications").doc("live_notification").get());
  await assertFails(db.collection("notifications").doc("live_notification").set({ enabled: true }));

  // Every app installer (even before signing in) can read active public content & specific config/notice/ad docs
  await assertSucceeds(db.collection("cloud_hadiths").where("active", "==", true).get());
  await assertSucceeds(db.collection("cloud_statuses").where("active", "==", true).get());
  await assertSucceeds(db.collection("cloud_sponsors").where("active", "==", true).get());
  await assertSucceeds(db.collection("cloud_notifications").where("active", "==", true).get());
  await assertSucceeds(db.collection("app_config").doc("main").get());
  await assertSucceeds(db.collection("app_config").doc("update_config").get());
  await assertSucceeds(db.collection("notices").doc("main_notice").get());
  await assertSucceeds(db.collection("ads").doc("splash_ad").get());
  await assertSucceeds(db.collection("ads").doc("banner_ad").get());
});

test("Email spoofing test: unverified admin email is rejected", async () => {
  const spoofDb = adminContext(false).firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("cloud_hadiths").doc("hadith_spoof").set({
      categoryKey: "prayer",
      arabic: "الصلاة عماد الدين",
      translationBn: "নামাজ দ্বীনের খুঁটি",
      translationEn: "Prayer is the pillar of religion",
      narratorBn: "বর্ণনায়: উমর (রা.)",
      narratorEn: "Narrated by Umar (RA)",
      reference: "Baihaqi",
      verificationCode: "verified",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(spoofDb.collection("users").get());
  await assertFails(spoofDb.collection("notices").doc("main_notice").set({ enabled: true, title: "Spoof", message: "No", type: "info" }));
  await assertFails(spoofDb.collection("ads").doc("splash_ad").set({ enabled: true, durationSeconds: 5, title: "Spoof", message: "No" }));
  await assertFails(spoofDb.collection("app_config").doc("update_config").set({ enabled: true, forceUpdate: false, latestVersion: "2.0", message: "No", downloadUrl: "https://example.com" }));
});

test("Users collection: PII isolation, partial update, and admin analytics listing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = adminContext(true).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      appLanguage: "bn",
      isOnline: true,
      lastSeen: created,
      lastActiveAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Akter",
      isOnline: true,
      lastSeen: new Date(Date.now() - 1000),
      lastActiveAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // User cannot self-modify blocked flags
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isBlocked: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      email: "bob@example.com",
      appLanguage: "en",
      isOnline: true,
      lastSeen: created,
      lastActiveAt: created,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").get());

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin can block/unblock user and list users
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      isBlocked: true,
      blocked: true,
    })
  );

  // Blocked user can still read own profile to see block state, and active user can update presence
  await assertSucceeds(bobDb.collection("users").doc(BOB_UID).get());

  const snap = await assertSucceeds(adminDb.collection("users").get());
  if (snap.size !== 2) {
    throw new Error(`Expected 2 users, got ${snap.size}`);
  }
});

test("Cloud Hadiths & Statuses: Admin CRUD and user active=true filtering", async () => {
  const adminDb = adminContext(true).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("cloud_hadiths").doc("h_cloud_1").set({
      categoryKey: "prayer",
      arabic: "بُنِيَ الإِسْلامُ عَلَى خَمْسٍ",
      translationBn: "ইসলামের ভিত্তি পাঁচটি বিষয়ের ওপর প্রতিষ্ঠিত।",
      translationEn: "Islam is built upon five pillars.",
      narratorBn: "বর্ণনায়: ইবনে উমর (রা.)",
      narratorEn: "Narrated by Ibn Umar (RA)",
      reference: "Sahih al-Bukhari 8",
      verificationCode: "verified",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("cloud_hadiths").where("active", "==", true).get());
  await assertFails(aliceDb.collection("cloud_hadiths").get());
  await assertFails(aliceDb.collection("cloud_hadiths").doc("h_cloud_1").update({ translationBn: "Hacked" }));

  await assertSucceeds(
    adminDb.collection("cloud_statuses").doc("status_1").set({
      titleBn: "জুম্মার দিনের সুন্নাহ",
      titleEn: "Friday Sunnah Reminder",
      bodyBn: "আজ পবিত্র জুম্মার দিন।",
      bodyEn: "Today is Friday.",
      arabicText: "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
      category: "jummah",
      reference: "Sunan Abi Dawud 1047",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("cloud_statuses").where("active", "==", true).get());
  await assertFails(aliceDb.collection("cloud_statuses").get());
});

test("Cloud Sponsors, Broadcast Notifications & App Config: Admin control and URL safety", async () => {
  const adminDb = adminContext(true).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  // Admin can write any document across collections; non-admin cannot write sponsors
  await assertFails(
    aliceDb.collection("cloud_sponsors").doc("bad_sponsor").set({
      sponsorName: "Bad",
      titleBn: "Test",
      titleEn: "Test",
      descriptionBn: "Desc",
      descriptionEn: "Desc",
      ctaLabelBn: "Open",
      ctaLabelEn: "Open",
      targetUrl: "https://example.com",
      placement: "home",
      active: true,
      createdBy: ALICE_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid HTTPS sponsor succeeds
  await assertSucceeds(
    adminDb.collection("cloud_sponsors").doc("sponsor_1").set({
      sponsorName: "Halal Mart",
      titleBn: "রমজানের বিশেষ কালেকশন",
      titleEn: "Ramadan Special Collection",
      descriptionBn: "সুন্নাহ পণ্য ও আতর।",
      descriptionEn: "Sunnah essentials & attar.",
      ctaLabelBn: "ভিজিট করুন",
      ctaLabelEn: "Visit Now",
      targetUrl: "https://example.com/ramadan",
      placement: "home",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("cloud_sponsors").where("active", "==", true).get());
  await assertFails(aliceDb.collection("cloud_sponsors").get());
  await assertFails(aliceDb.collection("cloud_sponsors").doc("sponsor_1").delete());

  // Broadcast notification (e.g., Ramadan start)
  await assertSucceeds(
    adminDb.collection("cloud_notifications").doc("notif_ramadan_1").set({
      titleBn: "পবিত্র রমজান শুরু হয়েছে",
      titleEn: "Ramadan Has Begun",
      bodyBn: "রোজার নিয়ত ও সেহরির সময় দেখে নিন।",
      bodyEn: "Check tonight's Sehri time and Ramadan schedule.",
      category: "ramadan",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("cloud_notifications").where("active", "==", true).get());
  await assertFails(aliceDb.collection("cloud_notifications").get());
  await assertFails(aliceDb.collection("cloud_notifications").doc("notif_ramadan_1").update({ active: false }));

  // App config with sponsorBannerEnabled
  await assertSucceeds(
    adminDb.collection("app_config").doc("main").set({
      announcementBn: "নতুন হাদিস যুক্ত হয়েছে।",
      announcementEn: "New Hadiths added.",
      announcementEnabled: true,
      sponsorBannerEnabled: true,
      featuredStatusBn: "সর্বদা সত্য বলুন।",
      featuredStatusEn: "Always speak the truth.",
      supportEmail: ADMIN_EMAIL,
      updatedBy: ADMIN_UID,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("app_config").doc("main").get());
  await assertFails(aliceDb.collection("app_config").get());
});

test("Admin global read/write and user get access on notices/main_notice, ads/splash_ad, app_config/update_config", async () => {
  const adminDb = adminContext(true).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Admin writes notices/main_notice, ads/splash_ad, app_config/update_config, and arbitrary admin collections
  await assertSucceeds(
    adminDb.collection("notices").doc("main_notice").set({
      enabled: true,
      title: "জরুরি নোটিশ",
      message: "রমজানের নতুন সময়সূচি যুক্ত হয়েছে।",
      type: "info",
    })
  );
  await assertSucceeds(
    adminDb.collection("ads").doc("splash_ad").set({
      enabled: true,
      durationSeconds: 5,
      title: "ইসলামিক বইমেলা",
      message: "বিশেষ ছাড়ে বই সংগ্রহ করুন।",
      imageUrl: "https://example.com/banner.png",
      targetUrl: "https://example.com",
      buttonText: "দেখুন",
    })
  );
  await assertSucceeds(
    adminDb.collection("app_config").doc("update_config").set({
      enabled: true,
      forceUpdate: false,
      latestVersion: "1.1",
      message: "নতুন ফিচারসহ আপডেট করুন।",
      downloadUrl: "https://example.com/app.apk",
    })
  );
  await assertSucceeds(
    adminDb.collection("ads").doc("banner_ad").set({
      enabled: true,
      appName: "Bikroy",
      subtitle: "Google Play",
      iconUrl: "https://example.com/icon.png",
      targetUrl: "https://play.google.com/store/apps/details?id=com.bikroy",
      buttonText: "INSTALL",
      badgeType: "play_store",
      badgeIconUrl: "",
    })
  );
  await assertSucceeds(
    adminDb.collection("notifications").doc("live_notification").set({
      enabled: true,
      title: "লাইভ আপডেট",
      message: "নতুন নোটিফিকেশন এসেছে",
      targetUrl: "https://example.com",
      playSound: true,
      priority: "high",
      notificationId: "notif_001",
    })
  );
  await assertSucceeds(
    adminDb.collection("custom_admin_collection").doc("doc_1").set({ note: "Admin full control" })
  );
  await assertSucceeds(adminDb.collection("custom_admin_collection").get());

  // Any app user (signed-in or unauthenticated installer) can get the specific public documents
  const anonDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(anonDb.collection("notices").doc("main_notice").get());
  await assertSucceeds(anonDb.collection("ads").doc("splash_ad").get());
  await assertSucceeds(anonDb.collection("ads").doc("banner_ad").get());
  await assertSucceeds(anonDb.collection("app_config").doc("update_config").get());
  await assertSucceeds(aliceDb.collection("notices").doc("main_notice").get());
  await assertSucceeds(aliceDb.collection("ads").doc("splash_ad").get());
  await assertSucceeds(aliceDb.collection("ads").doc("banner_ad").get());
  await assertSucceeds(aliceDb.collection("app_config").doc("update_config").get());
  await assertSucceeds(aliceDb.collection("notifications").doc("live_notification").get());

  // Normal user cannot list, write, or read other docs in notices, ads, notifications, or custom collections
  await assertFails(aliceDb.collection("notices").get());
  await assertFails(aliceDb.collection("notices").doc("other_notice").get());
  await assertFails(aliceDb.collection("notices").doc("main_notice").update({ enabled: false }));
  await assertFails(aliceDb.collection("ads").get());
  await assertFails(aliceDb.collection("ads").doc("other_ad").get());
  await assertFails(aliceDb.collection("ads").doc("splash_ad").delete());
  await assertFails(aliceDb.collection("ads").doc("banner_ad").update({ enabled: false }));
  await assertFails(aliceDb.collection("notifications").get());
  await assertFails(aliceDb.collection("notifications").doc("other_notif").get());
  await assertFails(aliceDb.collection("notifications").doc("live_notification").update({ enabled: false }));
  await assertFails(aliceDb.collection("app_config").doc("update_config").update({ forceUpdate: true }));
  await assertFails(aliceDb.collection("custom_admin_collection").doc("doc_1").get());
});

test("Cloud Stories & Parts: signed-in active=true read only, denied when signed out, admin-only write", async () => {
  const adminDb = adminContext(true).firestore();
  const anonDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("cloud_stories").doc("story_1").set({
      title: "সত্যবাদিতার পুরস্কার",
      summary: "একজন সৎ মানুষের শিক্ষণীয় ঘটনা।",
      content: "",
      reference: "আল-কুরআন",
      active: true,
      orderIndex: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("cloud_stories").doc("story_1").collection("parts").doc("part_1").set({
      partNumber: 1,
      title: "পর্ব ১",
      content: "মূল ঘটনার প্রথম অংশ এখানে...",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Hidden/draft story
  await assertSucceeds(
    adminDb.collection("cloud_stories").doc("story_draft").set({
      title: "খসড়া",
      active: false,
      createdAt: now,
    })
  );

  // Unauthenticated / signed-out users are strictly denied
  await assertFails(anonDb.collection("cloud_stories").where("active", "==", true).get());
  await assertFails(anonDb.collection("cloud_stories").doc("story_1").get());
  await assertFails(anonDb.collection("cloud_stories").doc("story_1").collection("parts").where("active", "==", true).get());

  // Signed-in users can query active=true stories & parts
  await assertSucceeds(aliceDb.collection("cloud_stories").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("cloud_stories").doc("story_1").get());
  await assertSucceeds(aliceDb.collection("cloud_stories").doc("story_1").collection("parts").where("active", "==", true).get());

  // Cannot read draft, unfiltered list, or write
  await assertFails(aliceDb.collection("cloud_stories").get());
  await assertFails(aliceDb.collection("cloud_stories").doc("story_draft").get());
  await assertFails(aliceDb.collection("cloud_stories").doc("story_1").update({ title: "Hacked" }));
  await assertFails(aliceDb.collection("cloud_stories").doc("story_1").collection("parts").doc("part_1").delete());
});

