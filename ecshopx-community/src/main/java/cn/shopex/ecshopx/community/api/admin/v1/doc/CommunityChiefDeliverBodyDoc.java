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

package cn.shopex.ecshopx.community.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；店铺发货请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityActivityController.deliver} → {@code CommunityActivityService.deliverChief}。
 * JSON 时 query 与 body 合并（body 同名键优先），键缺失再兜底读 query。
 */
@Schema(
		name = "CommunityChiefDeliverBody",
		description =
				"店铺发货请求体（2 个被读取键；activity_id 必填；distributor_id 仅 distributor JWT 必填；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityChiefDeliverBodyDoc {

	@Schema(
			description =
					"活动 id（Number 或数字字符串，须 >0；缺失/空白报 The given data was invalid. + "
							+ "errors.activity_id=[validation.required]，非数字/≤0 报 validation.integer"
							+ "（均 HTTP 200 + data.status_code=422）；查无报「无效的活动」）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(
			description =
					"店铺 id（**distributor JWT 必填**：缺失/空白报 errors.distributor_id=[validation.required]、"
							+ "非整数报 validation.integer，均 The given data was invalid. + "
							+ "**HTTP 200 + data.status_code=400（嵌入码）**；须与活动行 distributor_id 一致"
							+ "（null 按 0），否则「没有当前活动的操作权限」200+403；非 distributor JWT 忽略入参恒 0 平台活动）",
			example = "12")
	public Object distributor_id;
}