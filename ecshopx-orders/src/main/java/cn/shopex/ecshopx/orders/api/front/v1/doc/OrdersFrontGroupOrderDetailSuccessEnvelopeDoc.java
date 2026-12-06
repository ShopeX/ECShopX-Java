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
 * 仅 OpenAPI 文档；H5 拼团订单详情成功信封（标准 ApiResult，front WxappOrderController.getGroupOrderDetail，@FrontNoAuth）。
 * 证据链：WxappGroupOrderDetailService → WxappGroupOrderDetailPortImpl.getGroupOrderDetail ——
 * team 按 team_id 查（**不限 company**，归属经活动 company 校验）；查无 → data=[]。
 * 正常 data 恒 3 键 {team_info（15 键，标量字符串化 + status/progress）、activity_info（assembler 24 键 +
 * itemId/itemName/price 覆写〔pics 原位覆写〕+ over_time/shop_id/status，7 标量字符串化，共 30 键）、member_list（{total_count,list}，
 * 团员 10 键行 join_time DESC LIMIT 99）}。
 * member_info：DB JSON 解析 {headimgurl,nickname}（空/非法 null）。pics：JSON 解析数组（items 优先回退活动；非法 null）。
 * shop_id：首个有单团员的 service_orders.shop_id（查无 null）。只读无副作用。
 * orders 无 promotions Maven 依赖，activity_info 基础 24 键按 PromotionGroupsActivityAdminRowAssembler.toRow 本包重建
 * （同型 PromotionsGroupsTeamActivityRow；本端点**无多语言覆盖**）。
 */
