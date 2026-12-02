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
 * 仅 OpenAPI 文档；获取会员卡信息成功信封（标准 ApiResult，MemberCardController.getMemberCard）。
 * data 为 {@code MemberCardSetService.toResponseMap}（membercard 表按 company_id 主键查询）9 固定键；
 * **未配置（查无行）时 data={}（仍成功 200）**。只读，无副作用。
 */
@Schema(name = "MemberCardGetSuccessEnvelope")
public class MemberCardGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "会员卡信息（未配置时为空对象 {}）")
	public MemberCardGetDataDoc data;

	@Schema(name = "MemberCardGetData")
	public static class MemberCardGetDataDoc {

		@Schema(description = "公司 ID（主键，取 JWT）", example = "38")
		public Long company_id;

		@Schema(description = "商户名称", example = "商户")
		public String brand_name;

		@Schema(description = "商户 logo", example = "https://cdn.example.com/logo.png")
		public String logo_url;

		@Schema(description = "会员卡名称（最大 9 个汉字）", example = "会员卡")
		public String title;

		@Schema(description = "会员卡背景颜色值", example = "Color010")
		public String color;

		@Schema(
				description =
						"卡券码类型：CODE_TYPE_TEXT / CODE_TYPE_BARCODE / CODE_TYPE_QRCODE / CODE_TYPE_ONLY_QRCODE / "
								+ "CODE_TYPE_ONLY_BARCODE / CODE_TYPE_NONE",
				example = "CODE_TYPE_QRCODE")
		public String code_type;

		@Schema(description = "会员卡背景图（可为 null）", nullable = true)
		public String background_pic_url;

		@Schema(description = "创建时间（epoch 秒）", example = "1780848000")
		public Integer created;

		@Schema(description = "更新时间（epoch 秒）", example = "1780848000")
		public Integer updated;
	}
}