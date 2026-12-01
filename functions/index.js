const { onDocumentCreated } = require("firebase-functions/v2/firestore");
const { initializeApp } = require("firebase-admin/app");
const { getFirestore } = require("firebase-admin/firestore");
const { getMessaging } = require("firebase-admin/messaging");

initializeApp();

/**
 * Triggers whenever a document is created in 'notifications/{notificationId}' and sends
 * a high-priority FCM push notification to the recipient user's device token so alerts
 * arrive immediately even when HostelFix is completely closed.
 */
exports.sendPushOnNotificationCreated = onDocumentCreated(
  "notifications/{notificationId}",
  async (event) => {
    const data = event.data?.data();
    if (!data) return;

    // Do not push already-read self-activity logs
    if (data.isRead === true || data.read === true) return;

    const userId = data.userId;
    if (!userId) return;

    const userSnap = await getFirestore().collection("users").doc(userId).get();
    const fcmToken = userSnap.data()?.fcmToken;
    if (!fcmToken) {
      console.log(`No FCM token registered for user ${userId}`);
      return;
    }

    const title = data.title || "HostelFix Update";
    const body = data.message || "Your complaint has received an update.";
    const complaintId = data.complaintId || "";

    await getMessaging().send({
      token: fcmToken,
      notification: {
        title,
        body,
      },
      data: {
        title,
        message: body,
        complaintId,
      },
      android: {
        priority: "high",
        notification: {
          channelId: "hostelfix_updates_channel",
          priority: "high",
          defaultSound: true,
        },
      },
    });
  }
);
