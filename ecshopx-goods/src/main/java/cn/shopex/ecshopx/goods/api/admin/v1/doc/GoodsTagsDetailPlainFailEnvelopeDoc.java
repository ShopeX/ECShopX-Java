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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；商品标签详情真实 HTTP 401 plain 信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsTagsController 类级与方法级均**无 @DingoResponse**，
 * 方法内 Operator JWT 属性缺失 → UnauthorizedException「未登录」→ GlobalExceptionHandler 默认 unauthorized 分支
 * → 真实 401 {code:401,msg:"未登录"}（BadRequest/Resource 另经 GoodsAdminV1ExceptionAdvice 包装 200，不走此形态）。
 */
@Schema(
		name = "GoodsTagsDetailPlainFailEnvelope",
		description = "真实 HTTP 401 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsTagsDetailPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：401 未登录", example = "401")
	public Integer code;

	@Schema(description = "错误文案（UnauthorizedException 原文案）", example = "未登录")
	public String msg;
}