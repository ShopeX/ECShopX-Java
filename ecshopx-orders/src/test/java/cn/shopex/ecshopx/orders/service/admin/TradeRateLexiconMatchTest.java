package cn.shopex.ecshopx.orders.service.admin;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("评价词库归一子串匹配（ECX-11828）")
class TradeRateLexiconMatchTest {

	@Test
	void normalize_stripsWhitespaceLowercasesAndFoldsFullwidth() {
		assertThat(TradeRateLexiconMatch.normalize("  Light １２ ")).isEqualTo("light12");
		assertThat(TradeRateLexiconMatch.normalize("轻 便")).isEqualTo("轻便");
	}

	@Test
	void contains_matchesSubstringAfterNormalize() {
		assertThat(TradeRateLexiconMatch.contains("这耳机很轻便好戴", "轻便")).isTrue();
		assertThat(TradeRateLexiconMatch.contains("Very LIGHT wear", "light")).isTrue();
		assertThat(TradeRateLexiconMatch.contains("全角ＡＢＣ测试", "abc")).isTrue();
		assertThat(TradeRateLexiconMatch.contains("没有命中", "轻便")).isFalse();
	}

	@Test
	void contains_blankKeywordNeverHits() {
		assertThat(TradeRateLexiconMatch.contains("轻便", "  ")).isFalse();
		assertThat(TradeRateLexiconMatch.contains(null, "轻便")).isFalse();
	}
}
