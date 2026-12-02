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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；创建卡券包请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code PackageController.createPackage} → merge → {@code CardPackageCreateService.create}：
 * 读取 title/package_describe/limit_count/package_content 四键。
 * title 必填字符串 trim 非空 ≤10 字（否则「券包标题必填且最多10字」）；package_describe 字符串 ＞20 字 →「券包描述最多20字」（非字符串字符串化，null → 空串）；
 * limit_count 缺省/null/0 → 1，＞int max → int max，非数值/空白 →「限领次数必需大于0」（负数原样写入，无下限校验）；
 * package_content 必填非空数组（否则「卡券包内容必传」），＞20 项 → Resource「请选择小于20张优惠券」，
 * 元素须对象（否则「参数错误」），逐项读 card_id/give_num（必填 Long，否则「参数错误」）；
 * 券查无 → Resource「优惠券信息不存在」；give_num＞券 get_limit（null→0）→ Resource「{券标题}发送数量不能大于领券限制」。
 */
@Schema(
		name = "PackageCreateBody",
		description =
				"创建卡券包入参（读取 title/package_describe/limit_count/package_content；query/form 与 JSON body 合并，body 覆盖）")
public class PackageCreateBodyDoc {

	@Schema(
			description = "券包标题（必填；须字符串，trim 后非空且 ≤10 字；否则包装 422「券包标题必填且最多10字」；同步多语言切片）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "新人券包")
	public String title;

	@Schema(
			description = "券包描述（可选；字符串 ＞20 字 → 包装 422「券包描述最多20字」；非字符串字符串化；null → 空串；同步多语言切片）",
			example = "注册即送")
	public String package_describe;

	@Schema(
			description =
					"限领次数（可选；缺省/null/0 → 1；＞2147483647 → 2147483647；非数值/空白 → 包装 422「限领次数必需大于0」；负数原样写入）",
			example = "1")
	public Object limit_count;

	@ArraySchema(
			arraySchema = @Schema(
					description =
							"券包内容（必填非空数组，否则包装 422「卡券包内容必传」；＞20 项 → 包装 422「请选择小于20张优惠券」；"
									+ "元素须对象，否则包装 422「参数错误」）",
					requiredMode = Schema.RequiredMode.REQUIRED),
			schema = @Schema(implementation = ContentItemDoc.class))
	public List<Object> package_content;

	@Schema(name = "PackageCreateContentItem", description = "券包内容项")
	public static class ContentItemDoc {

		@Schema(
				description = "优惠券 ID（必填 Long；缺失/非法 → 包装 422「参数错误」；本公司查无 → 包装 422「优惠券信息不存在」）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "1")
		public Object card_id;

		@Schema(
				description =
						"发送数量（必填 Long；缺失/非法 → 包装 422「参数错误」；＞券 get_limit（null→0）→ 包装 422「{券标题}发送数量不能大于领券限制」）",
				requiredMode = Schema.RequiredMode.REQUIRED,
				example = "1")
		public Object give_num;
	}
}