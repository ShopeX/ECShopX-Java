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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；测试短信业务/参数失败 data（message + status_code，无 code 键）。
 * status_code 三值：422（ResourceException 默认）/ 400（签名未设置嵌入、BadRequest 默认 DINGO_400）/ 403（ForbiddenException 网关失败）。
 */
@Schema(name = "PromotionsSmsSendTestBizFailData")
public class PromotionsSmsSendTestBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：短信模板名称必填・测试手机必填・模板内容必填・未知短信模板（422）/"
			+ " 签名未设置,不能发送短信（**400**）/ 手机号格式不正确,不能发送短信（**400**，逗号拆分后全空段）/"
			+ " 短信网关无有效响应（**403**，数云网关未配置或无响应）/ 短信发送失败（**403**，序列化失败或网关 code!=0 无 message）/"
			+ " {网关 message 透传}（**403**，code!=0 且 message 非空）",
			example = "签名未设置,不能发送短信")
	public String message;

	@Schema(description = "嵌入状态码：422（参数/未知模板）/ 400（签名未设置、手机号全空段）/ 403（网关失败族）；HTTP 仍为 200", example = "400")
	public Integer status_code;
}
