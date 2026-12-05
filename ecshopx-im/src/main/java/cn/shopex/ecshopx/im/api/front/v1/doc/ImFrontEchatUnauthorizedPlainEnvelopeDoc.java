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

package cn.shopex.ecshopx.im.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 获取一洽配置真实 HTTP 401 **plain** 信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：im front EChatController **无任何 @DingoResponse**（类/方法均无）——
 * FrontNoAuthInterceptor 匿名公司解析全失败 → writeUnauthorizedJson 走非 Dingo 分支 → {@code ApiResult.fail(401, "无权访问该API,非法访问！")}；
 * 方法内 company 属性非 Number/≤0 → UnauthorizedException 同文案 → GlobalExceptionHandler 无注解默认分支 → 同形态真实 401。
 * 与 hfpay front（unauthorized=true → Dingo 401001）不同，本端点 401 恒 plain。
 */
@Schema(
		name = "ImFrontEchatUnauthorizedPlainEnvelope",
		description = "真实 HTTP 401 标准 ApiResult（无 data；本控制器无 @DingoResponse）")
public class ImFrontEchatUnauthorizedPlainEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：401", example = "401")
	public Integer code;

	@Schema(description = "错误文案（公司解析失败固定文案）", example = "无权访问该API,非法访问！")
	public String msg;
}