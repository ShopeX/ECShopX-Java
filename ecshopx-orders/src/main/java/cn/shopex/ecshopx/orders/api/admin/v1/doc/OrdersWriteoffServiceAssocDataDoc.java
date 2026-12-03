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
 * 仅 OpenAPI 文档；自提核销 service 族返回 data（**assoc 行 36 键**，
 * ServiceOrderZitiWriteoffService.orderZitiWriteoffForAdmin:218 → associationRowToMap:263-302）。
 * service/service_groups/groups/service_seckill 核销后重查 order_associations 回显；
 * coupon_discount_desc/member_discount_desc **恒 []**（不透出存储值）；order_status/delivery_status=DONE、
 * cancel_status=NO_APPLY_CANCEL、delivery_time/end_time=核销秒；left_aftersales_num=Σ子单 num。
 * **与 normal 族返回（toServiceOrderData 126 键订单视图）异构**。类型证据 OrderAssociations 域。
 */
@Schema(name = "OrdersWriteoffServiceAssocData", description = "service 族核销返回（assoc 行 36 键）")
public class OrdersWriteoffServiceAssocDataDoc {

	@Schema(description = "订单号（Long）", example = "202311010002")
	public Long order_id;

	@Schema(description = "公众号 appid（可 null）", example = "")
	public String authorizer_appid;

	@Schema(description = "小程序 appid（可 null）", example = "wx1234567890")
	public String wxa_appid;

	@Schema(description = "订单标题（可 null）", example = "示例服务")
	public String title;

	@Schema(description = "订单总额（分；Long）", example = "9900")
	public Long total_fee;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "门店 ID", example = "0")
	public Long shop_id;

	@Schema(description = "门店名（可 null）", example = "")
	public String store_name;

	@Schema(description = "用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "推广员用户 ID（可 null）", example = "null")
	public Long promoter_user_id;

	@Schema(description = "推广门店 ID（可 null）", example = "null")
	public Long promoter_shop_id;

	@Schema(description = "导购 ID（缺省 0）", example = "0")
	public Long salesman_id;

	@Schema(description = "来源 ID（可 null）", example = "null")
	public Long source_id;

	@Schema(description = "监控 ID（可 null）", example = "null")
	public Long monitor_id;

	@Schema(description = "手机号（存储原样；无 DataPass 遮罩）", example = "13800138000")
	public String mobile;

	@Schema(description = "订单分类（缺省 normal）", example = "groups")
	public String order_class;

	@Schema(description = "订单类型", example = "service")
	public String order_type;

	@Schema(description = "订单状态（核销后 DONE）", example = "DONE")
	public String order_status;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒；核销时间）", example = "1700003600")
	public Integer update_time;

	@Schema(description = "是否分销（缺省 false）", example = "false")
	public Boolean is_distribution;

	@Schema(description = "佣金合计（分；缺省 0）", example = "0")
	public Integer total_rebate;

	@Schema(description = "物流公司（可 null）", example = "null")
	public String delivery_corp;

	@Schema(description = "物流单号（可 null）", example = "null")
	public String delivery_code;

	@Schema(description = "会员优惠（分；缺省 0）", example = "0")
	public Integer member_discount;

	@Schema(description = "优惠券优惠（分；缺省 0）", example = "0")
	public Integer coupon_discount;

	@Schema(description = "优惠券优惠描述（**恒 []**，不透出存储值）", example = "[]")
	public List<Object> coupon_discount_desc;

	@Schema(description = "会员优惠描述（**恒 []**）", example = "[]")
	public List<Object> member_discount_desc;

	@Schema(description = "发货状态（核销后 DONE）", example = "DONE")
	public String delivery_status;

	@Schema(description = "发货/核销时间（Unix 秒）", example = "1700003600")
	public Integer delivery_time;

	@Schema(description = "取消状态（核销后 NO_APPLY_CANCEL）", example = "NO_APPLY_CANCEL")
	public String cancel_status;

	@Schema(description = "结束时间（Unix 秒；Long；核销时间）", example = "1700003600")
	public Long end_time;

	@Schema(description = "币种（缺省 CNY）", example = "CNY")
	public String fee_type;

	@Schema(description = "汇率（缺省 1.0）", example = "1.0")
	public Float fee_rate;

	@Schema(description = "币种符号（缺省 ￥）", example = "￥")
	public String fee_symbol;

	@Schema(description = "剩余可售后数量（=Σ子单 num）", example = "1")
	public Integer left_aftersales_num;

}
