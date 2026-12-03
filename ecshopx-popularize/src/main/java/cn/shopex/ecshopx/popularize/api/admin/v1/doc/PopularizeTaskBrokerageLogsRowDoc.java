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
 * 仅 OpenAPI 文档；任务佣金记录行（PopularizeTaskBrokerageLogsListReadService.entityToListRow:174-190 + 手机号合并，**恒 16 键**）。
 * 类型证据 TaskBrokerage 域。created DESC，DB 分页（selectPage count=false）。
 */
@Schema(name = "PopularizeTaskBrokerageLogsRow", description = "任务佣金记录行（恒 16 键）")
public class PopularizeTaskBrokerageLogsRowDoc {

	@Schema(description = "任务佣金记录 ID", example = "1")
	public Long id;

	@Schema(description = "商品 ID", example = "101")
	public Long item_id;

	@Schema(description = "推广员会员用户 ID", example = "2")
	public Long user_id;

	@Schema(description = "订单号（可 null）", example = "O20231115001")
	public String order_id;

	@Schema(description = "下单会员用户 ID", example = "3")
	public Long buy_user_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "商品名称（可 null）", example = "示例商品")
	public String item_name;

	@Schema(description = "商品规格描述（可 null）", example = "")
	public String item_spec_desc;

	@Schema(description = "价格（分，DB integer 原值）", example = "1234")
	public Integer price;

	@Schema(description = "销售数量", example = "1")
	public Integer num;

	@Schema(description = "状态（wait 待统计 / finish 已完成 / close 关闭；DB 原值）", example = "finish")
	public String status;

	@Schema(description = "计划结算日期（yyyy-MM-dd）", example = "2023-11-30")
	public String plan_date;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

	@Schema(description = "推广员手机号（会员解密，查无空串；DataPass 属性真值且非空白 → maskMobile）", example = "13800138000")
	public String promoter_mobile;

	@Schema(description = "下单会员手机号（会员解密，查无空串；DataPass 属性真值且非空白 → maskMobile）", example = "13900139000")
	public String buy_mobile;

}
