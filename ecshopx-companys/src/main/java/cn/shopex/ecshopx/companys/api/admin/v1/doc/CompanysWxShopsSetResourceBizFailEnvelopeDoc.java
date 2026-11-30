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

package cn.shopex.ecshopx.companys.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；激活门店业务失败信封（HTTP 仍 200）。
 * 证据：{@code parsePositiveWxShopIdOrThrow}/{@code parsePositiveResourceIdOrThrow}
 * （BadRequestException 嵌入 411）、{@code WxShopsSetResourceService.setShopResource}
 * （ResourceException 缺省 422；白名单 ForbiddenException 经 handleForbidden + @DingoResponse →
 * HTTP 200 {data:{message,status_code:403}}）。
 */
@Schema(
		name = "CompanysWxShopsSetResourceBizFailEnvelope",
		description = "激活门店业务失败（HTTP 200，data.status_code=411/422/403）")
public class CompanysWxShopsSetResourceBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsSetResourceBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsSetResourceBizFailData")
	public static class CompanysWxShopsSetResourceBizFailDataDoc {

		@Schema(
				description =
						"错误文案：门店必选！ / 资源包必选 / 需要更新的门店不存在 / 资源包不在 /"
								+ " resource_id为{rid}的资源包不存在 / resource_id为{rid}的资源包店铺限制已达上限 /"
								+ " 您没有此项操作权限",
				example = "资源包必选")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：411 wx_shop_id/resource_id 缺失・无效 /"
						+ " 422 门店・资源包不存在・余量上限 / 403 JWT shop_ids 白名单越权",
				example = "411")
		public Integer status_code;
	}
}