package cn.shopex.ecshopx.goods.service.cart.wxapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.goods.service.operatorcart.OperatorCartMemberPriceApplicator;
import cn.shopex.ecshopx.goods.service.operatorcart.OperatorCartMemberPriceApplicator.ResolvedMemberTier;
import cn.shopex.ecshopx.kaquan.service.vipgrade.VipGradeUserVipGradeGetService;
import cn.shopex.ecshopx.promotions.repository.MemberPriceExportQueryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** 预售行跳过会员价 enrichment。 */
@ExtendWith(MockitoExtension.class)
class WxappH5CartMemberPriceEnrichmentServicePresaleSkipTest {

	@Mock private OperatorCartMemberPriceApplicator operatorCartMemberPriceApplicator;
	@Mock private MemberPriceExportQueryRepository memberPriceExportQueryRepository;
	@Mock private VipGradeUserVipGradeGetService vipGradeUserVipGradeGetService;

	private WxappH5CartMemberPriceEnrichmentService service;

	@BeforeEach
	void setUp() {
		service = new WxappH5CartMemberPriceEnrichmentService(
				operatorCartMemberPriceApplicator,
				memberPriceExportQueryRepository,
				vipGradeUserVipGradeGetService,
				new ObjectMapper());
	}

	@Test
	void applySkipsPresaleLines() {
		when(operatorCartMemberPriceApplicator.resolveMemberTier(1L, 9L))
				.thenReturn(new ResolvedMemberTier("金卡", 90, 2L, "normal"));
		when(memberPriceExportQueryRepository.mapMpriceJsonByItemId(eq(1L), anyList()))
				.thenReturn(Map.of());

		Map<String, Object> presale = new LinkedHashMap<>();
		presale.put("item_id", 1001L);
		presale.put("price", 10000);
		presale.put("num", 1);
		presale.put("is_presale", Boolean.TRUE);

		Map<String, Object> normal = new LinkedHashMap<>();
		normal.put("item_id", 1002L);
		normal.put("price", 10000);
		normal.put("num", 1);

		List<Map<String, Object>> lines = new ArrayList<>(List.of(presale, normal));
		service.apply(1L, 9L, lines);

		assertThat(presale).doesNotContainKeys("member_price", "member_discount");
		assertThat(normal).containsKey("member_price").containsKey("member_discount");
	}
}
