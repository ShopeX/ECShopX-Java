package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.promotions.domain.WxaNoticeTemplate;
import cn.shopex.ecshopx.promotions.mapper.WxaNoticeTemplateMapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import java.util.List;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11314/11315：开售走商品详情 presale；尾款走下单 logistics_order/ziti_order。 */
@ExtendWith(MockitoExtension.class)
class WxaTemplateMsgListServicePresaleSourceTypeTest {

	@Mock private WxaNoticeTemplateMapper wxaNoticeTemplateMapper;

	@BeforeEach
	void initTableInfo() {
		MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
		TableInfoHelper.initTableInfo(assistant, WxaNoticeTemplate.class);
	}

	@Test
	void listTemplateIds_presale_recognized() {
		when(wxaNoticeTemplateMapper.selectList(any())).thenReturn(List.of());
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "presale", "yykweishop")).isEmpty();
		verify(wxaNoticeTemplateMapper).selectList(any());
	}

	@Test
	void listTemplateIds_logisticsOrder_recognized() {
		when(wxaNoticeTemplateMapper.selectList(any())).thenReturn(List.of());
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "logistics_order", "yykweishop")).isEmpty();
		verify(wxaNoticeTemplateMapper).selectList(any());
	}

	@Test
	void listTemplateIds_zitiOrder_recognized() {
		when(wxaNoticeTemplateMapper.selectList(any())).thenReturn(List.of());
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "ziti_order", "yykweishop")).isEmpty();
		verify(wxaNoticeTemplateMapper).selectList(any());
	}

	@Test
	void listTemplateIds_presaleOrder_removed() {
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "presale_order", "yykweishop")).isEmpty();
	}

	@Test
	void resolveScenes_logisticsFull_excludesTailPayNotice() {
		assertThat(WxaTemplateMsgListService.resolveScenes("logistics_order", "full"))
				.doesNotContain("presaleTailPayNotice");
		assertThat(WxaTemplateMsgListService.resolveScenes("logistics_order", null))
				.doesNotContain("presaleTailPayNotice");
	}

	@Test
	void resolveScenes_logisticsDeposit_includesTailPayNotice() {
		assertThat(WxaTemplateMsgListService.resolveScenes("logistics_order", "deposit"))
				.contains("presaleTailPayNotice");
	}
}
