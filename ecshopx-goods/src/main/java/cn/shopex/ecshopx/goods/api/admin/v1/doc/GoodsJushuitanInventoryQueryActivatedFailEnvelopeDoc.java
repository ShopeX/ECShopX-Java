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
 * 仅 OpenAPI 文档；@Activated(routeAlias="goods.jushuitan.inventory.query") 中间件失败信封（**HTTP 仍 200**）：
 * {@code ActivatedInterceptor} 不捕获异常，{@code ActivatedMiddlewareService} 抛带嵌入码的 ResourceException（500 + 业务码），
 * 经 {@code GoodsAdminV1ExceptionAdvice}（HIGHEST_PRECEDENCE）写出 {@code {"data":{message,status_code=500,code}}}。
 * 菜单权限码 400500 仅 common.check-superadmin-permission=true 时可能出现（缺省 false；
 * operator_type 为空或 admin 时跳过菜单校验）。staff 操作员 query distributor_id 越权亦走 400002「您没有权限管理此店铺」。
 * 本端点自身逻辑不抛 BadRequest/Resource，故无包装 422 形态。
 */
@Schema(
		name = "GoodsJushuitanInventoryQueryActivatedFailEnvelope",
		description = "@Activated 激活/菜单权限失败（HTTP 200，data.status_code=500 + data.code）")
public class GoodsJushuitanInventoryQueryActivatedFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsJushuitanInventoryQueryActivatedFailDataDoc data;

	@Schema(name = "GoodsJushuitanInventoryQueryActivatedFailData")
	public static class GoodsJushuitanInventoryQueryActivatedFailDataDoc {

		@Schema(
				description =
						"错误文案：您没有操作权限【goods.jushuitan.inventory.query】 / 未激活 / 未激活或者被禁止登入 /"
								+ " 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加",
				example = "未激活")
		public String message;

		@Schema(
				description = "业务码：400500 菜单权限（需开启 check-superadmin-permission）/ 400002 激活・店铺越权・权限信息 / 42014 未绑定角色",
				example = "400002")
		public Integer code;

		@Schema(description = "嵌入状态码，固定 500（HTTP 仍为 200）", example = "500")
		public Integer status_code;
	}
}