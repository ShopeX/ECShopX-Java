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


package cn.shopex.ecshopx.workwechat.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；JsSDK 参数/配置/企微失败 data（message + status_code 422，无 code 键；HTTP 仍 200；类级 DINGO_422）。
 */
@Schema(name = "WorkWechatJsConfigBizFailData")
public class WorkWechatJsConfigBizFailDataDoc {

	@Schema(description = "错误文案：company_id 缺失或无效（JWT）/ 当前页面url必填 / 您还没有配置企业微信信息！/ 企业微信配置无效 / 未设置企业微信corpid / 未设置店务助手自建应用 / 店务助手自建应用AgentID必填 / 店务助手自建应用Secret必填 / 企业微信接口调用失败（gettoken・jsapi_ticket 异常统一文案）", example = "当前页面url必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
