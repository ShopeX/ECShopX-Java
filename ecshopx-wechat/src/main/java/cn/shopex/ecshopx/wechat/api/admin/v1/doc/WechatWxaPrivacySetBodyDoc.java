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
 * 仅 OpenAPI 文档；隐私指引设置请求体（@FlexibleBody(required=false) Map；三键均 query 优先、body 非 null 值覆盖）。
 * wxaAppId：业务必填（null/空白 → 422「缺少小程序 appid」）；trim 后校验本公司绑定（未绑定 → code=400001+status_code=400）。
 * owner_setting/setting_list：body Map/List → 序列化为 JSON 串，其他类型 String 化；空白 → 空对象；非法 JSON → 422「owner_setting/setting_list 不是合法 JSON」（service 二次校验）。
 * 副作用：POST 微信 OPEN_SET_PRIVACY_SETTING（owner_setting+setting_list）；errcode 非 0 → ResourceException(errmsg，缺省「微信接口错误」) → 嵌入 422。无本地写库。
 */
@Schema(name = "WechatWxaPrivacySetBody")
public class WechatWxaPrivacySetBodyDoc {

	@Schema(description = "小程序 appid（业务必填；trim 后校验本公司绑定）", requiredMode = Schema.RequiredMode.REQUIRED, example = "wx1234567890abcdef")
	public String wxaAppId;

	@Schema(description = "隐私收集方设置（对象或等价 JSON 字符串；空白 → 空对象；store_expire_timestamp 有归一化）")
	public WechatWxaPrivacySetOwnerSettingDoc owner_setting;

	@Schema(description = "隐私收集项列表（JSON 数组/对象或等价字符串；元素结构微信定义，原样透传；空白 → 空对象）", example = "[]")
	public java.util.List<Object> setting_list;
}
