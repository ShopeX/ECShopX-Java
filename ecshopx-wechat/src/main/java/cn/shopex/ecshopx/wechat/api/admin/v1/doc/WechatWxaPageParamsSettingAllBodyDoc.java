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
 * 仅 OpenAPI 文档；保存页面配置全集请求体（@FlexibleBody(required=false) Map）。
 * template_name/page_name/version：query 优先，body 非 null 值 String 化覆盖（不 trim）。distributor_id/config：body 非 null 值优先（config 含 null 也优先），否则 query 参数。
 * template_name：pc/h5/app 直通否则须 wxapp_template 行或 fallback 配置（400「小程序模板不存在」；fallback domain 非法 → 400「选择的小程序模板不存在」）。
 * page_name 空白 → index。distributor_id truthy（非 null/false/0/"0"/空串）→ version=shop_+后缀（true→1；整数值数字→long 串；其余 String trim）且 version 参数被忽略；否则 version 空白 → **v1.0.1**。
 * config：数组（元素须对象）/ 对象（值须对象，键→sort）/ JSON 字符串（解析后同上）；缺失/null/其他 → 400「config 须为合法 JSON」；空数组/空对象 → 清空该页面全部既有配置。
 * 副作用（事务）：UPDATE/INSERT wechat_weapp_setting + 同步默认语言分表 + **删除未出现的既有行及其语言分表行**。
 */
@Schema(name = "WechatWxaPageParamsSettingAllBody")
public class WechatWxaPageParamsSettingAllBodyDoc {

	@Schema(description = "模板 key（pc/h5/app 直通；否则须模板存在，400「小程序模板不存在」）", requiredMode = Schema.RequiredMode.REQUIRED, example = "yykweishop")
	public String template_name;

	@Schema(description = "页面名（null/空白 → index）", example = "index")
	public String page_name;

	@Schema(description = "店铺分销ID（truthy 时 version=shop_+后缀并忽略 version 参数；falsy：null/false/0/空串/字符串0）", example = "0")
	public Object distributor_id;

	@Schema(description = "配置版本（仅 distributor_id falsy 时生效；空白 → v1.0.1）", example = "v1.0.1")
	public String version;

	@Schema(description = "页面配置全集（数组或对象或 JSON 字符串；元素/值须对象；空集合 → 清空该页面既有配置；缺失 → 400「config 须为合法 JSON」）", requiredMode = Schema.RequiredMode.REQUIRED)
	public java.util.List<WechatWxaPageParamsSettingAllRowDoc> config;
}
