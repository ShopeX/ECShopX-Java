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
 * 仅 OpenAPI 文档；尝试发布参数/微信查询失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 */
@Schema(name = "WechatWxaTryReleaseBizFailData")
public class WechatWxaTryReleaseBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效（JWT company_id 缺失/非数字）/ wxaAppId 不能为空 / 模板参数格式错误（templateOptions query 提供或 body 非 Map/List）/ 微信接口错误（getlatestauditstatus errcode>0 且无 errmsg；否则 errmsg 原文）/ 微信接口请求失败（非 WxError 异常）", example = "wxaAppId 不能为空")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
