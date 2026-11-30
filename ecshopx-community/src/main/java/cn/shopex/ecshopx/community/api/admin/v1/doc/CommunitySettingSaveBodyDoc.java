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
 * 仅 OpenAPI 文档；社区团设置保存请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code CommunitySettingController.save}（validateSaveInput）→
 * {@code CommunitySettingService.saveSetting}：**整包 merged Map 序列化写 Redis**（未知键透传保存并在响应回显），
 * 仅 condition_type/condition_money/rebate_ratio 参与校验。
 */
@Schema(
		name = "CommunitySettingSaveBody",
		description =
				"社区团设置保存请求体（6 个已知键：condition_type 必填；整包透传写 Redis——其余未知键原样保存并回显；"
						+ "JSON 时同名 query 与 body 等价、body 优先）")
public class CommunitySettingSaveBodyDoc {

	@Schema(
			description =
					"成团条件类型（**必须为字符串** \"num\" 按数量 / \"money\" 按金额；缺失/非字符串/空白/其他值均报"
							+ "「成团条件必选」HTTP 200+422）",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "money")
	public String condition_type;

	@Schema(
			description =
					"最低成团金额（元；仅 condition_type=money 且值非 null/非空白时校验：须为 ≥0 数值"
							+ "（数字或数字字符串），否则「最低成团金额必填」HTTP 200+422；缺失/null/空白跳过校验；"
							+ "成团时 ×100 四舍五入比分）",
			example = "100.00")
	public Object condition_money;

	@Schema(
			description = "佣金比例（可选；键出现且非 null/非空白时须为 0–100 数值，否则「佣金比例在0～100之间」HTTP 200+422）",
			example = "5")
	public Object rebate_ratio;

	@Schema(description = "团长协议内容（可选；不校验，透传保存；键名为源码拼写 aggrement；前端团长接口透出）", example = "团长协议内容")
	public String aggrement;

	@Schema(description = "社区团说明（可选；不校验，透传保存；前端团长接口透出）", example = "社区团玩法说明")
	public String explanation;

	@Schema(
			description =
					"店铺 id（**仅 distributor JWT 读取**：原样拼 Redis key community_setting:{company_id}_{值}，"
							+ "不校验整数，缺失按空串后缀；同时随整包透传保存；非 distributor JWT 忽略、固定写 {company_id}_0）",
			example = "12")
	public Object distributor_id;
}