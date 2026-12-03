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
 * 仅 OpenAPI 文档；获取推广员等级成功信封（**标准 ApiResult**，SettingController.getPromoterGradeConfig:357）。
 * data = Redis {@code promoterGradeConfig:{companyId}} JSON（由 POST /popularize/promoter/config
 * PromoterGradeService.setPromoterGradeConfig:178-251 写入的固定形状）+ 恒在 isOpenPromoterGrade
 * （Redis {@code isOpenPromoterGrade:{companyId}} trim 严格 =="true" → "true"，否则 "false"，字符串）。
 * **从未保存过配置 / JSON 解析失败 → data 仅 1 键 isOpenPromoterGrade**；已保存 → 3 键 upgrade/grade/isOpenPromoterGrade。
 * 消费方：UpgradePromoterGradeJobRunService（升级判定）、readPromoterGradeDisplayName（custom_name 展示）。
 * 副作用：无（仅 Redis GET ×2）；GET 不触发 @ShopLog。@Activated(routeAlias="popularize.promoter.config.get")。
 */
@Schema(name = "PopularizePromoterConfigGetSuccessEnvelope")
public class PopularizePromoterConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "等级配置（未保存过仅 isOpenPromoterGrade 1 键；已保存 3 键）")
	public PopularizePromoterConfigGetDataDoc data;

	@Schema(name = "PopularizePromoterConfigGetData")
	public static class PopularizePromoterConfigGetDataDoc {

		@Schema(description = "【条件键：已保存过配置】自动升级设置")
		public PopularizePromoterGradeUpgradeDoc upgrade;

		@Schema(description = "【条件键：已保存过配置】三档等级配置（键固定 first_grade/second_grade/third_grade）")
		public PopularizePromoterGradeMapDoc grade;

		@Schema(
				description = "等级功能开关（**恒在，字符串 \"true\"/\"false\"**；Redis 值 trim 严格 ==\"true\" 才 \"true\"）",
				example = "true",
				allowableValues = {"true", "false"})
		public String isOpenPromoterGrade;
	}

	@Schema(name = "PopularizePromoterGradeUpgrade")
	public static class PopularizePromoterGradeUpgradeDoc {

		@Schema(description = "统计周期（保存时请求 upgrade.stat_cycle **原样透传**，任意 JSON 值或 null；本服务不校验不消费")
		public Object stat_cycle;

		@Schema(description = "升级条件开关（保存时松散 ==\"true\" 归一为 JSON boolean）")
		public PopularizePromoterGradeFilterDoc filter;
	}

	@Schema(name = "PopularizePromoterGradeFilter")
	public static class PopularizePromoterGradeFilterDoc {

		@Schema(description = "按直属下线数量升级（boolean；true 时二/三档 children_num 必填）", example = "true")
		public Boolean children_num;

		@Schema(description = "按下线销售总额升级（boolean；true 时二/三档 children_sales_amount 必填）", example = "false")
		public Boolean children_sales_amount;

		@Schema(description = "按等级会员升级（boolean；保存归一存储，升级 Job 当前仅消费 children_num/children_sales_amount）", example = "false")
		public Boolean grade_member;
	}

	@Schema(name = "PopularizePromoterGradeMap")
	public static class PopularizePromoterGradeMapDoc {

		@Schema(description = "一档（grade_level=1，name 固定「等级一」）")
		public PopularizePromoterGradeRowDoc first_grade;

		@Schema(description = "二档（grade_level=2，name 固定「等级二」）")
		public PopularizePromoterGradeRowDoc second_grade;

		@Schema(description = "三档（grade_level=3，name 固定「等级三」）")
		public PopularizePromoterGradeRowDoc third_grade;
	}

	@Schema(name = "PopularizePromoterGradeRow", description = "单档等级（保存时固定写满 8 键）")
	public static class PopularizePromoterGradeRowDoc {

		@Schema(description = "默认等级名（服务端固定写入：等级一/等级二/等级三）", example = "等级一")
		public String name;

		@Schema(description = "等级值（服务端固定 1/2/3）", example = "1")
		public Integer grade_level;

		@Schema(description = "自定义等级名（保存时必填非 null，**原样透传**；列表展示按字符串 trim 使用，空白回退默认名）", example = "等级一")
		public Object custom_name;

		@Schema(description = "升级所需直属下线数量（safeNumericLong 归一 Long：整数/小数字符串截断，非法→0；缺省 0）", example = "0")
		public Long children_num;

		@Schema(description = "升级所需下线销售总额（safeNumericLong 归一 Long；缺省 0；升级 Job 与下线订单 total_fee 分比较）", example = "0")
		public Long children_sales_amount;

		@Schema(description = "等级会员条件（保存时**原样透传**，缺省空串）", example = "")
		public Object grade_member;

		@Schema(description = "first_ratio（safeNumericLong 归一 Long；缺省 0；本服务仅存储）", example = "0")
		public Long first_ratio;

		@Schema(description = "second_ratio（safeNumericLong 归一 Long；缺省 0；本服务仅存储）", example = "0")
		public Long second_ratio;
	}
}