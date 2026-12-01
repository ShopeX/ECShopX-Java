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
 * 仅 OpenAPI 文档；商品参数（属性值）创建请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.createItemsParams}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；attribute_id/attribute_value 控制器非空白校验（必须填写attribute_id / 必须填写attribute_value）；
 * company_id 由 JWT readRequiredLong 注入覆盖（body 同名键无效）。
 * {@code ItemsAttributesCreateService.createItemsParamsAttributeValue}：attribute_id ≥1 整数（非数字/<1 → attribute_id 缺失或无效）；
 * 属性不存在/跨公司 → 属性不存在attribute_id:{id}；shop_id 非数字 → 0；sort 原样 String.valueOf（缺省 "0"）；
 * image_url 原样 toString（缺省 ""）；country_code 经 RequestCountryCode.resolve（支持标签忽略大小写，非法回落缺省 zh-CN）。
 */
@Schema(
		name = "GoodsItemsParamsCreateBody",
		description = "商品参数（属性值）创建请求体（attribute_id/attribute_value 必填；JSON 时同名 query 键被 body 覆盖）")
public class GoodsItemsParamsCreateBodyDoc {

	@Schema(
			description = "属性 ID（必填；≥1 整数；空白 → 包装 422「必须填写attribute_id」；非数字/<1 → 包装 422「attribute_id 缺失或无效」；属性不存在/跨公司 → 包装 422「属性不存在attribute_id:{id}」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Long attribute_id;

	@Schema(
			description = "属性值（必填；trim 后非空白；空白 → 包装 422「必须填写attribute_value」；写入 items_attribute_values.attribute_value 并按 country_code 做多语言 upsert）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "白色")
	public String attribute_value;

	@Schema(description = "店铺 ID（可选；缺省 0；非数字 → 0）", example = "0")
	public Long shop_id;

	@Schema(description = "排序（可选；缺省 \"0\"；原样 String.valueOf 写入）", example = "0")
	public String sort;

	@Schema(description = "属性值图片 URL（可选；缺省 \"\"；原样 toString 写入）", example = "")
	public String image_url;

	@Schema(
			description = "语言标签（可选；多语言 upsert 语种；支持 zh-CN/en-CN/ar-SA/zh-TW/ja-JP/ru-RU（忽略大小写），非法/缺省回落 Accept-Language/zh-CN）",
			example = "zh-CN")
	public String country_code;
}