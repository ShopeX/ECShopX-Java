package cn.shopex.ecshopx.promotions.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.promotions.mapper.WxaNoticeTemplateMapper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** ECX-11314/11315：开售走商品详情 presale；尾款走订单侧 presale_order。 */
@ExtendWith(MockitoExtension.class)
class WxaTemplateMsgListServicePresaleSourceTypeTest {

	@Mock private WxaNoticeTemplateMapper wxaNoticeTemplateMapper;

	@Test
	void listTemplateIds_presale_recognized() {
		when(wxaNoticeTemplateMapper.selectList(any())).thenReturn(List.of());
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "presale", "yykweishop")).isEmpty();
		verify(wxaNoticeTemplateMapper).selectList(any());
	}

	@Test
	void listTemplateIds_presaleOrder_recognized() {
		when(wxaNoticeTemplateMapper.selectList(any())).thenReturn(List.of());
		WxaTemplateMsgListService service = new WxaTemplateMsgListService(wxaNoticeTemplateMapper);
		assertThat(service.listTemplateIds(1L, "presale_order", "yykweishop")).isEmpty();
		verify(wxaNoticeTemplateMapper).selectList(any());
	}
}
