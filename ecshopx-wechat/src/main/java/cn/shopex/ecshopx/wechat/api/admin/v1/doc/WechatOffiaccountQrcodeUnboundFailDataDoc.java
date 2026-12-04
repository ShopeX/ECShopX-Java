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
 * 仅 OpenAPI 文档；公众号永久二维码「未绑定」失败 data（message + **code 400001** + status_code 400；HTTP 仍 200）。
 * isAuthorizerAppidBoundToCompany：appid 非空但本公司无 bind+未删除行 → ResourceException(msg,400,400001)。
 */
@Schema(name = "WechatOffiaccountQrcodeUnboundFailData")
public class WechatOffiaccountQrcodeUnboundFailDataDoc {

	@Schema(description = "错误文案，固定（原文为小程序措辞）", example = "小程序未绑定，请重新绑定")
	public String message;

	@Schema(description = "业务码，固定 400001", example = "400001")
	public Integer code;

	@Schema(description = "嵌入状态码，固定 400（HTTP 仍为 200）", example = "400")
	public Integer status_code;
}
