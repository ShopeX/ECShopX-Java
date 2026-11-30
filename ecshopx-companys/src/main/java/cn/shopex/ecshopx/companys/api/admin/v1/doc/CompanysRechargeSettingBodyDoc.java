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
 * 仅 OpenAPI 文档；储值功能状态读写请求体（{@code @FlexibleBody(required=false) Map}，GET+POST 共享映射）。
 * 证据：{@code SettingController.rechargeSetting}（query 首个非空白值 + body 覆盖，overlay 补显式空串）→
 * {@code RechargeSettingRedisService.handle}（仅读 recharge_status 一键；键出现且非 null 触发写入，
 * stored = !rechargeStatusLooselyEqualsFalseString：仅 Boolean true / 数值 0 / 字面量 "false" / 求值为 0 的数值串存 false，
 * 其余存 true；缺失/null 为纯读）。
 */
@Schema(
		name = "CompanysRechargeSettingBody",
		description = "储值功能状态读写请求体（仅 recharge_status 一键生效，其余键忽略；"
				+ "query 与 body 同名键 body 优先；缺失/null 为纯读）")
public class CompanysRechargeSettingBodyDoc {

	@Schema(
			description = "储值功能开关（可选；**键出现且非 null 即触发写入**，写入值 = !松散等于\"false\"："
					+ "仅 JSON 布尔 true、数值 0、字面量 \"false\"（区分大小写、不 trim）、求值为 0 的数值串（\"0\"/\"0.0\"/\"-0\" 等）存 false；"
					+ "其余（含 false 布尔、\"true\"/\"1\"/空串/非数字串）存 true。缺失/null 为纯读，返回 Redis 现值或未设置 true）",
			example = "false")
	public Object recharge_status;
}