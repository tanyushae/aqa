package autotesting.nbankui.middle;

import lombok.Getter;

@Getter
public enum AlertMessage {
    DEPOSIT_SUCCESS("✅ Successfully deposited $%s to account %s!"),
    DEPOSIT_ABOVE_LIMIT("❌ Please deposit less or equal to 5000$."),
    DEPOSIT_INVALID_AMOUNT("❌ Please enter a valid amount."),

    NAME_THE_SAME("⚠️ New name is the same as the current one."),
    NAME_UPDATED_SUCCESS("✅ Name updated successfully!"),
    NAME_INVALID_FORMAT("Name must contain two words with letters only"),
    NAME_EMPTY("❌ Please enter a valid name."),

    TRANSFER_SUCCESS("✅ Successfully transferred $%s to account %s!"),
    TRANSFER_INVALID_DATA("❌ Please fill all fields and confirm."),
    TRANSFER_NOT_FOUND_ACCOUNT("❌ No user found with this account number."),
    TRANSFER_ABOVE_LIMIT("❌ Error: Transfer amount cannot exceed 10000"),
    TRANSFER_INSUFFICIENT_FUNDS("❌ Error: Invalid transfer: insufficient funds or invalid accounts"),
    TRANSFER_ZERO_AMOUNT("❌ Error: Transfer amount must be at least 0.01");

    private final String message;

    AlertMessage(String message) {
        this.message = message;
    }

    public String format(Object... args) {
        return message.formatted(args);
    }
}
