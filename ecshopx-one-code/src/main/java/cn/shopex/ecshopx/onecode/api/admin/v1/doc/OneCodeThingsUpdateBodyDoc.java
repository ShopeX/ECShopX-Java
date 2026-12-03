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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新物品请求体（{@code ThingsController.updateThings} + mergeInputLikeFlexibleResolver）。
 * @FlexibleBody(required=false) Map 双通道：application/json 时 query 参数 + body 合并（**body 覆盖 query**）；非 JSON 时仅 body（form 经解析器）。
 * 校验（均 BadRequestException → HTTP 200 嵌入 422）：thing_name 必填非空「物品名称必填」；pic 必填非空「请上传物品图片」；
 * **price 输入单位为元**（BigDecimal ≥0.01；null/空白/非数字/<0.01/×100 HALF_UP 转分 int 溢出 →「价格必填,且要大于0」）；
 * **intro 键必填**（服务层缺失 →「缺少必填字段: intro」；键存在但 null/空白 → **不更新该列，保留原值**；非空白 → 更新）。
 * distributor_id：gate 读取（staff 店铺范围校验），**不落库**。path thing_id 另校验（「请确认您所编辑的物品是否存在」）。
 */
@Schema(name = "OneCodeThingsUpdateBody")
public class OneCodeThingsUpdateBodyDoc {

	@Schema(description = "物品名称（**必填**；非空，非字符串 toString，不 trim；null/空白 → 嵌入 422「物品名称必填」）", example = "示例物品")
	public Object thing_name;

	@Schema(description = "物品图片 URL（**必填**；非空；null/空白 → 嵌入 422「请上传物品图片」）", example = "https://example.com/thing.jpg")
	public Object pic;

	@Schema(
			description =
					"官方建议售价（**必填**；**单位：元**，≥0.01；null/空白/非数字/<0.01/转分溢出 → 嵌入 422「价格必填,且要大于0」；×100 HALF_UP 转分存储）",
			example = "99.00")
	public Object price;

	@Schema(
			description =
					"图文详情（**键必填**：缺失 → 嵌入 422「缺少必填字段: intro」；键存在但 null/空白 → 不更新该列〔保留原值〕；非空白 → 更新）",
			example = "<p>示例详情</p>")
	public Object intro;

	@Schema(
			description =
					"店铺 ID（可选；仅 gate 读取——staff 类型且 JWT 带店铺列表时校验范围，越权 → 嵌入 403「您没有权限管理此店铺」；**不落库**）",
			example = "0")
	public Object distributor_id;
}