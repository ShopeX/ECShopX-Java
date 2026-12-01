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

package cn.shopex.ecshopx.employeepurchase.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取企业小程序码成功信封（**标准 ApiResult**，{@code ApiResult.ok({base64Image})}，
 * EnterpriseController:899-900）。data 恒 1 键 base64Image（data:image/jpg;base64, 前缀的小程序码图片）。
 * 证据：{@code EnterpriseQrcodeService.getEnterpriseQrcode}（:101-104）getUnlimitedCodeBytes → Base64 → data.put("base64Image")。
 * 前置：企业存在（否则 422「未查询到员工企业信息」）+ 已绑定小程序（否则 422「没有绑定小程序」）。
 * 副作用：调用微信小程序码接口（第三方），无写库。@Activated(routeAlias="employeepurchase.enterprise.qrcode.get")。
 */
@Schema(name = "EnterpriseQrcodeSuccessEnvelope")
public class EnterpriseQrcodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "小程序码结果（恒 1 键）")
	public EnterpriseQrcodeDataDoc data;

	@Schema(name = "EnterpriseQrcodeData")
	public static class EnterpriseQrcodeDataDoc {

		@Schema(description = "小程序码图片（data:image/jpg;base64, 前缀的 Base64）", example = "data:image/jpg;base64,/9j/4AAQ...")
		public String base64Image;
	}
}