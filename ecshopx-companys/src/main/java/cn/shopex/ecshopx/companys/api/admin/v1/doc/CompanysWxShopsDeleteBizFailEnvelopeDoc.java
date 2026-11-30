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
 * 仅 OpenAPI 文档；删除微信门店业务失败信封（HTTP 仍 200；成功为 HTTP 204 无体）。
 * 证据：{@code ShopsController.deleteWxShops}（:309-328）与
 * {@code WxShopsDeleteService.deleteWxShops}/{@code deleteLocalAfterWechat}（:61-147）：
 * ResourceException/BadRequestException 经 {@code CompanysAdminV1ExceptionAdvice} 写出
 * {@code {"data":{message,status_code[,errors][,code]}}}。
 * status_code：422（缺省嵌入码：路径校验/不存在/越公司/poiId 空/微信 delStore 失败/资源包不存在/配额上限）；
 * 400（BadRequestException 嵌入 400：未绑定公众号或小程序）；
 * 500 + code=400500（JWT shop_ids 白名单越权，ResourceException(msg,500,400500)，
 * **与 check-superadmin-permission 开关无关**）。
 * errors 仅路径校验两形态：wx_shop_id → [validation.integer]（非整数）/ [validation.min.numeric]（&lt;1）。
 */
@Schema(
		name = "CompanysWxShopsDeleteBizFailEnvelope",
		description = "删除微信门店业务失败（HTTP 200，data.status_code=422/400/500，可选 errors/code）")
public class CompanysWxShopsDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsDeleteBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsDeleteBizFailData")
	public static class CompanysWxShopsDeleteBizFailDataDoc {

		@Schema(
				description =
						"错误文案：删除门店出错. / wx_shop_id={id}的微信店铺不存在 /"
								+ " 删除门店信息有误，请确认您的门店再删除. / 当前账号未绑定公众号或小程序，请先授权绑定 /"
								+ " 删除微信门店失败. / 要更新的资源包不存在 / resource_id为{rid}的资源包店铺限制已达上限 /"
								+ " 您没有此项操作权限",
				example = "删除门店出错.")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：422 业务失败/路径校验 / 400 未绑定授权 / 500 白名单越权（伴 code=400500）",
				example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（仅路径校验失败时出现）：wx_shop_id → [validation.integer]（非整数）"
						+ " / [validation.min.numeric]（小于 1）",
				example = "{\"wx_shop_id\":[\"validation.integer\"]}")
		public Map<String, List<String>> errors;

		@Schema(description = "业务码（仅白名单越权时出现，固定 400500）", example = "400500")
		public Integer code;
	}
}