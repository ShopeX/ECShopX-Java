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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

/**
 * 仅 OpenAPI 文档；H5 会员卡等级聚合成功信封（标准 ApiResult，front VipGradeController.getGradeList）。
 * 证据：data 恒 2 键 member_card_list（16 键行，无 member_count）+ vip_grade_list（15 键行，无券包摘要，不过滤零价格）；
 * **登录态条件键 total_consumption**（claims.user_id>0 时追加；Redis totalConsumption:sha1(userId)，
 * BigDecimal **分**原值（写入端 addFenToTotalOrSetZero）；无值/非法 → 0）。匿名无本键。只读。
 */
@Schema(name = "KaquanFrontMembercardGradesSuccessEnvelope")
public class KaquanFrontMembercardGradesSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "等级聚合数据")
	public KaquanFrontMembercardGradesDataDoc data;

	@Schema(name = "KaquanFrontMembercardGradesData")
	public static class KaquanFrontMembercardGradesDataDoc {

		@ArraySchema(arraySchema = @Schema(description = "会员卡等级列表（按升级条件 total_consumption 升序；无等级 → []）"),
				schema = @Schema(implementation = KaquanFrontMemberCardGradeRowDoc.class))
		public List<KaquanFrontMemberCardGradeRowDoc> member_card_list;

		@ArraySchema(arraySchema = @Schema(description = "付费会员等级列表（仅未禁用，created 升序，前 100 条；无 → []）"),
				schema = @Schema(implementation = KaquanFrontVipGradeRowDoc.class))
		public List<KaquanFrontVipGradeRowDoc> vip_grade_list;

		@Schema(description = "当前用户累计消费（**分**，BigDecimal；**仅登录态存在本键**；Redis 无值/非法 → 0）",
				example = "10000", nullable = true)
		public BigDecimal total_consumption;
	}
}