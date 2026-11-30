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
 * 仅 OpenAPI 文档；同步微信门店到本地业务失败信封（HTTP 仍 200；成功为 HTTP 204 无体）。
 * 证据：{@code ShopsController.syncWxShops}（:173-185，authorizer_appid 缺失 →
 * BadRequestException 嵌入 400）、{@code WxShopsSyncService}（:48-221）与
 * {@code WxMendianApiClient}（:49-77）：ResourceException 缺省 422。
 * 审核状态分支（checkMerchantAuditInfo:64-111）：0 未提交 / 2 审核中 / 3 审核失败(reason) /
 * 4 管理员拒绝(reason)；API 失败/errcode 非 0/data 缺失/status 不可解析 → 查询门店小程序失败.；
 * 图片列表序列化失败 → 门店数据序列化失败（:219）。
 */
@Schema(
		name = "CompanysWxShopsSyncBizFailEnvelope",
		description = "同步微信门店业务失败（HTTP 200，data.status_code=400/422）")
public class CompanysWxShopsSyncBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public CompanysWxShopsSyncBizFailDataDoc data;

	@Schema(name = "CompanysWxShopsSyncBizFailData")
	public static class CompanysWxShopsSyncBizFailDataDoc {

		@Schema(
				description =
						"错误文案：当前账号未绑定公众号或小程序，请先授权绑定 / 查询门店小程序失败. /"
								+ " 未提交门店小程序申请. / 门店小程序正在审核中，暂时不能做门店相关操作，请耐心等待. /"
								+ " 门店小程序审核失败，请检查原因，重新申请.(原因) / 管理员拒绝，请检查原因，重新申请.(原因) /"
								+ " 门店数据序列化失败",
				example = "查询门店小程序失败.")
		public String message;

		@Schema(
				description = "嵌入状态码（HTTP 仍 200）：400 JWT 未绑定 authorizer_appid / 422 审核状态・API 失败・序列化失败",
				example = "422")
		public Integer status_code;
	}
}