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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；团购订单列表成功信封，对应 {@code CommunityAdminOrderListService.getOrderList}：
 * data={list,pager:{count,page_no,page_size},filter,datapass_block}；create_time 倒序（order_by=asc 升序）。
 */
@Schema(name = "CommunityOrderListSuccessEnvelope")
public class CommunityOrderListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（list/pager/filter/datapass_block 四键）")
	public CommunityOrderListDataDoc data;

	@Schema(name = "CommunityOrderListData")
	public static class CommunityOrderListDataDoc {

		@ArraySchema(
				schema = @Schema(implementation = CommunityOrderListRowDoc.class),
				arraySchema = @Schema(description = "订单行（163 键上限；create_time 倒序/asc 升序；无匹配 []）"))
		public List<CommunityOrderListRowDoc> list;

		@Schema(description = "分页信息（3 键）")
	public CommunityOrderListPagerDoc pager;

		@Schema(
				description = "筛选回显（filter 去 page/pageSize/order_by，**恒含 order_type=normal**；"
						+ "含 company_id/order_class=community/distributor_id 及命中的过滤键——"
						+ "键名运行时由入参决定：create_time|gte/lte、delivery_time|gte/lte、order_status、cancel_status(|in)、"
						+ "receipt_type、ziti_status、delivery_status(|in)、invoice_not_empty、is_invoiced、receiver_name、"
						+ "item_name、order_id(|like)、title|like、mobile、user_id、source_id、shop_id、merchant_id、"
						+ "auto_cancel_time|gt、act_id（活动名/状态命中 id 数组含 0）、activity_name/activity_status）",
				example = "{\"company_id\":1,\"order_type\":\"normal\",\"order_class\":\"community\",\"distributor_id\":0}")
		public Object filter;

		@Schema(description = "DataPass 遮罩标记：query x-datapass-block 真值 → 1（行脱敏+按钮改写），否则 0", example = "0")
		public Integer datapass_block;
	}

	@Schema(name = "CommunityOrderListPager")
	public static class CommunityOrderListPagerDoc {

		@Schema(description = "匹配总数（全量计数）", example = "1")
		public Long count;

		@Schema(description = "页码（生效值）", example = "1")
		public Long page_no;

		@Schema(description = "每页条数（生效值）", example = "20")
		public Long page_size;
	}
}