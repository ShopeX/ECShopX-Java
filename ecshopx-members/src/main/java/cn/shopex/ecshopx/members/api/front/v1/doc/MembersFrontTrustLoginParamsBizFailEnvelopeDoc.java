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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 信任登录参数业务失败信封（**HTTP 仍 200**，MembersFrontV1ExceptionAdvice：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键）。
 * 固定文案（证据 TrustLoginParamsService / OpenPlatformWoaFacade / SocialTrustLoginService / AdminTrustLoginListService）：
 * 该登录方式未开启（touch social 配置空或 status 非真）；缺少 H5 域名配置（common.h5_base_url 空）；
 * 公众号信息有误！（touch weixin 授权方与直连配置均缺失）；信任登录配置初始化失败（配置序列化失败）。
 * 鉴权面公开：拦截器/company_id 三级回退失败 → 真实 401。
 */
@Schema(
		name = "MembersFrontTrustLoginParamsBizFailEnvelope",
		description = "信任登录参数业务失败信封（HTTP 200，data.status_code=422）")
public class MembersFrontTrustLoginParamsBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontTrustLoginParamsBizFailDataDoc data;

	@Schema(name = "MembersFrontTrustLoginParamsBizFailData")
	public static class MembersFrontTrustLoginParamsBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举 4 条）", example = "该登录方式未开启")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
