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
 * 仅 OpenAPI 文档；会员签到阶梯券候选行（MemberSignInCouponCandidateService.listCandidates，恒 5 键）。
 * 类型证据 DiscountCards 域（kaquan）。stock=max(0, quantity-已发放数)，**≤0 的卡券被跳过不出现在列表**。
 */
@Schema(name = "PromotionsMemberSigninCouponCandidateRow")
public class PromotionsMemberSigninCouponCandidateRowDoc {

	@Schema(description = "卡券模板 card_id", example = "10")
	public Long id;

	@Schema(description = "卡券名（≤9 汉字）", example = "满100减10券")
	public String title;

	@Schema(description = "剩余库存（quantity-已发放数，>0 才出现）", example = "90")
	public Integer stock;

	@Schema(description = "有效期开始（Unix 秒，可 null）", example = "1765296000")
	public Integer valid_begin;

	@Schema(description = "有效期结束（Unix 秒；null/0=永久；候选恒 >now 或 null/0）", example = "1765555200")
	public Integer valid_end;
}