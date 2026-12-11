/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.community.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cn.shopex.ecshopx.common.order.normal.NormalOrderCreateParams;
import cn.shopex.ecshopx.community.domain.CommunityActivity;
import cn.shopex.ecshopx.community.domain.CommunityActivityItem;
import cn.shopex.ecshopx.community.mapper.CommunityActivityItemMapper;
import cn.shopex.ecshopx.community.mapper.CommunityActivityMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("ECX-11708 community checkout format merges activity item snapshot")
class OrderCreateCommunityCheckoutFormatPortImplTest {

	@Mock
	private CommunityActivityMapper communityActivityMapper;

	@Mock
	private CommunityActivityItemMapper communityActivityItemMapper;

	private OrderCreateCommunityCheckoutFormatPortImpl service;

	@BeforeEach
	void setUp() {
		service =
				new OrderCreateCommunityCheckoutFormatPortImpl(
						communityActivityMapper, communityActivityItemMapper, new ObjectMapper());
	}

	@Test
	void applyCommunityCheckoutFormat_fillsItemNamePicPriceAndTotals() {
		long companyId = 38L;
		long activityId = 86L;
		CommunityActivity activity = new CommunityActivity();
		activity.setActivityId(activityId);
		activity.setCompanyId(companyId);
		when(communityActivityMapper.selectById(activityId)).thenReturn(activity);

		CommunityActivityItem snap = new CommunityActivityItem();
		snap.setActivityId(activityId);
		snap.setItemId(10701L);
		snap.setGoodsId(10701L);
		snap.setItemName("测试团购商品");
		snap.setItemSpecDesc("规格A");
		snap.setPrice(1990);
		snap.setStore(99);
		snap.setItemPics("[\"https://img.example.com/a.jpg\"]");
		when(communityActivityItemMapper.selectList(any())).thenReturn(List.of(snap));

		NormalOrderCreateParams p = new NormalOrderCreateParams();
		p.getParams().put("order_type", "normal_community");
		p.getParams().put("company_id", companyId);
		p.getParams().put("community_activity_id", activityId);
		Map<String, Object> line = new LinkedHashMap<>();
		line.put("item_id", 10701L);
		line.put("num", 2);
		p.getOrderData().put("items", List.of(line));

		service.applyCommunityCheckoutFormat(p, false);

		@SuppressWarnings("unchecked")
		Map<String, Object> outLine =
				(Map<String, Object>) ((List<?>) p.getOrderData().get("items")).get(0);
		assertThat(outLine.get("item_name")).isEqualTo("测试团购商品");
		assertThat(outLine.get("pic")).isEqualTo("https://img.example.com/a.jpg");
		assertThat(outLine.get("price")).isEqualTo(1990);
		assertThat(outLine.get("total_fee")).isEqualTo(3980);
		assertThat(p.getOrderData().get("total_fee")).isEqualTo(3980L);
		assertThat(p.getOrderData().get("totalItemNum")).isEqualTo(2);
		assertThat(p.getOrderData().get("title")).isEqualTo("测试团购商品");
	}
}