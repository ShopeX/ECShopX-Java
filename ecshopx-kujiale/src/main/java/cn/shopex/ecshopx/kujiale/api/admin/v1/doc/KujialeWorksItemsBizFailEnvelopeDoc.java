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
 * 仅 OpenAPI 文档；查询关联了 design 的商品列表业务失败包装信封（**HTTP 仍 200**）。
 * 证据：类级 @DingoResponse(resource=DINGO_FIXED) → GlobalExceptionHandler.handleResourceByAnnotation
 * 固定 dingoStyleError(msg,422)——**不读嵌入码**：@Activated(kujiale.designer.works.items) 中间件抛出的
 * 500+业务码（400002/42014/400500）在此控制器被压平为 status_code=422 且无 code 键；
 * 分页校验 fieldErrors（validation.integer/min.numeric/max.numeric）构造但未随异常携带 → 无 errors 键。
 * 文案：422 Unprocessable Content（page/pageSize 非整数或越界）/ 无法获取公司ID（JWT company_id 非法）/
 * 您没有操作权限【kujiale.designer.works.items】/ 未激活 / 未激活或者被禁止登入 / 权限信息有误 /
 * 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加。
 */
@Schema(
		name = "KujialeWorksItemsBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code 固定 422；DINGO_FIXED 压平 Activated 嵌入码；无 code/errors 键）")
public class KujialeWorksItemsBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KujialeWorksItemsBizFailDataDoc data;

	@Schema(name = "KujialeWorksItemsBizFailData")
	public static class KujialeWorksItemsBizFailDataDoc {

		@Schema(
				description =
						"错误文案：422 Unprocessable Content / 无法获取公司ID / 您没有操作权限【kujiale.designer.works.items】 /"
								+ " 未激活 / 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加",
				example = "422 Unprocessable Content")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200；Activated 的 500 被 DINGO_FIXED 压平）", example = "422")
		public Integer status_code;
	}
}