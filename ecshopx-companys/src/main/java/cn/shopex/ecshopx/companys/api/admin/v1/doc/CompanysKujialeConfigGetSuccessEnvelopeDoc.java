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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；酷家乐路由配置查询成功响应（**裸 ResponseEntity 体，非 ApiResult code/msg 信封**）：
 * {@code ResponseEntity.ok({success:true, data:KujialeConfigRedisService.readConfig(companyId)})}。
 * data 恒 2 键（appKey/appSecret）；存储节点非文本/null/缺键归空串；
 * 无值/空白/解析或 Redis 异常均静默归 {appKey:"",appSecret:""}。
 */
@Schema(name = "CompanysKujialeConfigGetSuccessEnvelope")
public class CompanysKujialeConfigGetSuccessEnvelopeDoc {

	@Schema(description = "成功标记（恒布尔 true；本端点无 ApiResult code/msg 外层）", example = "true")
	public Boolean success;

	@Schema(description = "酷家乐应用凭据（恒 2 键；appSecret 明文原样返回，不脱敏）")
	public CompanysKujialeConfigGetDataDoc data;

	@Schema(name = "CompanysKujialeConfigGetData")
	public static class CompanysKujialeConfigGetDataDoc {

		@Schema(
				description = "酷家乐 appKey（存储 JSON 的 appKey 文本节点；非文本/null/缺键/无值/异常归空串）",
				example = "3001234567")
		public String appKey;

		@Schema(
				description = "酷家乐 appSecret（明文原样返回；非文本/null/缺键/无值/异常归空串）",
				example = "9f8e7d6c5b4a3210")
		public String appSecret;
	}
}