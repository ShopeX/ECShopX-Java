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

package cn.shopex.ecshopx.wechat.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；首页配置中的美洽客服块（MeiqiaConfigService.getInfo，Redis im:meiqia:{company_id}）。
 *
 * <p>缺失/非法 JSON → 默认 {channel:"single", meiqia_url:六端空串, is_open:false, is_distributor_open:false}；
 * 命中时 meiqia_url 被规整为**恒 6 键**（值 trim，null → 空串），两个开关归一为布尔，其余键透传。
 */
@Schema(name = "WechatFrontCommonSettingMeiqia", description = "美洽客服配置（4 固定键）")
public class WechatFrontCommonSettingMeiqiaDoc {

	@Schema(description = "渠道模式（缺省 single）", example = "single")
	public String channel;

	@Schema(description = "各端客服链接（恒 6 键）")
	public WechatFrontCommonSettingMeiqiaUrlDoc meiqia_url;

	@Schema(description = "是否开启（归一布尔，缺省 false）", example = "false")
	public Boolean is_open;

	@Schema(description = "是否对门店开启（归一布尔，缺省 false）", example = "false")
	public Boolean is_distributor_open;

	@Schema(name = "WechatFrontCommonSettingMeiqiaUrl", description = "美洽各端链接（恒 6 键，值为 trim 后字符串）")
	public static class WechatFrontCommonSettingMeiqiaUrlDoc {

		@Schema(description = "通用链接", example = "https://example.com/meiqia")
		public String common;

		@Schema(description = "小程序链接", example = "")
		public String wxapp;

		@Schema(description = "H5 链接", example = "")
		public String h5;

		@Schema(description = "APP 链接", example = "")
		public String app;

		@Schema(description = "支付宝小程序链接", example = "")
		public String aliapp;

		@Schema(description = "PC 链接", example = "")
		public String pc;
	}
}
