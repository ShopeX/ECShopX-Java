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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；注册引导营销配置 all 分支占位行（RegisterPromotionsConfigReadService.placeholderRowMap，恒 7 键，**无 register_jump_path**）。
 * general/membercard 无 DB 行时补占位：id/company_id/register_type/ad_title/ad_pic 恒 ""，is_open 恒 "false"，promotions_value 恒 []。
 */
@Schema(name = "PromotionsRegisterConfigPlaceholderRow")
public class PromotionsRegisterConfigPlaceholderRowDoc {

	@Schema(description = "恒空串（占位）", example = "")
	public String ad_pic;

	@Schema(description = "恒空串（占位）", example = "")
	public String ad_title;

	@Schema(description = "恒空串（占位）", example = "")
	public String company_id;

	@Schema(description = "恒空串（占位）", example = "")
	public String id;

	@Schema(description = "恒 \"false\"（占位）", example = "false")
	public String is_open;

	@Schema(description = "恒 []（占位）")
	public java.util.List<Object> promotions_value;

	@Schema(description = "恒空串（占位）", example = "")
	public String register_type;
}
