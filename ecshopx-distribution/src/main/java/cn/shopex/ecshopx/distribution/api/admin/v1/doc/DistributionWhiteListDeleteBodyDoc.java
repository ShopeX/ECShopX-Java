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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；删除白名单请求体（{@code @FlexibleBody Map}，DistributorWhiteListController:242-267 →
 * {@code DistributorWhiteListDeleteService.deleteWhiteList}）。两键均可选：
 * type 为精确字符串 "id" → 按白名单主键删除（id 宽松解析，非数字/≤0 元素忽略；命中行按 mobile 同租户批量删除，distributor 操作员再限定自身 distributor_id）；
 * type 缺省/非字符串/其他值 → 按店铺 distributor_id 删除（id 严格解析，null/空白/非数字元素 → 422「请求参数格式错误」）。
 * id 缺省/空数组 → 不删除仍 status:true。id 运行时接受数组或单个数字/数字字符串（此处以数组为主形态）。
 */
@Schema(name = "DistributionWhiteListDeleteBody")
public class DistributionWhiteListDeleteBodyDoc {

	@Schema(
			description = "删除模式（可选）：精确字符串 \"id\" → 按白名单主键删除；缺省或其他值 → 按店铺 distributor_id 删除",
			nullable = true,
			example = "id")
	public String type;

	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "目标 ID"),
			arraySchema =
					@Schema(
							description =
									"删除目标 ID（可选，数组或单个数字/数字字符串）：type=id → 白名单主键 ID（宽松解析，非数字/≤0 元素忽略）；"
											+ "type 缺省/其他 → 店铺 distributor_id（严格解析，非法元素 → 422「请求参数格式错误」）。空/缺省 → 不删除仍成功",
							nullable = true))
	public List<Long> id;
}