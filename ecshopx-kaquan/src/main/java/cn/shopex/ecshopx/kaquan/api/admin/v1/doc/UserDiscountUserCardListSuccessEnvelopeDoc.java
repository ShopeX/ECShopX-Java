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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；获取用户可用优惠券成功信封（UserDiscountController.getUserCardList，非空结果）。
 * **响应为裸 {data:{total_count,list}}，无 code/msg 包装**（控制器直接 ResponseEntity.ok(Map.of("data",body))）。
 * total_count 为过滤后总数；行见 {@link UserDiscountUserCardListRowDoc}。
 * 过滤：company_id/user_id 精确、card_type∈{discount,cash}、use_platform=mall、status∈{1,4}、begin_date≤now<end_date、
 * distributor_id>0 → rel_distributor_ids LIKE ",id,"（platform 模式）或 all/LIKE，否则 rel_distributor_ids='all'；
 * code/card_id 等值、amount → least_cost≤amount；操作员购物车非空时追加 item_id 范围过滤。
 * 分页 page_size >50→50、≤0→20，page_no <1→1；排序 end_date ASC, id DESC。只读。
 */
@Schema(name = "UserDiscountUserCardListSuccessEnvelope", description = "成功（裸 data 包装，无 code/msg）")
public class UserDiscountUserCardListSuccessEnvelopeDoc {

	@Schema(description = "列表结果")
	public UserDiscountUserCardListDataDoc data;

	@Schema(name = "UserDiscountUserCardListData")
	public static class UserDiscountUserCardListDataDoc {

		@Schema(description = "过滤后总条数", example = "1")
		public Long total_count;

		@Schema(description = "用户可用优惠券行")
		public List<UserDiscountUserCardListRowDoc> list;
	}
}