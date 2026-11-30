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
 * 仅 OpenAPI 文档；删除经销商商品请求体（{@code @FlexibleBody Map}，DistributorController:1888-1930 →
 * {@code DistributorItemsDeleteRequestValidator.validateAndParse}）。读取 distributor_id 与 item_ids：
 * distributor_id 缺失/空白 → ResourceException「请选择需要删除的店铺」；非数值 →「参数 distributor_id 格式无效」。
 * item_ids 缺失/空白/空列表 →「请选择需要删除的商品」；非标量/列表/数组 →「参数 item_ids 格式无效」；
 * 接受单标量（Number/String）或列表/数组，非数字 token 宽松忽略（删除 0 行仍 status:true）。
 * 「请选择需要删除的店铺/商品」由控制器捕获 → HTTP 200 {data:{message,status_code:422}}；其余 ResourceException 再抛 → 200 嵌入 422。
 */
@Schema(name = "DistributionItemsDeleteBody")
public class DistributionItemsDeleteBodyDoc {

	@Schema(
			description = "店铺（分销员）ID（必填，接受数字/数字字符串；缺失/空白 → 422「请选择需要删除的店铺」；非数值 → 422「参数 distributor_id 格式无效」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Integer distributor_id;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "商品 ID"),
			arraySchema =
					@Schema(
							description =
									"商品 ID 列表（必填；亦接受单标量 Number/String；缺失/空 → 422「请选择需要删除的商品」；非数字 token 宽松忽略）"))
	public List<Long> item_ids;
}