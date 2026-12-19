const { onDocumentWritten } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getMessaging } = require("firebase-admin/messaging");
const { logger } = require("firebase-functions");

initializeApp();

const DATABASE_ID = "ai-studio-android-8412bd32-1bf0-4fc6-ae3c-924308c7b943";
const TOPIC_ALL_USERS = "all_users";
const CHANNEL_SOUND = "noor_live_alerts_sound_v2";
const CHANNEL_SILENT = "noor_live_alerts_silent";

function pickString(data, keys) {
  if (!data) return "";
  for (const key of keys) {
    const val = data[key];
    if (typeof val === "string" && val.trim().length > 0) {
      return val.trim();
    }
  }
  return "";
}

function pickBoolean(data, keys, fallback = false) {
  if (!data) return fallback;
  for (const key of keys) {
    const val = data[key];
    if (typeof val === "boolean") return val;
    if (typeof val === "number") return val !== 0;
    if (typeof val === "string") {
      const normalized = val.trim().toLowerCase();
      if (["true", "1", "yes"].includes(normalized)) return true;
      if (["false", "0", "no"].includes(normalized)) return false;
    }
  }
  return fallback;
}

function getUpdatedAtSeconds(data) {
  const ts = data && data.updatedAt;
  if (!ts) return 0;
  if (typeof ts.seconds === "number") return ts.seconds;
  if (typeof ts._seconds === "number") return ts._seconds;
  if (typeof ts.toMillis === "function") return Math.floor(ts.toMillis() / 1000);
  if (typeof ts === "number") return Math.floor(ts > 1e12 ? ts / 1000 : ts);
  return 0;
}

function kotlinHashCode(str) {
  let hash = 0;
  for (let i = 0; i < str.length; i++) {
    hash = (Math.imul(31, hash) + str.charCodeAt(i)) | 0;
  }
  return (hash >>> 0).toString(16);
}

function computeNotificationId(data) {
  const explicit = pickString(data, ["notificationId", "notifId", "id"]);
  if (explicit) return explicit;
  const title = pickString(data, ["title", "titleBn", "titleEn"]);
  const message = pickString(data, ["message", "body", "messageBn", "description"]);
  const targetUrl = pickString(data, ["targetUrl", "linkUrl", "url", "actionUrl"]);
  const seconds = getUpdatedAtSeconds(data);
  const raw = `${seconds}|${title}|${message}|${targetUrl}`;
  return `live_${kotlinHashCode(raw)}`;
}

function safeHttpsUrl(rawUrl) {
  const trimmed = (rawUrl || "").trim();
  if (/^https:\/\//i.test(trimmed)) {
    return trimmed;
  }
  return "";
}

/**
 * Triggers automatically whenever Admin Panel writes `notifications/live_notification`
 * in the Islam Shikkha Firestore database.
 * Sends a high-priority FCM push (notification + data) to topic `all_users` so devices
 * receive the alert with sound even when the app is completely closed or locked.
 *
 * NOTE: If your Firestore database is located in a region other than `us-central1`
 * or `asia-east1`, change `region` below to match your Firestore database location.
 */
exports.sendLiveNotificationPush = onDocumentWritten(
  {
    document: "notifications/live_notification",
    database: DATABASE_ID,
    region: "asia-east1",
    retry: false,
  },
  async (event) => {
    const afterSnap = event.data && event.data.after;
    if (!afterSnap || !afterSnap.exists) {
      logger.info("live_notification deleted — skipping push.");
      return;
    }

    const afterData = afterSnap.data() || {};
    const beforeSnap = event.data && event.data.before;
    const beforeData = beforeSnap && beforeSnap.exists ? beforeSnap.data() || {} : {};

    const enabled = pickBoolean(afterData, ["enabled", "active"], false);
    if (!enabled) {
      logger.info("live_notification disabled — skipping push.");
      return;
    }

    const title = pickString(afterData, ["title", "titleBn", "titleEn"]) || "ইসলাম শিক্ষা";
    const message = pickString(afterData, ["message", "body", "messageBn", "description"]);
    if (!title && !message) {
      logger.warn("live_notification has empty title & message — skipping push.");
      return;
    }

    const afterId = computeNotificationId(afterData);
    const beforeEnabled = pickBoolean(beforeData, ["enabled", "active"], false);
    const beforeId = beforeSnap && beforeSnap.exists ? computeNotificationId(beforeData) : "";

    // Avoid duplicate pushes on unrelated re-saves
    if (beforeEnabled && afterId === beforeId) {
      logger.info("live_notification unchanged (same ID) — skipping duplicate push.", { afterId });
      return;
    }

    const playSound = Object.prototype.hasOwnProperty.call(afterData, "playSound")
      ? pickBoolean(afterData, ["playSound"], true)
      : true;
    const priorityRaw = pickString(afterData, ["priority"]).toLowerCase();
    const isHighPriority = priorityRaw !== "low" && priorityRaw !== "min";
    const targetUrl = safeHttpsUrl(
      pickString(afterData, ["targetUrl", "linkUrl", "url", "actionUrl"])
    );
    const channelId = playSound ? CHANNEL_SOUND : CHANNEL_SILENT;

    const fcmMessage = {
      topic: TOPIC_ALL_USERS,
      notification: {
        title,
        body: message,
      },
      data: {
        notificationId: afterId,
        title,
        message,
        body: message,
        targetUrl,
        playSound: playSound ? "true" : "false",
        priority: priorityRaw || "high",
      },
      android: {
        priority: isHighPriority ? "high" : "normal",
        ttl: 3600 * 1000, // 1 hour TTL
        notification: {
          channelId,
          icon: "ic_notification_noor",
          visibility: "PUBLIC",
          defaultSound: playSound,
          defaultVibrateTimings: playSound,
          priority: isHighPriority ? "HIGH" : "DEFAULT",
          tag: afterId,
        },
      },
    };

    try {
      const responseId = await getMessaging().send(fcmMessage);
      logger.info("FCM push sent successfully to topic all_users", {
        responseId,
        notificationId: afterId,
        playSound,
        channelId,
      });
    } catch (error) {
      logger.error("Failed to send FCM push", { error: String(error), notificationId: afterId });
    }
  }
);
