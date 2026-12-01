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
 * 仅 OpenAPI 文档；商品审核真实 HTTP 400/401/403/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController **无类级 @DingoResponse**，GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」；
 * 真实 400（BadRequest）：「company_id 缺失或无效」/「operator_id 缺失或无效」/「operator_type 不能为空」；
 * 真实 403（Forbidden，gate 校验）：「未激活」/「未激活或者被禁止登入」/「权限信息有误」/「您没有权限管理此店铺」/
 * 「您没有此操作的权限」/「帐号没有绑定角色，请联系管理员添加」；
 * 真实 422：@Activated(goods.items.audit) 失败的 ResourceException（嵌入 500+业务码不体现，msg 如「您没有操作权限【goods.items.audit】」/「未激活」）。
 */
@Schema(
		name = "GoodsItemsAuditPlainFailEnvelope",
		description = "真实 HTTP 400/401/403/422 标准 ApiResult（无 data；本 Controller 无 Dingo 包装）")
public class GoodsItemsAuditPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：400 参数 / 401 未登录 / 403 激活与权限 / 422 @Activated 失败", example = "403")
	public Integer code;

	@Schema(
			description = "错误文案（company_id 缺失或无效 / operator_id 缺失或无效 / operator_type 不能为空 / 未登录 /"
					+ " 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 您没有此操作的权限 /"
					+ " 帐号没有绑定角色，请联系管理员添加 / 您没有操作权限【goods.items.audit】 等）",
			example = "您没有此操作的权限")
	public String msg;
}