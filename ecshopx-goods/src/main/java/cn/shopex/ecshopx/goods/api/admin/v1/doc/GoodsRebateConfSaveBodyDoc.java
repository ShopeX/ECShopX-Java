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
 * 仅 OpenAPI 文档；返利配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code ItemsController.updateItemsRebateConf}：mergeInputLikeFlexibleResolver（application/json 时 query + body 合并，
 * body 覆盖同名键；非 JSON 仅取 body）；company_id 经 readRequiredLong（缺失/非数字 → 包装 422「company_id 缺失或无效」）；
 * rebate_type trim 非空白才生效（否则服务侧缺省 default）。
 * {@code ItemsRebateConfUpdateService.updateRebateConf}：**键名 rebateConf（驼峰）**；null/空白串 → rebateConf 不能为空；
 * List 元素非对象 → rebateConf 须为对象数组；String 非法 JSON 数组 → rebateConf 不是合法 JSON 数组；其他类型 → rebateConf 格式错误；
 * 行 item_id 必填（数字/数字串，缺失/非数字 → 每项必须包含有效的 item_id）；行去除 item_id 后**其余键原样序列化**写入 items.rebate_conf
 * （动态透传键，无固定枚举；序列化失败 → rebateConf 行内容无法序列化为 JSON）；rebate_type 同值写入所有行；
 * 按 item_id+company_id 更新（无存在性校验，无匹配 no-op），逐行更新无批量事务。
 */
@Schema(
		name = "GoodsRebateConfSaveBody",
		description = "返利配置请求体（rebateConf 必填；rebate_type 可选缺省 default；JSON 时同名 query 键被 body 覆盖）")
public class GoodsRebateConfSaveBodyDoc {

	@Schema(
			description =
					"返利配置行（必填；**键名 rebateConf 驼峰**；对象数组或等价 JSON 数组字符串；null/空白串 → 包装 422「rebateConf 不能为空」；"
							+ "元素非对象 → 包装 422「rebateConf 须为对象数组」；非法 JSON 数组 → 包装 422「rebateConf 不是合法 JSON 数组」；其他类型 → 包装 422「rebateConf 格式错误」）。"
							+ "行固定键 item_id（必填，SKU 商品 ID，数字/数字串；缺失/非数字 → 包装 422「每项必须包含有效的 item_id」）；"
							+ "行内其余键为动态透传键（去除 item_id 后原样序列化写入 items.rebate_conf，无固定枚举，取值由调用方约定）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "[{\"item_id\":101,\"profit\":10,\"popularize_profit\":5}]")
	public Object rebateConf;

	@Schema(
			description = "分佣计算方式（可选；trim 非空白才生效，缺省/空白 → default；原样写入 items.rebate_type，无枚举校验）",
			example = "default")
	public String rebate_type;
}