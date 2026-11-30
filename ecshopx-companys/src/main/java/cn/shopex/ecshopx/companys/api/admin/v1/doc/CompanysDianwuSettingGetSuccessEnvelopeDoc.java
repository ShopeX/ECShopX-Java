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
 * 仅 OpenAPI 文档；获取店务端设置成功信封，对应
 * {@code ApiResult.ok(DianwuSettingRedisService.getDianwuSetting(companyId))}：
 * Redis DianwuSetting:{companyId} 无值/空白/JSON 损坏/解析 null → {dianwu_show_status:false}；
 * 命中 Map 透传且 dianwu_show_status 恒有（严格 Boolean.TRUE 判定，其余一律 false）。
 */
@Schema(name = "CompanysDianwuSettingGetSuccessEnvelope")
public class CompanysDianwuSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店务端设置（dianwu_show_status 恒有；正常存储仅此一键）")
	public CompanysDianwuSettingGetDataDoc data;

	@Schema(name = "CompanysDianwuSettingGetData")
	public static class CompanysDianwuSettingGetDataDoc {

		@Schema(
				description = "店务端展示开关（**恒有布尔**：仅存储值为布尔 true 才 true，字符串 \"true\"/1 等一律 false；"
						+ "缺省/缓存损坏 false）",
				example = "false")
		public Boolean dianwu_show_status;
	}
}