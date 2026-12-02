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

package cn.shopex.ecshopx.im.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取一洽配置成功信封（标准 ApiResult，im admin EChatController.getInfo）。
 * 证据：{@code EChatConfigService.getInfo}——Redis im:echat:{companyId}；空/解析失败/null → 默认 {is_open:false,echat_url:""}；
 * 命中 → 存储 JSON 透传 + is_open 缺失/null 补 Boolean false、echat_url 缺失/null 补 ""。
 * 保存端点仅写 is_open（归一字符串 "true"/"false"）与 echat_url 两键，故 is_open 实际为字符串或默认布尔。
 */
@Schema(name = "ImEchatGetSuccessEnvelope")
public class ImEchatGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "一洽配置")
	public ImEchatGetDataDoc data;

	@Schema(name = "ImEchatGetData")
	public static class ImEchatGetDataDoc {

		@Schema(
				description = "开启状态（存储为字符串 \"true\"/\"false\"（保存端点归一）；无配置/缺失补 Boolean false）",
				example = "false")
		public Object is_open;

		@Schema(description = "一洽客服链接地址（缺失/null 补 \"\"）", example = "")
		public String echat_url;
	}
}