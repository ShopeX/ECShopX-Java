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
 * 仅 OpenAPI 文档；H5 当前等级券包触发成功信封（标准 ApiResult，front UserDiscountController.currentGardCardPackage）。
 * 证据：{@code PackageReceivesCurrentGradeCardPackageService.currentGardCardPackage}——
 * userVipGradeGet.is_vip=Boolean.TRUE → type="vip_grade"（取 vip_grade_id）；否则会员表 grade_id>0 → type="grade"
 * （会员信息空/grade_id≤0 → Resource「会员信息异常」嵌入 422）。
 * triggerPackage：去重表命中直接返回（幂等）；否则逐包 receivesPackage 发券（**单包异常吞掉仅 debug 日志**）+ 写去重记录。
 * data 恒单键 type（vip_grade/grade）。
 */
@Schema(name = "KaquanFrontCurrentGradePackageSuccessEnvelope")
public class KaquanFrontCurrentGradePackageSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "触发结果")
	public KaquanFrontCurrentGradePackageDataDoc data;

	@Schema(name = "KaquanFrontCurrentGradePackageData")
	public static class KaquanFrontCurrentGradePackageDataDoc {

		@Schema(description = "触发的等级类型：vip_grade 付费会员等级 / grade 普通会员等级", example = "grade")
		public String type;
	}
}