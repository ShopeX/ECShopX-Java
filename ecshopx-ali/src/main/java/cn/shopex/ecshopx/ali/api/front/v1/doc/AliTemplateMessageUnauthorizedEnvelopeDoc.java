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
 * 仅 OpenAPI 文档；真实 HTTP 401 标准 ApiResult（类级无 Dingo 注解，原文透传）：
 * FrontNoAuth 拦截器匿名解析失败 或 方法内 H5_COMPANY_ID 属性非 Integer → {code:401,msg:无权访问该API,非法访问！}。
 */
@Schema(name = "AliTemplateMessageUnauthorizedEnvelope")
public class AliTemplateMessageUnauthorizedEnvelopeDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（原文）", example = "无权访问该API,非法访问！")
	public String msg;
}
