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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存店铺隔离白名单请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.openDistributorDividedSetting}（query 首个非空白值 + body 覆盖；
 * open_distributor_divided 非 null 触发写分支，否则读回显）→
 * {@code OpenDistributorDividedSettingRedisService.setOpenDistributorDivided}
 * （**仅写 {open_distributor_divided:原值} 单键包装，其余 merged 键忽略；值不校验不归一**）。
 * 内层规范键 status/template_id 见读侧 defaultInnerMap 与 statusStringIsTrue。
 */
@Schema(
		name = "CompanysOpenDividedSettingSaveBody",
		description =
				"店铺隔离白名单请求体（open_distributor_divided 非 null 触发写入，否则等价读回显；"
						+ "仅该键被存储——原值包进 {open_distributor_divided:值} 覆盖 SET Redis，其余键忽略。"
						+ "规范形态为对象：内层 status（读侧字符串 \"true\" 忽略大小写判开启）/template_id 等；"
						+ "内层其余键透传存储并在读回显中原样返回）")
public class CompanysOpenDividedSettingSaveBodyDoc {

	@Schema(
			requiredMode = Schema.RequiredMode.REQUIRED,
			description = "店铺隔离白名单配置（写分支触发键：存在且非 null；缺失/null 时本请求等价读回显。"
					+ "值不校验不归一、原样存储；规范为对象，内层固定键 status/template_id，其余内层键透传）",
			example = "{\"status\":\"true\",\"template_id\":123}")
	public Object open_distributor_divided;
}