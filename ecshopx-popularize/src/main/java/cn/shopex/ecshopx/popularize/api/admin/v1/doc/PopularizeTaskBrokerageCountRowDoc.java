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


package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；任务佣金统计行（PopularizeTaskBrokerageCountListQueryService.getTaskBrokerageCountList:175-265）。
 * countEntityToRow 17 键 + 聚合重算覆盖（total_fee/finish_num/wait_num/close_num/rebate_money）
 * + orders/rebate_conf(对象)/status/promoter_mobile + 条件 limit_desc = **20 键基础，上限 21**。
 * created DESC，DB 分页（selectPage count=false）。DataPass 属性真值 → promoter_mobile maskMobile。
 */
@Schema(name = "PopularizeTaskBrokerageCountRow")
public class PopularizeTaskBrokerageCountRowDoc {

	@Schema(description = "任务佣金统计 ID", example = "1")
	public Long id;

	@Schema(description = "返佣模式（total_money 按金额 / total_num 按件数）", example = "total_money")
	public String rebate_type;

	@Schema(description = "商品 ID", example = "101")
	public Long item_id;

	@Schema(description = "商品编号", example = "BN101")
	public String item_bn;

	@Schema(description = "推广员会员用户 ID", example = "2")
	public Long user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "已完成销售额合计（**分**，按 orders 聚合重算覆盖 DB 值）", example = "1234")
	public Long total_fee;

	@Schema(description = "商品名称（可 null）", example = "示例商品")
	public String item_name;

	@Schema(description = "商品规格描述（可 null）", example = "")
	public String item_spec_desc;

	@Schema(description = "分销配置（**DB JSON 解析为对象**；键 rebate_task_type=money/其他、rebate_task 数组[{filter,money|total_fee,ratio}]；解析失败 → {}）", example = "{}")
	public Object rebate_conf;

	@Schema(description = "已完成订单数（按 orders 聚合重算）", example = "1")
	public Integer finish_num;

	@Schema(description = "待统计订单数（聚合重算）", example = "0")
	public Integer wait_num;

	@Schema(description = "关闭订单数（含取消/售后，聚合重算）", example = "0")
	public Integer close_num;

	@Schema(description = "计划结算日期（yyyy-MM-dd）", example = "2023-11-30")
	public String plan_date;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "预估返佣金额（**分**，按 rebate_conf 与达标额重算覆盖 DB 值）", example = "100")
	public Long rebate_money;

	@Schema(description = "关联订单明细数组（元素 7 键，见 PopularizeTaskBrokerageCountOrder；无订单 []）", example = "[]")
	public java.util.List<PopularizeTaskBrokerageCountOrderDoc> orders;

	@Schema(description = "达标状态（0 未达标 / 1 已达标；按 rebate_type 与首档 filter 阈值判定）", example = "1")
	public Integer status;

	@Schema(description = "推广员手机号（会员解密手机号，查无空串；DataPass 属性真值且非空白 → maskMobile）", example = "13800138000")
	public String promoter_mobile;

	@Schema(description = "【条件键：未达标且有阈值】还差 N 元/件达标（total_money→元，total_num→件）", example = "还差 5 元达标")
	public String limit_desc;

}
