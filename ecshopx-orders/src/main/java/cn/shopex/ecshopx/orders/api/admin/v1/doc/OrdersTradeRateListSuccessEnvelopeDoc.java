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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；评价列表成功信封（**标准 ApiResult**，TradeRateController.getTradeRateList:76）。
 * data 恒 2 键 total_count（Long）/list（TradeRateAdminListService.getTradeRateList:83-86）。
 * 过滤（buildQuery:89-130 + tradeRateAdminListWhere）：company_id + order_id 精确（trim）+ item_id（parseLong，非法忽略）
 * + order_type 精确 + rate_status（**键存在且非空白才生效，字符串原样 eq is_reply**，如 "true"/"false"/"1"/"0"）
 * + time_start_begin/end（parseInt → created ≥/≤；**begin 非法/缺失则整组忽略**）。
 * 产品模式 platform（companys.menu_type 映射，缺省 platform）且 JWT distributor_id 可解析 → JOIN orders_normal_orders
 * 限定 distributor_id 并追加行键 distributor_id；否则 Simple 查询（无该键）。
 * page 缺省 1（<1 归 1）；pageSize 缺省 20（**parseInt 原样，无 <1 归一、无上限**；0/负数 → SQL LIMIT 0/报错）。
 * 排序 created DESC。行 19 基础键 + 条件 distributor_id + username（查无「匿名」）+ item_name
 * （**按请求 order_type=pointsmall 选积分商品表，否则 items 表**；item_id null/≤0/查无 → 空串）→ 21/22 键。
 * rate_pic 为存储字符串原样（**不拆分数组**，与详情不同）；is_reply/disabled/anonymous 布尔化。
 * 副作用：无（只读 + 会员/商品名 lookup）；GET 不触发 @ShopLog。@Activated(routeAlias="traderate.list.get")。
 */
@Schema(name = "OrdersTradeRateListSuccessEnvelope")
public class OrdersTradeRateListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "列表数据（恒 2 键）")
	public OrdersTradeRateListDataDoc data;

	@Schema(name = "OrdersTradeRateListData")
	public static class OrdersTradeRateListDataDoc {

		@Schema(description = "总条数（Long）", example = "1")
		public Long total_count;

		@Schema(description = "评价行数组（19 基础键 + 条件 distributor_id + username/item_name；无数据 []）")
		public List<OrdersTradeRateListRowDoc> list;
	}

	/** 评价列表行。证据：enrichRow:168-195 + TradeRateListRow DTO。 */
	@Schema(name = "OrdersTradeRateListRow", description = "评价列表行（21 键；platform+JWT distributor_id JOIN 时 22 键）")
	public static class OrdersTradeRateListRowDoc {

		@Schema(description = "评价 ID", example = "1")
		public Long rate_id;

		@Schema(description = "公司 ID", example = "1")
		public Long company_id;

		@Schema(description = "商品 ID（可 null）", example = "1")
		public Long item_id;

		@Schema(description = "产品 ID（可 null）", example = "1")
		public Long goods_id;

		@Schema(description = "订单号（字符串）", example = "202311010001")
		public String order_id;

		@Schema(description = "用户 ID（可 null）", example = "1")
		public Long user_id;

		@Schema(description = "评价图片（**存储字符串原样，逗号分隔，不拆分数组**；可 null）", example = "https://example.com/r.jpg")
		public String rate_pic;

		@Schema(description = "评价图片数（可 null）", example = "1")
		public Integer rate_pic_num;

		@Schema(description = "评价内容（可 null）", example = "很好")
		public String content;

		@Schema(description = "评价内容长度（可 null）", example = "2")
		public Integer content_len;

		@Schema(description = "是否已回复（布尔化，null → false）", example = "false")
		public Boolean is_reply;

		@Schema(description = "是否屏蔽（布尔化，null → false）", example = "false")
		public Boolean disabled;

		@Schema(description = "是否匿名（布尔化，null → false）", example = "false")
		public Boolean anonymous;

		@Schema(description = "星级（可 null）", example = "5")
		public Integer star;

		@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
		public Integer updated;

		@Schema(description = "unionid（可 null）", example = "")
		public String unionid;

		@Schema(description = "规格描述（可 null）", example = "红色 L")
		public String item_spec_desc;

		@Schema(description = "订单类型（缺省 normal；pointsmall 积分商品）", example = "normal")
		public String order_type;

		@Schema(description = "【条件键：platform 模式且 JWT distributor_id 可解析（JOIN 查询）】店铺 ID", example = "1")
		public Long distributor_id;

		@Schema(description = "审核状态：PENDING待审核/PUBLISHED已发布/REJECTED已驳回/OFFLINE已下架", example = "PUBLISHED")
		public String review_status;

		@Schema(description = "驳回理由（无 → 空串）", example = "")
		public String reject_reason;

		@Schema(description = "已重新提交次数（最多 3）", example = "0")
		public Integer resubmit_count;

		@Schema(description = "重提是否已终态（已驳回且次数用尽）", example = "false")
		public Boolean resubmit_exhausted;

		@Schema(description = "是否置顶（仅已发布带图评价）", example = "false")
		public Boolean is_top;

		@Schema(description = "置顶时间（Unix 秒，可 null）", example = "1700000000")
		public Integer top_time;

		@Schema(description = "会员用户名（user_id null/≤0/查无/空 → \"匿名\"）", example = "示例会员")
		public String username;

		@Schema(description = "商品名（请求 order_type=pointsmall → pointsmall_items，否则 items；item_id null/≤0/查无 → 空串）",
				example = "示例商品")
		public String item_name;
	}
}