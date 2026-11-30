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
 * 仅 OpenAPI 文档；设置白名单状态请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code SettingController.saveWhitelistSetting} → {@code handleWhitelistSetting}
 * （query 首个非空白值 + body 覆盖；显式空串经 overlay 补入）→
 * {@code WhitelistSettingRedisService.getMergedConfig}（两键均缺失/null 时纯读回显不写；
 * 任一键非 null 触发条件写入：status 仅 Boolean true 或字面量 "true" →true；
 * tips String.valueOf+trim 空归默认；仅写此两键，其余键忽略）。
 */
@Schema(
		name = "CompanysWhitelistSettingSaveBody",
		description =
				"白名单设置请求体（仅 whitelist_status/whitelist_tips 两键，其余键忽略；均可选——"
						+ "两键均缺失/null 时等价读回显不写入；任一键非 null（含显式空串）触发覆盖写入）")
public class CompanysWhitelistSettingSaveBodyDoc {

	@Schema(
			description = "白名单开关（仅 JSON 布尔 true 或字面量字符串 \"true\"（区分大小写）存 true；"
					+ "\"1\"/\"TRUE\"/数值等其余形态均存 false；缺失/null 沿用已存归一值）",
			example = "true")
	public Object whitelist_status;

	@Schema(
			description = "白名单拦截提示语（String.valueOf 后 trim；空串归默认「登录失败，手机号不在白名单内！」；"
					+ "缺失/null 沿用已存值）",
			example = "仅限内部会员登录")
	public Object whitelist_tips;
}