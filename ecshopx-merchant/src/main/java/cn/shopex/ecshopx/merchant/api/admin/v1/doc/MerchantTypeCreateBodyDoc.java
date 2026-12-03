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

package cn.shopex.ecshopx.merchant.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；新增商户类型请求体（{@code MerchantSettingController.collectCreateTypeParams:536-567}，仅读 4 键）。
 * 双通道：query/form 参数（同名 key 或 key[] 别名；单值标量、多值列表）与 application/json body 同名键等价，**JSON body 逐键覆盖**。
 * **JSON 解析失败/非对象 → IOException 未捕获 → 真实 500**。
 * 校验（{@code MerchantTypeCreateService}）：
 * name **必填**（null/空白/trim 后 >18 字符 → 422「名称必填且不能超过18个字符」）；
 * sort **必填**（null/空白/非整数/超 0-999999 → 422「排序为0-999999的整数」）；
 * parent_id 可选（null/空白 → 0 顶级；非整数/<0 → 422「父级ID必须大于等于0」；父级查无 → 422「父级数据错误，请检查后重新提交」；父级 level≥2 → 422「只能添加到二级」）；
 * is_show 可选无校验（布尔原样；其他值归一化字符串 =="1" → true，否则 false；缺省 false）。
 * 同公司同父级重名 → 422「名称已存在」。Accept-Language 用于多语言写入。
 */
@Schema(name = "MerchantTypeCreateBody")
public class MerchantTypeCreateBodyDoc {

	@Schema(
			description =
					"类型名称（**必填**；trim 后 ≤18 字符；null/空白/超长 → 422「名称必填且不能超过18个字符」；同公司同父级重名 → 422「名称已存在」）",
			example = "示例类型")
	public Object name;

	@Schema(
			description = "排序（**必填**；0-999999 整数；null/空白/非整数/超范围 → 422「排序为0-999999的整数」）",
			example = "0")
	public Object sort;

	@Schema(
			description =
					"父级 ID（可选；null/空白 → 0 顶级；须 ≥0 整数否则 422「父级ID必须大于等于0」；公司内父级查无 → 422「父级数据错误，请检查后重新提交」；父级 level≥2 → 422「只能添加到二级」）",
			example = "0")
	public Object parent_id;

	@Schema(
			description = "是否显示（可选；布尔原样；其他值归一化字符串 ==\"1\" → true，否则 false；缺省 false）",
			example = "true")
	public Object is_show;
}