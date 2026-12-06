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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；H5 拼团订单列表成功信封（标准 ApiResult，front WxappOrderController.getGroupOrderList）。
 * 证据链：WxappGroupOrderListService → WxappGroupOrderListPortImpl.getGroupOrderList ——
 * promotion_groups_team INNER JOIN team_member（member_id=当前用户、m.disabled=0、company、
 * group_goods_type **缺省 services**〔键存在时空串也精确匹配〕、team_status 仅 1/2/3 有效否则忽略）；
 * created DESC 分页（page 缺省 1 下限 1；pageSize 缺省 50，>100 → 100，≤0 → 10）。
 * 行=SQL 15 列 + member_list（团员 9 键行，全局 LIMIT pageSize*10 按 join_time DESC）+
 * 活动命中时 person_num/itemId/itemName/price/pics（items 展示值优先，回退活动 act_name/act_price/pics）。
 * member_info：DB JSON 解析（写入端恒 {headimgurl,nickname}；非法/空 → null）。
 * **user_id=0 → {list:[],total_count:[]}（total_count 为空数组形态）**；正常 total_count Long。
 * 只读无副作用；无业务失败分支。
 */
@Schema(name = "OrdersFrontGroupOrderListSuccessEnvelope")
public class OrdersFrontGroupOrderListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "拼团订单聚合（恒 2 键）")
	public OrdersFrontGroupOrderListDataDoc data;

	@Schema(name = "OrdersFrontGroupOrderListData")
	public static class OrdersFrontGroupOrderListDataDoc {

		@Schema(description = "团总数（Long；**user_id=0 时为 [] 空数组**）", example = "1")
		public Object total_count;

		@Schema(description = "团行数组（created DESC；空 []）")
		public List<OrdersFrontGroupOrderRowDoc> list;
	}

	@Schema(name = "OrdersFrontGroupOrderRow",
			description = "拼团订单行（SQL 15 列〔member_info 覆写为解析对象〕+ member_list + 活动命中 person_num/itemId/itemName/price/pics 5 键，共 21 键位）")
	public static class OrdersFrontGroupOrderRowDoc {

		@Schema(description = "团记录自增 ID", example = "1")
		public Long id;

		@Schema(description = "团 ID 号", example = "T202612100001")
		public String team_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "拼团活动 ID", example = "5")
		public Long act_id;

		@Schema(description = "团长会员 ID", example = "101")
		public Long head_mid;

		@Schema(description = "开团时间（Unix 秒）", example = "1765332000")
		public Long begin_time;

		@Schema(description = "成团截止（Unix 秒）", example = "1765418400")
		public Long end_time;

		@Schema(description = "已参团人数", example = "1")
		public Long join_person_num;

		@Schema(description = "团状态（1 拼团中/2 成功/3 失败）", example = "1")
		public Long team_status;

		@Schema(description = "团商品类型（services/normal）", example = "services")
		public String group_goods_type;

		@Schema(description = "是否禁用", example = "false")
		public Boolean disabled;

		@Schema(description = "创建时间（Unix 秒）", example = "1765332000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1765332000")
		public Integer updated;

		@Schema(description = "当前用户参团订单 ID（字符串，可 null）", example = "202612070001")
		public String order_id;

		@Schema(description = "当前用户团员信息（DB JSON 解析 {headimgurl,nickname}；空/非法 null）",
				example = "{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"}")
		public Map<String, Object> member_info;

		@Schema(description = "团员数组（join_time DESC，全局 pageSize*10 截断；9 键行）")
		public List<OrdersFrontGroupOrderMemberDoc> member_list;

		@Schema(description = "成团人数（**条件**：活动命中且未禁用）", example = "2")
		public Long person_num;

		@Schema(description = "商品 SPU ID（**条件**：活动 goods_id，可 null）", example = "501")
		public Long itemId;

		@Schema(description = "商品名（**条件**：items.item_name 优先，回退活动 act_name）", example = "示例商品")
		public String itemName;

		@Schema(description = "价格（分；**条件**：items.price Long 优先，回退活动 act_price）", example = "9900")
		public Long price;

		@Schema(description = "图片（**条件**：items.pics 优先，回退活动 pics；JSON 原串）", example = "[\"https://cdn.example.com/a.jpg\"]")
		public String pics;
	}

	@Schema(name = "OrdersFrontGroupOrderMember", description = "团员行（恒 9 键）")
	public static class OrdersFrontGroupOrderMemberDoc {

		@Schema(description = "团员会员 ID", example = "101")
		public Long member_id;

		@Schema(description = "参团订单 ID（字符串，可 null）", example = "202612070001")
		public String order_id;

		@Schema(description = "参团时间（Unix 秒）", example = "1765332000")
		public Long join_time;

		@Schema(description = "团员信息（DB JSON 解析 {headimgurl,nickname}；空/非法 null）",
				example = "{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"}")
		public Map<String, Object> member_info;

		@Schema(description = "团 ID 号", example = "T202612100001")
		public String team_id;

		@Schema(description = "公司 ID", example = "38")
		public Long company_id;

		@Schema(description = "拼团活动 ID", example = "5")
		public Long act_id;

		@Schema(description = "团商品类型（缺省 services）", example = "services")
		public String group_goods_type;

		@Schema(description = "是否禁用（查询恒 false）", example = "false")
		public Boolean disabled;
	}
}