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


package cn.shopex.ecshopx.ali.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；FrontNoAuth 拦截器匿名 company_id 解析失败 → 真实 HTTP 401：
 * 类级 @DingoResponse **未开 unauthorized** → 标准 ApiResult {code:401,msg:无权访问该API,非法访问！}（原文透传）。
 * 触发：无有效 Bearer JWT 且 appid 查不到公司 / 无固定公司配置且 query company_id 无效且 Origin 域名解析失败。有效 JWT 直接放行（无效 JWT 静默降级匿名）。
 */
@Schema(name = "AliFrontNoAuthUnauthorizedEnvelope")
public class AliFrontNoAuthUnauthorizedEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（异常原文）", example = "无权访问该API,非法访问！")
	public String msg;
}
