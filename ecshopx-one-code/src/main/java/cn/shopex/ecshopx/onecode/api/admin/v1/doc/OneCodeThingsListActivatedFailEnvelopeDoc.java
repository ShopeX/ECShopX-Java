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

package cn.shopex.ecshopx.onecode.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；@Activated(routeAlias="onecode.things.lists") 中间件失败信封（**真实 HTTP 422 标准 ApiResult**）：
 * {@code ActivatedInterceptor}（HandlerInterceptor，BEST_MATCHING_HANDLER 已设置）抛带嵌入码的 ResourceException（500 + 业务码），
 * {@code GlobalExceptionHandler.resolveDingoAnnotation} **方法级注解优先**——本方法 @DingoResponse resource=PLAIN →
 * PLAIN 分支 {@code ApiResult.fail(422, msg)}（NON_NULL，data 省略；**嵌入 500/业务码不透出**）。
 * 菜单权限文案「您没有操作权限【onecode.things.lists】」仅 common.check-superadmin-permission=true 时可能出现（缺省 false）。
 */
@Schema(
		name = "OneCodeThingsListActivatedFailEnvelope",
		description = "@Activated 激活/菜单权限失败（方法级 resource=PLAIN → 真实 HTTP 422 标准 ApiResult {code:422,msg}）")
public class OneCodeThingsListActivatedFailEnvelopeDoc {

	@Schema(description = "业务码，固定 422（PLAIN 分支；嵌入 500/业务码不透出）", example = "422")
	public Integer code;

	@Schema(
			description =
					"错误文案：您没有操作权限【onecode.things.lists】 / 未激活 / 未激活或者被禁止登入 /"
							+ " 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加",
			example = "未激活")
	public String msg;
}