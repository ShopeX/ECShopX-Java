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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；佣金记录行（**恒 19 键**，PopularizeBrokerageListReadService.toDefaultListRow:148-194）。
 * commission_type=point → rebate 恒 0；rebate_point 归一 int（null/非数字 → 0）；
 * plan_close_date=plan_close_time 格式化（null → null）；detail_map=detail JSON 解码（失败/空白 {}）。
 * 类型证据 Brokerage 域。
 */
@Schema(name = "PopularizeBrokerageLogRow", description = "佣金记录行（恒 19 键）")
public class PopularizeBrokerageLogRowDoc {

	@Schema(description = "佣金记录 ID", example = "1")
	public Long id;

	@Schema(description = "佣金类型（存储原样，可 null）", example = "order")
	public String brokerage_type;

	@Schema(description = "订单号（字符串）", example = "202311010001")
	public String order_id;

	@Schema(description = "推广员用户 ID", example = "1")
	public Long user_id;

	@Schema(description = "购买会员用户 ID", example = "2")
	public Long buy_user_id;

	@Schema(description = "来源（存储原样）", example = "")
	public String source;

	@Schema(description = "订单类型", example = "normal")
	public String order_type;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "订单金额（分）", example = "9900")
	public Integer price;

	@Schema(description = "是否已结算（缺省 false）", example = "false")
	public Boolean is_close;

	@Schema(description = "计划结算时间（Unix 秒；可 null）", example = "1700000000")
	public Integer plan_close_time;

	@Schema(description = "计划结算日期（yyyy-MM-dd HH:mm:ss 系统时区；plan_close_time null → null）", example = "2023-11-15 06:13:20")
	public String plan_close_date;

	@Schema(description = "佣金形式（money/point）", example = "money")
	public String commission_type;

	@Schema(description = "佣金金额（分；**commission_type=point 时恒 0**；否则存储原样可 null）", example = "100")
	public Integer rebate;

	@Schema(description = "佣金积分（归一 int：null/空白/非数字 → 0）", example = "0")
	public Integer rebate_point;

	@Schema(description = "明细 JSON 字符串（存储原样，可 null）", example = "")
	public String detail;

	@Schema(description = "明细解码对象（detail JSON 解析；空白/解析失败 → {}）", example = "{}")
	public Map<String, Object> detail_map;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer updated;

}
