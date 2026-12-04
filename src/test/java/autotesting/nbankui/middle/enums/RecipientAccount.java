package autotesting.nbankui.middle.enums;

import autotesting.nbankapi.iteration2.senior.models.account.CreateAccountResponseDto;

public enum RecipientAccount {
    ANOTHER_USER {
        @Override
        public String accountNumber(CreateAccountResponseDto recipientAccount) {
            return recipientAccount.getAccountNumber();
        }
    },
    NON_EXISTENT {
        @Override
        public String accountNumber(CreateAccountResponseDto recipientAccount) {
            return NON_EXISTENT_ACCOUNT_NUMBER;
        }
    };

    private static final String NON_EXISTENT_ACCOUNT_NUMBER = "ACC999999";

    public abstract String accountNumber(CreateAccountResponseDto recipientAccount);
}
