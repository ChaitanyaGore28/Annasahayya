const {onSchedule} = require("firebase-functions/v2/scheduler");
const {logger} = require("firebase-functions/v2");
const admin = require("firebase-admin");

admin.initializeApp();
const db = admin.database();
const storage = admin.storage();

exports.cleanupExpiredFood = onSchedule({
  schedule: "0 0 * * *", // Every day at 00:00 UTC (midnight). Use "every 1 hours" for testing.
  timeZone: "UTC", // Adjust if needed (e.g., "Asia/Kolkata").
  timeoutSeconds: 300, // Increase if your DB is large (max 540 seconds).
  memory: "256MiB", // Adjust based on DB size.
}, async (context) => {
  try {
    const snapshot = await db.ref().once("value");

    const deletions = [];

    snapshot.forEach((userSnap) => {
      const donationsSnap = userSnap.child("Donations");
      if (donationsSnap.exists()) {
        donationsSnap.forEach((dateSnap) => {
          dateSnap.forEach((foodSnap) => {
            const expDateStr = foodSnap.child("expirationDate").val();
            if (expDateStr) {
              const expDate = new Date(expDateStr);
              if (expDate < new Date()) {
                // Queue DB deletion
                deletions.push(foodSnap.ref.remove());

                // Optionally delete image from Storage
                const imageUrl = foodSnap.child("imageUrl").val();
                if (imageUrl) {
                  try {
                    const urlParts = imageUrl.split("/o/");
                    if (urlParts[1]) {
                      const filePath = decodeURIComponent(urlParts[1].split("?")[0]);
                      const bucket = storage.bucket("annasahayya-4cb84.appspot.com"); // Replace with your bucket name if different
                      deletions.push(bucket.file(filePath).delete());
                    }
                  } catch (error) {
                    logger.warn(`Failed to delete image for ${foodSnap.key}: ${error.message}`);
                  }
                }
              }
            }
          });
        });
      }
    });

    // Wait for all deletions to complete
    await Promise.all(deletions);

    logger.info(`Cleanup completed. Processed ${deletions.length / 2} items.`);
    return null;
  } catch (error) {
    logger.error(`Cleanup failed: ${error.message}`);
    throw new Error("Cleanup failed");
  }
});
