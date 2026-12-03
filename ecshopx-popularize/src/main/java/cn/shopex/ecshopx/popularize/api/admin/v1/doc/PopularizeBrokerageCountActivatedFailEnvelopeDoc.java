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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；@Activated(routeAlias="popularize.brokerage.count") 中间件失败信封（HTTP 仍 200）：
 * {@code ActivatedMiddlewareService} 抛带嵌入码的 ResourceException（500 + 业务码），
 * 方法级 resource=DINGO_FIXED 渲染 dingoStyleError(msg,422) **固定 422、忽略嵌入码与业务码**，
 * 故实际 data.status_code=422（无 code 键）——区别于其他 bundle 的 DINGO 渲染 500+code。
 * 经 {@code GlobalExceptionHandler}（popularize 无包级 Advice）写出 {@code {"data":{message,status_code:422}}}。
 */
@Schema(
		name = "PopularizeBrokerageCountActivatedFailEnvelope",
		description = "@Activated 激活/菜单权限失败（HTTP 200，DINGO_FIXED 固定 data.status_code=422，无 code）")
public class PopularizeBrokerageCountActivatedFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public PopularizeBrokerageCountActivatedFailDataDoc data;

	@Schema(name = "PopularizeBrokerageCountActivatedFailData")
	public static class PopularizeBrokerageCountActivatedFailDataDoc {

		@Schema(
				description =
						"错误文案：您没有操作权限【popularize.brokerage.count】 / 未激活 / 未激活或者被禁止登入 /"
								+ " 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加",
				example = "未激活")
		public String message;

		@Schema(description = "嵌入状态码（DINGO_FIXED 固定 422，忽略异常嵌入 500；无 code 键）", example = "422")
		public Integer status_code;
	}
}