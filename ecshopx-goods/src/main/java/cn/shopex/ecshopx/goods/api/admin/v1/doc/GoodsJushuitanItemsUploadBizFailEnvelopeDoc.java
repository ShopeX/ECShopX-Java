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
 * 仅 OpenAPI 文档；聚水潭上传商品业务失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于类级 @DingoResponse 的 GlobalExceptionHandler 分支）处理 ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code}}（无真实 400/422）。
 * 本端点唯一业务失败文案：店铺没有绑定聚水潭ERP门店（distributor_id>0 且店铺不存在或 jst_shop_id 空/≤0）。
 * company_id 缺失走 UnauthorizedException → 真实 401 包装（见 401），不走此形态。不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "GoodsJushuitanItemsUploadBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsJushuitanItemsUploadBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsJushuitanItemsUploadBizFailDataDoc data;

	@Schema(name = "GoodsJushuitanItemsUploadBizFailData")
	public static class GoodsJushuitanItemsUploadBizFailDataDoc {

		@Schema(description = "错误文案：店铺没有绑定聚水潭ERP门店", example = "店铺没有绑定聚水潭ERP门店")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}