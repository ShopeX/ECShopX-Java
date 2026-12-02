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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新会员卡设置请求体（{@code @FlexibleBody(required=false) Map}）。
 * 证据：{@code MemberCardController.setMemberCard} → {@code DiscountCardCreateRequestMergeService.merge}
 * （query/form 全量 + JSON body 非 null 键覆盖 + Activated 选店 distributor_id 最后写回）→
 * {@code MemberCardSetService.setMemberCard}：仅读取 brand_name/logo_url/title/color/code_type/background_pic_url 六键。
 * 前五键必填（缺失/null/空白 → BadRequest 拼接文案「商户名称必填，商户logo必传，会员卡名称必填，会员卡背景颜色必填，会员卡code类型必选」中缺失项，
 * 经 GlobalExceptionHandler DINGO_422 包装 HTTP 200 {data:{message,status_code:422}}，无 errors 键）；
 * background_pic_url 可选（null → 存 null）。company_id 取 JWT（主键，insert 或 update）。
 */
@Schema(
		name = "MemberCardSetBody",
		description =
				"更新会员卡设置入参（仅 6 键被读取；query/form 与 JSON body 合并，body 覆盖；"
						+ "brand_name/logo_url/title/color/code_type 必填）")
public class MemberCardSetBodyDoc {

	@Schema(description = "商户名称（必填非空；缺失 → 包装 422「商户名称必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "商户")
	public String brand_name;

	@Schema(description = "商户 logo（必填非空；缺失 → 包装 422「商户logo必传」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "https://cdn.example.com/logo.png")
	public String logo_url;

	@Schema(description = "会员卡名称（必填非空，最大 9 个汉字；缺失 → 包装 422「会员卡名称必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "会员卡")
	public String title;

	@Schema(description = "会员卡背景颜色值（必填非空；缺失 → 包装 422「会员卡背景颜色必填」）",
			requiredMode = Schema.RequiredMode.REQUIRED, example = "Color010")
	public String color;

	@Schema(
			description =
					"卡券码类型（必填非空；缺失 → 包装 422「会员卡code类型必选」）：CODE_TYPE_TEXT / CODE_TYPE_BARCODE / CODE_TYPE_QRCODE / "
							+ "CODE_TYPE_ONLY_QRCODE / CODE_TYPE_ONLY_BARCODE / CODE_TYPE_NONE",
			requiredMode = Schema.RequiredMode.REQUIRED,
			example = "CODE_TYPE_QRCODE")
	public String code_type;

	@Schema(description = "会员卡背景图（可选；null → 存 null，否则字符串化）", nullable = true,
			example = "https://cdn.example.com/bg.png")
	public String background_pic_url;
}