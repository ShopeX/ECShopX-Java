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
 * 仅 OpenAPI 文档；提交审核前置校验失败 data（message + status_code 400，无 code 键；HTTP 仍 200；BadRequest(msg,400)）。
 */
@Schema(name = "WechatWxaSubmitReviewCheckFailData")
public class WechatWxaSubmitReviewCheckFailDataDoc {

	@Schema(description = "错误文案：授权小程序已绑定其他模版，请换一个重试（weapp 行 template_name 与本次不一致）/ 当前小程序未绑定开放平台，请到微信->开放平台开通（open-third=true 且绑定检查失败后 openCreate 异常）", example = "授权小程序已绑定其他模版，请换一个重试")
	public String message;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
