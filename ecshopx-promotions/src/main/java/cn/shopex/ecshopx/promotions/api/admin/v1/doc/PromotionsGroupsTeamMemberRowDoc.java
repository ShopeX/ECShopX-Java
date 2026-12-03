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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；拼团成员行（PromotionGroupsTeamInfoService.mergeJoinRow：SQL m_* 10 列 + o_* 35 列去前缀合并，
 * **同名键 order_id/company_id 被订单值覆盖**（团员字符串 order_id → 订单 Long），去重后恒 43 键）。
 * 类型证据 PromotionGroupsTeamMember / OrderAssociations 域（LEFT JOIN orders_associations，无匹配订单时 o_* 全 null）。
 * member_info：DB JSON 解析（写入端恒 {headimgurl,nickname}）；nickname 不可用（空白/"-"/"微信用户"）→
 * 会员 username 解密 → mobile 解密 → ""（按订单 user_id lookup；不掩码）。
 */
@Schema(name = "PromotionsGroupsTeamMemberRow")
public class PromotionsGroupsTeamMemberRowDoc {

	@Schema(description = "团员记录自增 ID", example = "1")
	public Long id;

	@Schema(description = "团 ID 号", example = "T202612100001")
	public String team_id;

	@Schema(description = "拼团活动 ID", example = "1")
	public Long act_id;

	@Schema(description = "会员 ID（**0=拼团机器人**；可 null）", example = "2")
	public Long member_id;

	@Schema(description = "参团时间（Unix 秒；排序键 DESC）", example = "1765296000")
	public Long join_time;

	@Schema(description = "团购商品类型（缺省 services）", example = "normal")
	public String group_goods_type;

	@Schema(description = "团员资料对象（DB JSON {headimgurl,nickname} 解析；null/空白/非法 JSON → {}；nickname 空白/\"-\"/\"微信用户\" → 回退会员 username 解密 → mobile 解密 → \"\"）")
	public Object member_info;

	@Schema(description = "是否禁用（可 null）", example = "false")
	public Boolean disabled;

	@Schema(description = "订单 ID（**覆盖团员 order_id 字符串**；LEFT JOIN 无单 → null）", example = "1001")
	public Long order_id;

	@Schema(description = "公众号 appid（可 null）", example = "wx1234567890")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（可 null）", example = "wxabcdef1234")
	public String wxa_appid;

	@Schema(description = "订单标题（可 null）", example = "口罩拼团订单")
	public String title;

	@Schema(description = "订单金额（分；可 null）", example = "9900")
	public Long total_fee;

	@Schema(description = "公司 ID（**覆盖团员 company_id**；无单 → null）", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（可 null）", example = "5")
	public Long shop_id;

	@Schema(description = "店铺名称（可 null）", example = "旗舰店")
	public String store_name;

	@Schema(description = "下单用户 ID（可 null；昵称回退 lookup 键）", example = "2")
	public Long user_id;

	@Schema(description = "推广员 user_id（可 null）", example = "0")
	public Long promoter_user_id;

	@Schema(description = "推广员店铺 id（实际为推广员 user_id；可 null）", example = "0")
	public Long promoter_shop_id;

	@Schema(description = "订单来源 id（可 null）", example = "0")
	public Long source_id;

	@Schema(description = "订单监控页面 id（可 null）", example = "0")
	public Long monitor_id;

	@Schema(description = "订单手机号（**原样 DB 值，不解密不掩码**；可 null）", example = "13800138000")
	public String mobile;

	@Schema(description = "订单种类（normal/groups/community/bargain/seckill/shopguide；无单 → null）", example = "groups")
	public String order_class;

	@Schema(description = "订单类型（service/bargain/distribution/normal；可 null）", example = "normal")
	public String order_type;

	@Schema(description = "订单状态（DONE/PAYED/NOTPAY/CANCEL/WAIT_BUYER_CONFIRM；无单 → null）", example = "PAYED")
	public String order_status;

	@Schema(description = "是否分销订单（无单 → null）", example = "false")
	public Boolean is_distribution;

	@Schema(description = "订单总分销金额（分；无单 → null）", example = "0")
	public Integer total_rebate;

	@Schema(description = "快递公司（可 null）", example = "顺丰")
	public String delivery_corp;

	@Schema(description = "快递单号（可 null）", example = "SF1234567890")
	public String delivery_code;

	@Schema(description = "发货时间（Unix 秒；可 null）", example = "1765382400")
	public Integer delivery_time;

	@Schema(description = "会员折扣金额（分；无单 → null）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券抵扣金额（分；无单 → null）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠券使用详情（可 null）", example = "")
	public String coupon_discount_desc;

	@Schema(description = "会员折扣使用详情（可 null）", example = "")
	public String member_discount_desc;

	@Schema(description = "发货状态（DONE/PENDING/PARTAIL_DELIVERY；无单 → null）", example = "PENDING")
	public String delivery_status;

	@Schema(description = "取消状态（NO_APPLY_CANCEL/WAIT_PROCESS/REFUND_PROCESS/SUCCESS/FAILS；无单 → null）", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "订单创建时间（Unix 秒；无单 → null）", example = "1765296000")
	public Integer create_time;

	@Schema(description = "订单完成时间（Unix 秒；可 null）", example = "1765382400")
	public Long end_time;

	@Schema(description = "订单更新时间（Unix 秒；可 null）", example = "1765296000")
	public Integer update_time;

	@Schema(description = "货币类型（缺省 CNY；无单 → null）", example = "CNY")
	public String fee_type;

	@Schema(description = "货币汇率（缺省 1；无单 → null）", example = "1.0")
	public Float fee_rate;

	@Schema(description = "货币符号（缺省 ￥；无单 → null）", example = "￥")
	public String fee_symbol;

	@Schema(description = "导购员 ID（缺省 0；可 null）", example = "0")
	public Long salesman_id;
}
