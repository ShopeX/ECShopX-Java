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
 * 仅 OpenAPI 文档；隐私指引设置参数/微信失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 * 微信业务失败：ResourceException(errmsg)（errcode 非 0；errmsg 缺席时「微信接口错误」）→ 嵌入 422，message 为微信原文。
 */
@Schema(name = "WechatWxaPrivacySetBizFailData")
public class WechatWxaPrivacySetBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效 / 缺少小程序 appid / owner_setting 不是合法 JSON / setting_list 不是合法 JSON / store_expire_timestamp 无效（整数≤0）/ store_expire_timestamp 格式无效（小数・true・数组・对象・无法解析串）/ 微信接口请求失败（WxErrorException 或响应非法 JSON）/ 微信 errmsg 原文（errcode 非 0，缺省「微信接口错误」）", example = "owner_setting 不是合法 JSON")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
