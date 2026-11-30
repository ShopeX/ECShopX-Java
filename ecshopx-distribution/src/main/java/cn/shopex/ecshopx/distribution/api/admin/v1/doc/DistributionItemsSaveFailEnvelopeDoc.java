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

package cn.shopex.ecshopx.distribution.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加店铺关联商品参数校验失败信封（**标准 ApiResult 包装**，{@code wxaCodeDingoStyle}，
 * DistributorController:599-604/1956-1957）。HTTP 200，{code:200, msg:success, data:{message, status_code:422}}。
 * 触发：validate/validateBeforeSave 抛 ResourceException 被控制器捕获 —— 参数 distributor_ids/item_ids 不能为空 /
 * 参数 distributor_ids/item_ids 格式无效，需为数组或 _all / 帐号没有绑定角色，请联系管理员添加（路由）。
 * 注意区别于普通 Dingo 失败信封（{@code CompanysBizFailEnvelope}，无 code/msg 外层）——ForbiddenException/BadRequestException 走后者。
 */
@Schema(
		name = "DistributionItemsSaveFailEnvelope",
		description = "添加关联商品参数校验失败（ApiResult 包装，data.status_code=422）")
public class DistributionItemsSaveFailEnvelopeDoc {

	@Schema(description = "业务码，固定 200（HTTP 亦 200）", example = "200")
	public Integer code;

	@Schema(description = "提示文案，固定 success", example = "success")
	public String msg;

	@Schema(description = "错误详情")
	public DistributionItemsSaveFailDataDoc data;

	@Schema(name = "DistributionItemsSaveFailData")
	public static class DistributionItemsSaveFailDataDoc {

		@Schema(description = "错误文案（参数 distributor_ids/item_ids 不能为空 / 格式无效，需为数组或 _all 等）", example = "参数 distributor_ids 不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422", example = "422")
		public Integer status_code;
	}
}