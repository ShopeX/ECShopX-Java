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
		assertThat(def.getValueAsMaps()).hasSize(2);
		assertThat(def.getValueAsMaps().get(0).get("column")).isEqualTo("item_name");
		assertThat(def.getValueAsMaps().get(1).get("column")).isEqualTo("notice");
	}
}
