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

package cn.shopex.ecshopx.kaquan.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 券包弹窗参数/数据失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：{@code UserDiscountController.showCardPackage}——receive_type 空白或非 template/grade/vip_grade
 * → ResourceException「显示类型必传」；{@code PackageReceivesShowCardPackageService}——明细券模板缺失
 * → ResourceException「卡券数据异常，请稍后重试」。
 * 会话/company 缺陷走 UnauthorizedException → 真实 401（见 401 响应，区别其他端点嵌入 422）。
 */
@Schema(
		name = "KaquanFrontShowPackageBizFailEnvelope",
		description = "券包弹窗失败包装信封（HTTP 200，data.status_code=422）")
public class KaquanFrontShowPackageBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public KaquanFrontShowPackageBizFailDataDoc data;

	@Schema(name = "KaquanFrontShowPackageBizFailData")
	public static class KaquanFrontShowPackageBizFailDataDoc {

		@Schema(description = "错误文案（显示类型必传 / 卡券数据异常，请稍后重试）", example = "显示类型必传")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}