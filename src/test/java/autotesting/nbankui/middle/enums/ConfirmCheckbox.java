package autotesting.nbankui.middle.enums;

import autotesting.nbankui.middle.pages.TransferPage;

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