@Schema(name = "OrdersFrontGroupOrderDetailSuccessEnvelope")
public class OrdersFrontGroupOrderDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "团详情（对象）或 []（team_id 查无）",
			oneOf = {OrdersFrontGroupOrderDetailDataDoc.class})
	public Object data;

	@Schema(name = "OrdersFrontGroupOrderDetailData", description = "团详情（恒 3 键）")
	public static class OrdersFrontGroupOrderDetailDataDoc {

		@Schema(description = "团信息（恒 15 键）")
		public OrdersFrontGroupOrderDetailTeamDoc team_info;

		@Schema(description = "活动信息（恒 31 键）")
		public OrdersFrontGroupOrderDetailActivityDoc activity_info;

		@Schema(description = "团员聚合（恒 2 键）")
		public OrdersFrontGroupOrderDetailMembersDoc member_list;
	}

	@Schema(name = "OrdersFrontGroupOrderDetailTeam", description = "团信息（恒 15 键；数值标量字符串化，null 保留 null）")
	public static class OrdersFrontGroupOrderDetailTeamDoc {

		@Schema(description = "团记录 ID（字符串）", example = "1")
		public String id;

		@Schema(description = "团 ID 号", example = "T202612100001")
		public String team_id;

		@Schema(description = "公司 ID（字符串）", example = "38")
		public String company_id;

		@Schema(description = "拼团活动 ID（字符串）", example = "5")
		public String act_id;

		@Schema(description = "团长会员 ID（字符串）", example = "101")
		public String head_mid;

		@Schema(description = "开团时间（Unix 秒字符串）", example = "1765332000")
		public String begin_time;

		@Schema(description = "成团截止（Unix 秒字符串）", example = "1765418400")
		public String end_time;

		@Schema(description = "已参团人数（字符串）", example = "1")
		public String join_person_num;

		@Schema(description = "团状态（字符串：1 拼团中/2 成功/3 失败）", example = "1")
		public String team_status;

		@Schema(description = "团商品类型（services/normal）", example = "services")
		public String group_goods_type;

		@Schema(description = "是否禁用", example = "false")
		public Boolean disabled;

		@Schema(description = "创建时间（Unix 秒 Int）", example = "1765332000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒 Int）", example = "1765332000")
		public Integer updated;

		@Schema(description = "时间态（Int：1 未开始/2 进行中/3 已超时）", example = "2")
		public Integer status;

		@Schema(description = "进度（Int：1 未开始/2 进行中/3 超时/4 超时但有成功支付〔trade.time_expire>end_time〕）", example = "2")
		public Integer progress;
	}

	@Schema(name = "OrdersFrontGroupOrderDetailActivity",
			description = "活动信息（assembler 24 键〔pics 原位覆写〕+ itemId/itemName/price 3 键 + over_time/shop_id/status = 30 键；7 标量字符串化）")
	public static class OrdersFrontGroupOrderDetailActivityDoc {

		@Schema(description = "活动 ID（字符串）", example = "5")
		public String groups_activity_id;

		@Schema(description = "公司 ID（字符串）", example = "38")
		public String company_id;

		@Schema(description = "活动名", example = "双12拼团")
		public String act_name;

		@Schema(description = "商品 SPU ID（字符串）", example = "501")
		public String goods_id;

		@Schema(description = "团商品类型（缺省 services）", example = "services")
		public String group_goods_type;

		@Schema(description = "图片（**覆写为 JSON 解析数组**：items.pics 优先回退活动 pics；空/非法 null）")
		public Object pics;

		@Schema(description = "拼团价（分字符串）", example = "9900")
		public String act_price;

		@Schema(description = "成团人数（Int，null → 0）", example = "2")
		public Integer person_num;

		@Schema(description = "活动开始（Unix 秒字符串）", example = "1765332000")
		public String begin_time;

		@Schema(description = "活动结束（Unix 秒字符串）", example = "1765418400")
		public String end_time;

		@Schema(description = "限购数（字符串）", example = "5")
		public String limit_buy_num;

		@Schema(description = "成团时限（Int）", example = "24")
		public Integer limit_time;

		@Schema(description = "活动库存（字符串）", example = "100")
		public String store;

		@Schema(description = "是否包邮（缺省 true）", example = "true")
		public Boolean free_post;

		@Schema(description = "是否允许凑团（缺省 true）", example = "true")
		public Boolean rig_up;

		@Schema(description = "是否机器人凑团（缺省 true）", example = "true")
		public Boolean robot;

		@Schema(description = "分享文案（缺省空串）", example = "")
		public String share_desc;

		@Schema(description = "是否禁用（查询恒 false）", example = "false")
		public Boolean disabled;

		@Schema(description = "创建时间（Unix 秒 Int）", example = "1764892800")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒 Int）", example = "1764892800")
		public Integer updated;

		@Schema(description = "剩余秒数（Int；未开始=begin-now，否则 max(0,end-now)）", example = "3600")
		public Integer remaining_time;

		@Schema(description = "剩余秒数（同 remaining_time）", example = "3600")
		public Integer last_seconds;

		@Schema(description = "展示状态（nostart 未开始/noend 进行中或已结束）", example = "noend")
		public String show_status;

		@Schema(description = "活动商品行数组（rel_goods 每行 6 键 item_id/act_price/store/item_spec_desc/item_title/item_pic；无关联 → 1 条合成旧版行〔文本恒 \"\"〕；恒非空）",
				example = "[{\"item_id\":1001,\"act_price\":9900,\"store\":100,\"item_spec_desc\":\"\",\"item_title\":\"\",\"item_pic\":\"\"}]")
		public List<Map<String, Object>> items;

		@Schema(description = "商品 SPU ID（字符串覆写）", example = "501")
		public String itemId;

		@Schema(description = "商品名（items.item_name 优先，回退 act_name）", example = "示例商品")
		public String itemName;

		@Schema(description = "价格（分 Long；items.price 优先，回退 act_price Long）", example = "9900")
		public Long price;

		@Schema(description = "成团剩余秒数（Int；end_time>now 差值，否则 0）", example = "3600")
		public Integer over_time;

		@Schema(description = "店铺 ID（首个有单团员 service_orders.shop_id；查无 null）", example = "9")
		public Long shop_id;

		@Schema(description = "活动时间态（Int：1 未开始/2 进行中/3 已结束）", example = "2")
		public Integer status;
	}

	@Schema(name = "OrdersFrontGroupOrderDetailMembers", description = "团员聚合（恒 2 键）")
	public static class OrdersFrontGroupOrderDetailMembersDoc {

		@Schema(description = "团员总数（Long，disabled=0 计数，不受 99 截断）", example = "1")
		public Long total_count;

		@Schema(description = "团员行数组（join_time DESC，**LIMIT 99**；10 键行）")
		public List<OrdersFrontGroupOrderDetailMemberDoc> list;
	}

	@Schema(name = "OrdersFrontGroupOrderDetailMember", description = "团员行（恒 10 键；标量字符串化）")
	public static class OrdersFrontGroupOrderDetailMemberDoc {

		@Schema(description = "团员记录 ID（字符串）", example = "1")
		public String id;

		@Schema(description = "团 ID 号", example = "T202612100001")
		public String team_id;

		@Schema(description = "公司 ID（字符串）", example = "38")
		public String company_id;

		@Schema(description = "拼团活动 ID（字符串）", example = "5")
		public String act_id;

		@Schema(description = "团员会员 ID（字符串）", example = "101")
		public String member_id;

		@Schema(description = "参团时间（Unix 秒字符串）", example = "1765332000")
		public String join_time;

		@Schema(description = "参团订单 ID（字符串原值，可 null）", example = "202612070001")
		public String order_id;

		@Schema(description = "团商品类型（缺省 services）", example = "services")
		public String group_goods_type;

		@Schema(description = "团员信息（DB JSON 解析 {headimgurl,nickname}；空/非法 null）",
				example = "{\"headimgurl\":\"https://cdn.example.com/h.jpg\",\"nickname\":\"wx_nick\"}")
		public Map<String, Object> member_info;

		@Schema(description = "是否禁用（查询恒 false）", example = "false")
		public Boolean disabled;
	}
}