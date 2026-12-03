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

/**
 * 仅 OpenAPI 文档；运费模板详情行（toTemplateDetailRow:654-673，恒 16 键；创建/更新/详情共用；
 * name 经语言切片覆写 applyShippingTemplateDetailNameLangOverlay）。类型证据 ShippingTemplates 域。
 * 创建路径 protect/protect_rate/minprice 恒 null。
 */
@Schema(name = "OrdersShippingTemplateDetailRow", description = "运费模板详情（恒 16 键）")
public class OrdersShippingTemplateDetailRowDoc {

	@Schema(description = "模板 ID", example = "1")
	public Long template_id;

	@Schema(description = "公司 ID", example = "1")
	public Long company_id;

	@Schema(description = "店铺 ID（JWT distributor_id，缺省 0）", example = "0")
	public Long distributor_id;

	@Schema(description = "供应商 ID（supplier 会话=operator_id，否则 0）", example = "0")
	public Long supplier_id;

	@Schema(description = "模板名称（语言切片覆写）", example = "全国包邮模板")
	public String name;

	@Schema(description = "是否包邮（**字符串** \"0\"/\"1\"）", example = "0")
	public String is_free;

	@Schema(description = "计价方式（**字符串** \"1\" 重量/\"2\" 件数/\"3\" 金额/\"4\" 体积）", example = "1")
	public String valuation;

	@Schema(description = "保价开关（创建恒 null）", example = "null")
	public Boolean protect;

	@Schema(description = "保价费率（3 位小数字符串；创建恒 null）", example = "null")
	public String protect_rate;

	@Schema(description = "最低保价费（2 位小数字符串；创建恒 null）", example = "null")
	public String minprice;

	@Schema(description = "是否启用（布尔）", example = "true")
	public Boolean status;

	@Schema(description = "运费配置（**JSON 字符串**；结构见请求 fee_conf；包邮模板可 null）", example = "[{\"add_fee\":\"10\",\"add_standard\":\"1\",\"start_fee\":\"5\",\"start_standard\":\"1\"}]")
	public String fee_conf;

	@Schema(description = "不配送区域（JSON 字符串；无 → \"[]\"）", example = "[]")
	public String nopost_conf;

	@Schema(description = "包邮条件配置（JSON 字符串；结构见请求 free_conf；可 null）", example = "[]")
	public String free_conf;

	@Schema(description = "创建时间（Unix 秒）", example = "1700000000")
	public Integer create_time;

	@Schema(description = "更新时间（Unix 秒）", example = "1700000000")
	public Integer update_time;
}