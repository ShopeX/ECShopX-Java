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
 * 仅 OpenAPI 文档；设置推广员等级请求体（SettingController.setPromoterGradeConfig:366，@FlexibleBody Map，
 * PromoterGradeService.setPromoterGradeConfig:141-252 读取的全部键）。
 * JSON body（application/json）优先；空 body / 非法 JSON（required=false → null）→ 空 Map →
 * upgrade 非 Map → 嵌入 422「请求参数错误」（isOpenPromoterGrade Redis 键已先写 "false"）。
 * 非 JSON Content-Type → request 参数平铺 Map（无嵌套 → 同样 422「请求参数错误」）。
 * 校验顺序：upgrade/filter/grade 须为对象（422 请求参数错误）→ filter 三开关松散真值至少一个
 * （422 请最少选择一个升级条件）→ 逐档 custom_name 必填非 null（422 请填写等级名称）→
 * 二/三档按已启用开关校验 children_num / children_sales_amount 存在非 null（422 请填写升级直属下线数量 / 请填写升级销售总额）。
 * **写入顺序副作用**：isOpenPromoterGrade Redis 键在校验前无条件覆盖写。
 */
@Schema(name = "PopularizePromoterConfigSetBody", description = "设置推广员等级请求体（upgrade/grade 必填对象）")
public class PopularizePromoterConfigSetBodyDoc {

	@Schema(
			description =
					"等级功能开关（可选；Boolean true / \"1\" / \"true\"（忽略大小写）→ Redis \"true\"，其余含缺失 → \"false\"；"
							+ "**校验前无条件覆盖写 Redis isOpenPromoterGrade:{companyId}**）",
			example = "true")
	public Object isOpenPromoterGrade;

	@Schema(description = "自动升级设置（必填对象；非对象 → 嵌入 422「请求参数错误」）")
	public PopularizePromoterConfigSetUpgradeDoc upgrade;

	@Schema(description = "三档等级配置（必填对象；first_grade/second_grade/third_grade 三档均必填，键固定）")
	public PopularizePromoterConfigSetGradeMapDoc grade;

	@Schema(name = "PopularizePromoterConfigSetUpgrade")
	public static class PopularizePromoterConfigSetUpgradeDoc {

		@Schema(description = "统计周期（**原样透传存储**，任意 JSON 值或 null；本服务不校验不消费；GET 原样返回）")
		public Object stat_cycle;

		@Schema(description = "升级条件开关（必填对象；非对象 → 嵌入 422「请求参数错误」）")
		public PopularizePromoterConfigSetFilterDoc filter;
	}

	@Schema(name = "PopularizePromoterConfigSetFilter")
	public static class PopularizePromoterConfigSetFilterDoc {

		@Schema(
				description = "按直属下线数量升级（松散真值判定：非 0 数字/非空非\"0\"字符串/非空数组对象为真；存储归一：Boolean true 或字符串 \"true\" → true，其余 false）",
				example = "true")
		public Object children_num;

		@Schema(description = "按下线销售总额升级（判定与归一同 children_num）", example = "false")
		public Object children_sales_amount;

		@Schema(description = "按等级会员升级（判定与归一同 children_num；三开关全假 → 422「请最少选择一个升级条件」）", example = "false")
		public Object grade_member;
	}

	@Schema(name = "PopularizePromoterConfigSetGradeMap")
	public static class PopularizePromoterConfigSetGradeMapDoc {

		@Schema(description = "一档（必填对象；缺 custom_name → 422「请填写等级名称」）")
		public PopularizePromoterConfigSetGradeRowDoc first_grade;

		@Schema(description = "二档（必填对象；filter.children_num=true 时 children_num 必填非 null）")
		public PopularizePromoterConfigSetGradeRowDoc second_grade;

		@Schema(description = "三档（必填对象；阈值必填规则同二档）")
		public PopularizePromoterConfigSetGradeRowDoc third_grade;
	}

	@Schema(name = "PopularizePromoterConfigSetGradeRow", description = "单档请求（name/grade_level 由服务端固定写入，请求中不读取）")
	public static class PopularizePromoterConfigSetGradeRowDoc {

		@Schema(description = "自定义等级名（**必填非 null**，否则 422「请填写等级名称」；空串合法；原样透传存储）", example = "银牌")
		public Object custom_name;

		@Schema(
				description =
						"升级所需直属下线数量（可选，缺省 0；safeNumericLong：整数/数字字符串→Long，小数截断，非法→0；"
								+ "二/三档且 filter.children_num=true 时必填非 null，否则 422「请填写升级直属下线数量」）",
				example = "5")
		public Object children_num;

		@Schema(
				description =
						"升级所需下线销售总额（可选，缺省 0；归一同 children_num；"
								+ "二/三档且 filter.children_sales_amount=true 时必填非 null，否则 422「请填写升级销售总额」）",
				example = "0")
		public Object children_sales_amount;

		@Schema(description = "等级会员条件（可选，缺省空串；原样透传存储）", example = "")
		public Object grade_member;

		@Schema(description = "first_ratio（可选，缺省 0；safeNumericLong 归一 Long；仅存储）", example = "0")
		public Object first_ratio;

		@Schema(description = "second_ratio（可选，缺省 0；safeNumericLong 归一 Long；仅存储）", example = "0")
		public Object second_ratio;
	}
}