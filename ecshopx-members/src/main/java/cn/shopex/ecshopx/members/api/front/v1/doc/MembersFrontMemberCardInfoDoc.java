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

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员卡设置（MemberCardSetService.getMemberCard → toResponseMap 9 键；无配置 → {}）。
 */
@Schema(name = "MembersFrontMemberCardInfo", description = "会员卡设置 9 键")
public class MembersFrontMemberCardInfoDoc {

	@Schema(description = "company_id（member_card 表值）", nullable = true)
	public Long company_id;

	@Schema(description = "brand_name（member_card 表值）", nullable = true)
	public String brand_name;

	@Schema(description = "logo_url（member_card 表值）", nullable = true)
	public String logo_url;

	@Schema(description = "title（member_card 表值）", nullable = true)
	public String title;

	@Schema(description = "color（member_card 表值）", nullable = true)
	public String color;

	@Schema(description = "code_type（member_card 表值）", nullable = true)
	public String code_type;

	@Schema(description = "background_pic_url（member_card 表值）", nullable = true)
	public String background_pic_url;

	@Schema(description = "created（member_card 表值）", nullable = true)
	public Integer created;

	@Schema(description = "updated（member_card 表值）", nullable = true)
	public Integer updated;
}
