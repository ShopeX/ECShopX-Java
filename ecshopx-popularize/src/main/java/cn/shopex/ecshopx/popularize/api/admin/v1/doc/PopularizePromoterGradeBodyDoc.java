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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；推广员等级调整请求体（PromoterController.updatePromoterGrade，@FlexibleBody Map）。
 * **双通道：同名 query 非空白值优先于 body**。仅读取 user_id/grade_level 两键。
 * user_id：均空白/非数字/≤0 → 嵌入 422「参数错误」（PromoterGradeLevelUpdateService:42-54）。
 * grade_level：**无格式校验**——LeadingNumberParser 取前导数字段（^[+-]?\d+，无前导数字→0），
 * 超 Long 范围取 Long.MAX/MIN，再 clamp 到 Integer.MAX/MIN 后直接存储（缺失→0，负数可存）。
 */
@Schema(name = "PopularizePromoterGradeBody", description = "等级调整请求体（query 同名非空白值优先）")
public class PopularizePromoterGradeBodyDoc {

	@Schema(description = "会员用户 ID（query 空白时取 body；parseLong>0，否则嵌入 422「参数错误」）", example = "2")
	public Object user_id;

	@Schema(
			description = "目标等级（query 空白时取 body；无校验：前导数字段解析，缺失/无前导数字→0，clamp 到 int 范围后存储，负数可存）",
			example = "2")
	public Object grade_level;
}