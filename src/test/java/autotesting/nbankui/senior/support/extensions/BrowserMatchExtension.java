package autotesting.nbankui.senior.support.extensions;

import autotesting.configs.Config;
import autotesting.nbankui.senior.support.annotations.Browsers;
import org.junit.jupiter.api.extension.ConditionEvaluationResult;
import org.junit.jupiter.api.extension.ExecutionCondition;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.util.Arrays;

public class BrowserMatchExtension implements ExecutionCondition {
    @Override
    public ConditionEvaluationResult evaluateExecutionCondition(ExtensionContext extensionContext) {
        Browsers annotation = extensionContext.getElement()
                .map(el -> el.getAnnotation(Browsers.class))
                .orElse(null);
        if (annotation == null) {
            return ConditionEvaluationResult.enabled("No browser restrictions");
        }
        String currentBrowser = Config.getProperty("ui.browser");
        boolean matches = Arrays.stream(annotation.value())
                .anyMatch(browser -> browser.equals(currentBrowser));
        if (matches) {
            return ConditionEvaluationResult.enabled("The current browser meets the condition: " + currentBrowser);
        } else {
            return ConditionEvaluationResult.disabled("Test skipped, as the current browser: " + currentBrowser
                    + " is not in the list of browsers permitted for the test: " + Arrays.toString(annotation.value()));
        }
    }
}
