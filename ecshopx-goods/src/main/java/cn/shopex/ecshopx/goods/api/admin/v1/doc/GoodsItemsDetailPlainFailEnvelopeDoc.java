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
 * 仅 OpenAPI 文档；管理端商品详情真实 HTTP 401/422 失败信封（标准 ApiResult，NON_NULL，无 data 键）。
 * 证据：goods admin ItemsController 类级与方法级均**无 @DingoResponse**（本方法），GlobalExceptionHandler 走默认分支：
 * 真实 401：UnauthorizedException「未登录」（JWT 属性缺失）；
 * 真实 422（Resource）：「商品详情数据不完整」（buildDetailPayload 任意异常被 getDetail try/catch 统一包装）；
 * @Activated(goods.items.detail) 失败亦走默认分支 → 真实 422 plain。
 * 注意：商品不存在/跨公司/item_id 校验失败均走 HTTP 200 形态（见 GoodsItemsDetailSuccessEnvelope），不走本信封。
 */
@Schema(
		name = "GoodsItemsDetailPlainFailEnvelope",
		description = "真实 HTTP 401/422 标准 ApiResult（无 data；本方法无 Dingo 包装）")
public class GoodsItemsDetailPlainFailEnvelopeDoc {

	@Schema(description = "与真实 HTTP 状态一致：401 未登录 / 422 详情数据不完整与 @Activated 失败", example = "422")
	public Integer code;

	@Schema(description = "错误文案（未登录 / 商品详情数据不完整 / 您没有操作权限【goods.items.detail】 / 未激活 /"
			+ " 未激活或者被禁止登入 / 权限信息有误 / 您没有权限管理此店铺 / 帐号没有绑定角色，请联系管理员添加）", example = "商品详情数据不完整")
	public String msg;
}