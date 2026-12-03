package cn.shopex.ecshopx.promotions.service.wxatemplate;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.promotions.service.wxatemplate.WxaTemplateSceneDefinitions.WxaTemplateSceneDefinition;
import org.junit.jupiter.api.Test;

/** ECX-11315：预售尾款支付通知场景（模板库 16435）。 */
class WxaTemplateSceneDefinitionsPresaleTailPayNoticeTest {

	@Test
	void presaleTailPayNotice_registersLibraryTemplate16435() {
		assertThat(WxaTemplateSceneDefinitions.findByScenesName("presaleTailPayNotice")).isPresent();
		WxaTemplateSceneDefinition def =
				WxaTemplateSceneDefinitions.findByScenesName("presaleTailPayNotice").orElseThrow();
		assertThat(def.getId()).isEqualTo("16435");
		assertThat(def.getAllowedTemplateNames()).contains("yykweishop", "appleweishop");
		assertThat(def.getValueAsMaps()).hasSize(5);
		assertThat(def.getValueAsMaps().get(0).get("keyword")).isEqualTo("character_string1");
		assertThat(def.getValueAsMaps().get(1).get("keyword")).isEqualTo("thing2");
		assertThat(def.getValueAsMaps().get(2).get("keyword")).isEqualTo("time3");
		assertThat(def.getValueAsMaps().get(3).get("keyword")).isEqualTo("time4");
		assertThat(def.getValueAsMaps().get(4).get("keyword")).isEqualTo("thing5");
	}
}
