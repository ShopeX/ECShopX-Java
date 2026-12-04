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


package cn.shopex.ecshopx.wechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存域名请求体（@FlexibleBody(required=false) Map；两键均 query 优先、body 非 null 值 String 化覆盖；控制器 trim）。
 * wxaAppId：空白或未绑定本公司 → ResourceException(msg,400,400001)「小程序未绑定，请重新绑定」。
 * templateName：按 key_name+未禁用查模板行取 domain JSON（无行 → wxa-template-fallback.<key> 配置，5 属性齐备才用）；五列与 Redis 全局域名合并去重；
 * **domain 为空 Map → 静默成功不调微信**（fallback 路径不并 Redis）。非空 → modifyDomain(action=set，六列含 udp/tcp，failOnWechatErrcode=false) + webviewdomain 非空列表再 setwebviewdomain。
 */
@Schema(name = "WechatWxaSaveDomainBody")
public class WechatWxaSaveDomainBodyDoc {

	@Schema(description = "小程序 appid（业务必填；空白/未绑定 → code=400001+status_code=400）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "模板 key（决定本地域名结构；查无且无 fallback → 空 Map 静默成功）", example = "yykweishop")
	public String templateName;
}
