package autotesting.nbankui.senior.enums;

import autotesting.nbankui.senior.pages.TransferPage;

public enum ConfirmCheckbox {
    CHECKED {
        @Override
        public TransferPage apply(TransferPage page) {
            return page.clickConfirmCheckbox();
        }
    },
    UNCHECKED {
        @Override
        public TransferPage apply(TransferPage page) {
            return page.checkConfirmCheckboxIsNotChecked();
        }
    };

    public abstract TransferPage apply(TransferPage page);
}
