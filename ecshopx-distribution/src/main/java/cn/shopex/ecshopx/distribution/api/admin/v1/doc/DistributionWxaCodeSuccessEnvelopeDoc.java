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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取店铺小程序码成功信封（**标准 ApiResult**，{@code ApiResult.ok(data)}，
 * DistributorController:1514）。data 恒 3 键（DistributorWxaCodeOrchestrator.buildWxaCodePayload:76-80）：
 * base64Image（data:image/jpg;base64, 前缀 + 微信 unlimited 二维码字节 Base64）、tempname（template_name trim，缺省 ""）、
 * url（第二次取码上传 Espier 图片服务所得 URL；上传失败兜底 ""）。
 * 副作用：调用微信 getwxacodeunlimit 两次 + 图片上传（第三方）。@Activated(routeAlias="distributor.wxacode")。
 */
@Schema(name = "DistributionWxaCodeSuccessEnvelope")
public class DistributionWxaCodeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "小程序码数据（恒 3 键）")
	public DistributionWxaCodeDataDoc data;

	@Schema(name = "DistributionWxaCodeData")
	public static class DistributionWxaCodeDataDoc {

		@Schema(
				description = "小程序码图片 Base64（data:image/jpg;base64, 前缀）",
				example = "data:image/jpg;base64,/9j/4AAQSkZJRgABAQAAAQABAAD")
		public String base64Image;

		@Schema(description = "小程序模板名（template_name trim；缺省 \"\"）", example = "yykweishop")
		public String tempname;

		@Schema(description = "上传后的图片 URL（上传失败兜底 \"\"）", example = "https://cdn.example.com/wxacode.jpg")
		public String url;
	}
}