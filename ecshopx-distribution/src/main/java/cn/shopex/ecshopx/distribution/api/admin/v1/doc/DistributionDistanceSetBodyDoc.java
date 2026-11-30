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

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存距离配置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code DistributorController.setDistance} + {@code mergeInputLikeFlexibleResolver}（CT 依赖合并）。
 * distance 可选（null → 0；非数值/空/非有限/超 int 范围 → BadRequest → 嵌入 422 distance 参数无效）；
 * distributor_id/distributorIds 可选（作用域，标量/数组/JSON 字符串；staff 受 JWT distributor_ids 限制，无可操作店铺 → 嵌入 422）。
 * company_id≤0 → 嵌入 422 company_id 无效；merchant 的 merchant_id 无效 → 嵌入 422 merchant_id 无效。
 */
@Schema(name = "DistributionDistanceSetBody", description = "保存距离配置请求体（distance/distributor_id/distributorIds 均可选）")
public class DistributionDistanceSetBodyDoc {

	@Schema(description = "配送距离（可选；null → 0；非数值/空/超 int 范围 → 嵌入 422 distance 参数无效）", example = "5")
	public Object distance;

	@Schema(description = "店铺 id 作用域（可选；标量/数组/JSON 字符串；与 distributorIds 二选一，优先 distributor_id）",
			example = "1")
	public Object distributor_id;

	@Schema(description = "店铺 id 作用域（可选；distributor_id 缺失时启用；数组/JSON 字符串）", example = "[1,2]")
	public Object distributorIds;
}