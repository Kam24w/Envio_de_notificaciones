package com.university.notifications.domain.model;

/**
 * Represents a member of the university community who can receive notifications.
 * Encapsulates all contact information required by every supported delivery channel,
 * ensuring that the notification infrastructure has everything it needs without
 * coupling channel-specific logic to the domain model.
 *
 * <p>Instances are built through the inner {@link Builder} to guarantee immutability
 * and clear, self-documenting construction at call sites.</p>
 */
public final class UniversityRecipient {

    private final String recipientId;
    private final String fullName;
    private final String emailAddress;
    private final String phoneNumber;
    private final String deviceToken;   // Required for push notifications

    private UniversityRecipient(Builder builder) {
        this.recipientId    = builder.recipientId;
        this.fullName       = builder.fullName;
        this.emailAddress   = builder.emailAddress;
        this.phoneNumber    = builder.phoneNumber;
        this.deviceToken    = builder.deviceToken;
    }

    // -------------------------------------------------------------------------
    // Accessors
    // -------------------------------------------------------------------------

    public String getRecipientId()   { return recipientId;   }
    public String getFullName()      { return fullName;       }
    public String getEmailAddress()  { return emailAddress;  }
    public String getPhoneNumber()   { return phoneNumber;   }
    public String getDeviceToken()   { return deviceToken;   }

    @Override
    public String toString() {
        return String.format("UniversityRecipient{id='%s', name='%s'}", recipientId, fullName);
    }

    // -------------------------------------------------------------------------
    // Builder
    // -------------------------------------------------------------------------

    public static final class Builder {

        private final String recipientId;
        private final String fullName;
        private String emailAddress = "";
        private String phoneNumber  = "";
        private String deviceToken  = "";

        /**
         * @param recipientId unique identifier (e.g., student or staff ID)
         * @param fullName    display name used in notification greetings
         */
        public Builder(String recipientId, String fullName) {
            if (recipientId == null || recipientId.isBlank())
                throw new IllegalArgumentException("recipientId must not be blank");
            if (fullName == null || fullName.isBlank())
                throw new IllegalArgumentException("fullName must not be blank");

            this.recipientId = recipientId;
            this.fullName    = fullName;
        }

        public Builder emailAddress(String emailAddress) {
            this.emailAddress = emailAddress;
            return this;
        }

        public Builder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }

        public Builder deviceToken(String deviceToken) {
            this.deviceToken = deviceToken;
            return this;
        }

        public UniversityRecipient build() {
            return new UniversityRecipient(this);
        }
    }
}
