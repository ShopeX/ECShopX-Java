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


package cn.shopex.ecshopx.companys.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定关系 result（命中/新建时恒 8 键；未绑定 → []）。
 */
@Schema(name = "CompanysBindCheckoutRelRow")
public class CompanysBindCheckoutRelRowDoc {

	@Schema(description = "关系行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "小程序 appid（claims.wxapp_appid 缺省 no_wxapp_app_id）", example = "wx1234567890abcdef")
	public String app_id;

	@Schema(description = "恒 wxa", example = "wxa")
	public String app_type;

	@Schema(description = "openid（claims.open_id 兜底 openid；缺省空串）", example = "")
	public String openid;

	@Schema(description = "unionid（缺省空串）", example = "")
	public String unionid;

	@Schema(description = "运营账号 id", example = "1001")
	public Long operator_id;

	@Schema(description = "绑定时间秒", example = "1767225600")
	public Long bound_time;
}
