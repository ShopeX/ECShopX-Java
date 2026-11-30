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
 * 仅 OpenAPI 文档；设置门店状态业务失败信封（HTTP 仍 200）。
 * 证据：{@code WxShopsSetShopStatusService.setShopStatus}：
 * 白名单越权 ResourceException("您没有此项操作权限",500,400500)（:52，**无开关条件**，
 * 与更新/默认/激活接口的 ForbiddenException 403 不同）；
 * wx_shop_id 校验 BadRequestException 嵌入 411（:175-189）；
 * 门店不存在/归属不一致 ResourceException 缺省 422（:62/:65）。
 */
@Schema(
		name = "CompanysWxShopsSetShopStatusBizFailEnvelope",
		description = "设置门店状态业务失败（HTTP 200，data.status_code=411/422/500，500 伴 code=400500）")
public class CompanysWxShopsSetShopStatusBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsSetShopStatusBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsSetShopStatusBizFailData")
	public static class CompanysWxShopsSetShopStatusBizFailDataDoc {

		@Schema(
				description = "错误文案：门店必选！ / wx_shop_id={id}的门店不存在 / 请确认您的门店信息后再提交. /"
						+ " 您没有此项操作权限",
				example = "门店必选！")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：411 wx_shop_id 缺失/无效 / 422 门店不存在・归属不一致 /"
						+ " 500 JWT shop_ids 白名单越权（伴 code=400500）",
				example = "411")
		public Integer status_code;

		@Schema(description = "业务码（仅白名单越权时出现，固定 400500）", example = "400500")
		public Integer code;
	}
}