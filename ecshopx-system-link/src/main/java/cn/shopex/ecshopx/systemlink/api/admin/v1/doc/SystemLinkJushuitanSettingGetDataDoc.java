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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；聚水潭配置 data（JushuitanSettingAdminService.getSetting）。
 * 数据源 **Redis 键 JushuitanSetting:{sha1(company_id)}**（由保存端点/授权回调写入）；键缺失/空/非法 JSON → {is_open:false}。
 * 缓存对象整体透传（保存端写 is_open/shop_id，授权回调可写其他键）；**恒追加 oauth_url 与 shop_callback_url**。
 * oauth_url：配置 ecshopx.jushuitan.oauth-base-url（须 https 绝对 URL，否则 422）+ app_key/timestamp/state(=company_id)/charset=utf-8/sign（MD5 签名）；
 * base 未配置 → ?{query}。shop_callback_url：APP_URL + /api/systemlink/jushuitan/{company_id}（APP_URL 空 → 相对路径）。
 */
@Schema(name = "SystemLinkJushuitanSettingGetData")
public class SystemLinkJushuitanSettingGetDataDoc {

	@Schema(description = "是否开启聚水潭对接（缓存原值；无缓存默认 false）", example = "true")
	public Boolean is_open;

	@Schema(description = "聚水潭店铺ID（**条件键**：保存/授权写入后存在；int）", example = "12345")
	public Integer shop_id;

	@Schema(description = "OAuth 授权跳转 URL（**恒有**；含 app_key/timestamp/state/charset/sign 查询串；base 未配置时为 ?query 相对形态）",
			example = "https://openapi.jushuitan.com/openWebIframe.html?app_key=ak001&timestamp=1764892800&state=1&charset=utf-8&sign=abc123")
	public String oauth_url;

	@Schema(description = "店铺授权回调 URL（**恒有**；APP_URL+/api/systemlink/jushuitan/{company_id}）",
			example = "https://shop.example.com/api/systemlink/jushuitan/1")
	public String shop_callback_url;

	@Schema(description = "缓存其余键运行时透传（授权回调写入，如 token 相关；样例示意）",
			example = "{\"access_token\":\"***\"}")
	public java.util.Map<String, Object> extra;
}
