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
 * 仅 OpenAPI 文档；首页配置中的一洽客服块（EChatConfigService.getInfo，Redis im:echat:{company_id}）。
 *
 * <p>缺失/非法 JSON → {is_open:false, echat_url:""}；命中时补齐这两键（null 视为缺省），其余键透传。
 */
@Schema(name = "WechatFrontCommonSettingEchat", description = "一洽客服配置（2 固定键）")
public class WechatFrontCommonSettingEchatDoc {

	@Schema(description = "是否开启（缺省 false）", example = "false")
	public Boolean is_open;

	@Schema(description = "客服链接（缺省空串）", example = "https://example.com/echat")
	public String echat_url;
}
