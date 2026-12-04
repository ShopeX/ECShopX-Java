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
 * 仅 OpenAPI 文档；访问留存参数/配置失败 data（message + status_code 422，无 code 键；HTTP 仍 200；方法级 DINGO_422）。
 */
@Schema(name = "WechatWxaStatsRetainBizFailData")
public class WechatWxaStatsRetainBizFailDataDoc {

	@Schema(description = "错误文案：wxappid 必填（falsy）/ 时间间隔不符合要求！（queryType 枚举外）/ 微信开放平台组件配置不完整 / 微信开放平台 component_verify_ticket 未配置或未同步 / 小程序直连密钥未配置 / 微信 errorMsg 原文（token 获取 WxErrorException，缺省「微信接口调用失败」）/ 微信接口请求失败（datacube 非 WxError 异常）", example = "wxappid 必填")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
