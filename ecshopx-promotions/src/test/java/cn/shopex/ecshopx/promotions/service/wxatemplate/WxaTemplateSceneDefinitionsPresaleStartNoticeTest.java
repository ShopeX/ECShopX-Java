package cn.shopex.ecshopx.promotions.service.wxatemplate;

import static org.assertj.core.api.Assertions.assertThat;

import cn.shopex.ecshopx.promotions.service.wxatemplate.WxaTemplateSceneDefinitions.WxaTemplateSceneDefinition;
import org.junit.jupiter.api.Test;

class WxaTemplateSceneDefinitionsPresaleStartNoticeTest {

	@Test
	void presaleStartNotice_registersLibraryTemplate16235() {
		assertThat(WxaTemplateSceneDefinitions.findByScenesName("presaleStartNotice")).isPresent();
		WxaTemplateSceneDefinition def =
				WxaTemplateSceneDefinitions.findByScenesName("presaleStartNotice").orElseThrow();
		assertThat(def.getId()).isEqualTo("16235");
		assertThat(def.getAllowedTemplateNames()).contains("yykweishop", "appleweishop");
		assertThat(def.getValueAsMaps()).hasSize(2);
		assertThat(def.getValueAsMaps().get(0).get("column")).isEqualTo("item_name");
		assertThat(def.getValueAsMaps().get(1).get("column")).isEqualTo("notice");
	}
}
