package io.github.geekingdevil.mobile.unit;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.geekingdevil.mobile.config.Platform;
import io.github.geekingdevil.mobile.util.Locators;
import org.testng.annotations.Test;

public class LocatorsTest {

    @Test
    public void xpathLiteralHandlesEveryQuoteCombination() {
        assertThat(Locators.xpathLiteral("plain")).isEqualTo("'plain'");
        assertThat(Locators.xpathLiteral("it's")).isEqualTo("\"it's\"");
        assertThat(Locators.xpathLiteral("say \"hi\"")).isEqualTo("'say \"hi\"'");
        assertThat(Locators.xpathLiteral("it's \"both\"")).isEqualTo("concat('it', \"'\", 's \"both\"')");
    }

    @Test
    public void textLocatorsUseTheRightAttributePerPlatform() {
        assertThat(Locators.text(Platform.ANDROID, "OK").toString()).contains("@text='OK'");
        assertThat(Locators.text(Platform.IOS, "OK").toString()).contains("@name='OK'").contains("@label='OK'");
        assertThat(Locators.textContains(Platform.ANDROID, "made it").toString()).contains("contains(@text, 'made it')");
    }

    @Test
    public void testIdAvoidsThePackagePrefixTrapOnAndroid() {
        assertThat(Locators.testId(Platform.ANDROID, "Carousel").toString()).contains("@resource-id='Carousel'");
        assertThat(Locators.testId(Platform.IOS, "Carousel").toString()).isEqualTo("By.id: Carousel");
    }
}
