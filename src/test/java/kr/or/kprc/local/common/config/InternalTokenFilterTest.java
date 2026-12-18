package kr.or.kprc.local.common.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class InternalTokenFilterTest {

    @Test
    void blankConfiguredTokenRejectsEverything() {
        assertThat(InternalTokenFilter.matches("", "anything")).isFalse();
        assertThat(InternalTokenFilter.matches("  ", "anything")).isFalse();
        assertThat(InternalTokenFilter.matches("secret", null)).isFalse();
    }

    @Test
    void onlyExactTokenPasses() {
        assertThat(InternalTokenFilter.matches("secret", "secret")).isTrue();
        assertThat(InternalTokenFilter.matches("secret", "Secret")).isFalse();
        assertThat(InternalTokenFilter.matches("secret", "secre")).isFalse();
    }
}
