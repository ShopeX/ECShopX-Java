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
 * 仅 OpenAPI 文档；上传小程序码 base64 参数/业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "WechatWxaCodeunlimitBizFailData")
public class WechatWxaCodeunlimitBizFailDataDoc {

	@Schema(description = "错误文案：登录上下文无效 / 需显式 wxaAppId 或 JWT authorizer_appid（均空）/ 查询参数编码无效 / 小程序 AppId 无效 / 小程序码 page 无效 / 小程序码 scene 无效 / 小程序页面尚未发布或未通过审核（微信 41030）/ {微信errmsg} / 获取小程序码失败：响应为空", example = "小程序页面尚未发布或未通过审核")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
