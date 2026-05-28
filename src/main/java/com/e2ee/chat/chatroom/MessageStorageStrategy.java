package com.e2ee.chat.chatroom;

/**
 * An enum to store three possible strategies to store the messages sent between users.
 */
public enum MessageStorageStrategy {
    /**
     * Encrypted messages are stored in a cloud database and available at all
     * time for an online user. Even when user joins from new device,
     * the messages will be available.
    */
    DATABASE,
    /**
     * Messages are stored **only locally** on user devices.
     * If we try to send a message, but it's recipient is not currently online,
     * it will stay on hold until both of us are online.
     */
    DEVICE_ONLY,
    /**
     * This strategy is a mix of both:
     * If both users are online the messages are only stored locally.
     * If an online user sends a message to an offline user,
     * the encrypted messages will be stored in the cloud
     * until the offline user logs in - then they will be deleted from the cloud.
     */
    HYBRID,
    /**
     * This is DEVICE_ONLY But also the messages are deleted from local database once chat is closed
     */
    VOLATILE
}
