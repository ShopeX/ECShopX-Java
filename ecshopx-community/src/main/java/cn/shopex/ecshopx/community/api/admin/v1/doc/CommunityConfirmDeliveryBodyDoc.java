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
 * 仅 OpenAPI 文档；确认发货请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunityActivityController.confirmDeliveryStatus} →
 * {@code CommunityActivityService.updateConfirmStatus}。
 * JSON 时 query 参数与 body 合并（body 同名键优先），键缺失时再兜底读 query。
 */
@Schema(
		name = "CommunityConfirmDeliveryBody",
		description =
				"确认发货请求体（2 个被读取键；activity_id 必填；distributor_id 仅 distributor JWT 生效；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunityConfirmDeliveryBodyDoc {

	@Schema(
			description =
					"活动 id（Number 或数字字符串，须 >0；缺失/空白报 The given data was invalid. + "
							+ "errors.activity_id=[validation.required]，非数字/≤0 报 validation.integer"
							+ "（均 HTTP 200 + data.status_code=422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "1")
	public Object activity_id;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取**：整数解析，缺失/空白/非数字按 null → 查询条件为"
							+ " distributor_id IS NULL；非 distributor JWT 忽略入参、固定限定 distributor_id=0 平台活动；"
							+ "查无匹配报「未查询到更新数据」）",
			example = "12")
	public Object distributor_id;
}