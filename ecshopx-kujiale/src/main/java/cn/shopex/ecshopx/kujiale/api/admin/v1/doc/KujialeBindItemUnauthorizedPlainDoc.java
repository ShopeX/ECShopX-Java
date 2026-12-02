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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定设计师作品与商品方法内未登录失败（**真实 HTTP 401**，标准 ApiResult 无 data）。
 * 证据：readCompanyIdForDesignerWorks JWT 属性非 Map → UnauthorizedException「未登录」；
 * 类级 @DingoResponse unauthorized 缺省 false → GlobalExceptionHandler.handleUnauthorized
 * 不走兼容包装，返回真实 401 ApiResult.fail(401,msg)（原文案透出；无 401001 包装形态）。
 */
@Schema(name = "KujialeBindItemUnauthorizedPlain", description = "方法内未登录（真实 HTTP 401，标准 ApiResult 无 data）")
public class KujialeBindItemUnauthorizedPlainDoc {

	@Schema(description = "业务码，固定 401", example = "401")
	public Integer code;

	@Schema(description = "错误文案，固定：未登录", example = "未登录")
	public String msg;
}