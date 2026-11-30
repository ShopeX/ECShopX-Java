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
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；获取单个微信门店详情业务失败信封（HTTP 仍 200）。
 * 证据：{@code ShopsController.getWxShopsDetail}（:291-320）与
 * {@code WxShopsDetailService.getWxShopsDetail}（:113-114）：
 * ResourceException 经 {@code CompanysAdminV1ExceptionAdvice} 写出
 * {@code {"data":{message,status_code=422[,errors]}}}。
 * errors 仅路径校验三形态：wx_shop_id → [validation.required]（空白）/
 * [validation.integer]（非整数）/ [validation.min.numeric]（&lt;1）。
 * 注意：JWT shop_ids 白名单拦截走成功 data=[]，不在此信封。
 */
@Schema(
		name = "CompanysWxShopsDetailGetBizFailEnvelope",
		description = "获取门店详情业务失败（HTTP 200，data.status_code=422，可选 errors）")
public class CompanysWxShopsDetailGetBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsDetailGetBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsDetailGetBizFailData")
	public static class CompanysWxShopsDetailGetBizFailDataDoc {

		@Schema(
				description =
						"错误文案：获取门店详情出错. / 获取门店信息有误，请确认您的门店的ID. /"
								+ " resource_id={rid}的资源包不存在！",
				example = "获取门店详情出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（仅路径校验失败时出现）：wx_shop_id → [validation.required]"
						+ " / [validation.integer] / [validation.min.numeric]",
				example = "{\"wx_shop_id\":[\"validation.integer\"]}")
		public Map<String, List<String>> errors;
	}
}