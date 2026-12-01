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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新数值属性请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ServiceLabelsController.updateServiceLabels}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；**label_id 由路径值注入覆盖 body 同名键**；company_id 经 JWT readRequiredLong。
 * {@code ServiceLabelsCreateService.updateServiceLabels}（事务）：label_name 必填 trim 非空白；label_price 必填元值（BigDecimal ×100 HALF_UP 转分，
 * 非数字/溢出 → validation.numeric，<0 → validation.min.numeric）；service_type 必填且仅 point/deposit/timescard；
 * label_desc 可选（缺省/null → ""）；校验失败文案「更新会员数值属性出错.」+ errors{字段:[规则]}。
 */
@Schema(
		name = "ServiceLabelsUpdateBody",
		description = "更新数值属性请求体（label_name/label_price/service_type 必填；label_id 以路径为准；JSON 时同名 query 键被 body 覆盖）")
public class ServiceLabelsUpdateBodyDoc {

	@Schema(
			description = "属性名称（必填；trim 非空白；缺失/空白 → 包装 422「更新会员数值属性出错.」+ errors.label_name validation.required）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "次卡次数")
	public String label_name;

	@Schema(
			description =
					"属性价格（必填；元，数字/数字串；×100 HALF_UP 转分存储；缺失/空白 → 包装 422 errors.label_price validation.required；"
							+ "非数字/溢出 → validation.numeric；<0 → validation.min.numeric）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "100.00")
	public Object label_price;

	@Schema(
			description = "服务类型（必填；仅 point 积分 / deposit 储值 / timescard 次卡；缺失/空白 → 包装 422 errors.service_type validation.required；其他值 → validation.in）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			allowableValues = {"point", "deposit", "timescard"},
			example = "timescard")
	public String service_type;

	@Schema(description = "属性描述（可选；缺省/null → \"\"；非 String 经 String.valueOf）", example = "")
	public String label_desc;
}