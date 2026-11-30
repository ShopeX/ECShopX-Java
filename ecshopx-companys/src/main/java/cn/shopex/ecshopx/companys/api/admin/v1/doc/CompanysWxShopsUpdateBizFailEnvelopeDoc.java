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
 * 仅 OpenAPI 文档；更新微信门店业务失败信封（HTTP 仍 200）。
 * 证据：{@code ShopsController.parsePositiveWxShopIdOrThrow}（:668-686，BadRequestException 嵌入 411）、
 * {@code WxShopsUpdateService.updateWxShops}（BadRequest/ResourceException 嵌入缺省 422）、
 * 白名单 {@code ForbiddenException}（:76）经 {@code GlobalExceptionHandler.handleForbidden}
 * + @DingoResponse → dingoStyleError → HTTP 200 {data:{message,status_code:403}}。
 * status_code：411 门店必选！/ 422 参数校验与业务失败 / 403 白名单越权。
 */
@Schema(
		name = "CompanysWxShopsUpdateBizFailEnvelope",
		description = "更新微信门店业务失败（HTTP 200，data.status_code=411/422/403）")
public class CompanysWxShopsUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsUpdateBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsUpdateBizFailData")
	public static class CompanysWxShopsUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案：门店必选！ / 请填写门店名称 / 请填写门店经纬度 / 请上传门店图片 /"
								+ " 门店图片必填且要微信返回的正确图片地址. / 请填写客服电话 / 客服电话格式错误 /"
								+ " 请选择营业时间 / 请选择经营资质主体 / 请填写经营资质名称 / 经营资质名称长度超过限制 /"
								+ " 经营资质证件号长度超过限制 / 请上传相关证明材料 / 资源包ID格式错误 / 参数类型错误 /"
								+ " Invalid status / Invalid api param is_direct_store / 需要更新的门店不存在 /"
								+ " 请确认您的门店信息后再提交. / resource_id={rid}的资源包不可用！ / 您没有此项操作权限",
				example = "请填写门店名称")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：411 路径门店 id 缺失/无效 / 422 参数校验・业务失败 /"
						+ " 403 JWT shop_ids 白名单越权",
				example = "422")
		public Integer status_code;
	}
}