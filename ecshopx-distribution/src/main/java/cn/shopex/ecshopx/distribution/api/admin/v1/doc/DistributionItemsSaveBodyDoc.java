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
 * 仅 OpenAPI 文档；添加店铺关联店铺商品请求体（{@code @FlexibleBody Map}，DistributorController:1930-1959 →
 * {@code DistributorItemsSaveRequestValidator.validate}）。读取 distributor_ids、item_ids（均必填，**非空数组或字符串「_all」**）、is_can_sale（可选）。
 * 缺失/null → ResourceException「参数 distributor_ids/item_ids 不能为空」；非数组且非 _all →「参数 X 格式无效，需为数组或 _all」；
 * 上述经控制器捕获 → wxaCodeDingoStyle → HTTP 200 **ApiResult 包装** {code:200,msg:success,data:{message,status_code:422}}。
 * _all → 公司全部非删除店铺/全部默认商品；is_can_sale true/「true」→ 仅可售。
 */
@Schema(name = "DistributionItemsSaveBody")
public class DistributionItemsSaveBodyDoc {

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "店铺（分销员）ID"),
			arraySchema =
					@Schema(description = "店铺 ID 列表（必填，非空数组；或字符串「_all」表示公司全部非删除店铺）"))
	public List<Long> distributor_ids;

	@Schema(requiredMode = Schema.RequiredMode.REQUIRED)
	@ArraySchema(
			schema = @Schema(type = "integer", format = "int64", description = "商品（默认 SKU）ID"),
			arraySchema =
					@Schema(description = "商品 ID 列表（必填，非空数组；或字符串「_all」表示全部默认商品）"))
	public List<Long> item_ids;

	@Schema(description = "是否仅可售（Boolean 或「true」字符串，缺省 false）", example = "false")
	public Boolean is_can_sale;
}