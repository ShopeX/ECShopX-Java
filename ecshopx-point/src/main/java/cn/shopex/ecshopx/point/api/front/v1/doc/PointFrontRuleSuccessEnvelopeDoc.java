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

package cn.shopex.ecshopx.point.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 积分规则成功信封（标准 ApiResult，point front PointMemberRuleController.info）。
 * 证据：控制器从 PointMemberRuleReadService.getPointRule(companyId, country_code) 全量配置中
 * **仅取 2 键** {name,rule_desc}（null → 空串；其余规则键不透出）。
 * country_code 空白 → zh-CN（语言切片）。副作用：无（只读配置）。
 */
@Schema(name = "PointFrontRuleSuccessEnvelope")
public class PointFrontRuleSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "积分规则展示（恒 2 键）")
	public PointFrontRuleDataDoc data;

	@Schema(name = "PointFrontRuleData")
	public static class PointFrontRuleDataDoc {

		@Schema(description = "积分名称（配置 name；null → 空串）", example = "积分")
		public String name;

		@Schema(description = "积分规则说明（配置 rule_desc；null → 空串；HTML/文本原样）", example = "<p>消费 1 元积 1 分</p>")
		public String rule_desc;
	}
}